package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ProjectEntity
import com.example.data.local.SettingsRepository
import com.example.data.model.AiAnalysisResponse
import com.example.data.model.SeoResult
import com.example.data.model.ThumbnailGuide
import com.example.data.model.WorkflowStep
import com.example.data.repository.YTAiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class YTAiViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val settingsRepository = SettingsRepository(application)
    val repository = YTAiRepository(db.projectDao(), settingsRepository)

    // Workflow State
    private val _currentStep = MutableStateFlow(WorkflowStep.INPUT)
    val currentStep: StateFlow<WorkflowStep> = _currentStep.asStateFlow()

    // Form Input State
    private val _videoInputText = MutableStateFlow("")
    val videoInputText: StateFlow<String> = _videoInputText.asStateFlow()

    private val _selectedNiche = MutableStateFlow(settingsRepository.defaultNiche.value)
    val selectedNiche: StateFlow<String> = _selectedNiche.asStateFlow()

    private val _selectedLanguage = MutableStateFlow(settingsRepository.defaultLanguage.value)
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedFaceUri = MutableStateFlow<Uri?>(null)
    val selectedFaceUri: StateFlow<Uri?> = _selectedFaceUri.asStateFlow()

    private val _selectedFaceBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedFaceBitmap: StateFlow<Bitmap?> = _selectedFaceBitmap.asStateFlow()

    // Video Upload State
    private val _selectedVideoUri = MutableStateFlow<Uri?>(null)
    val selectedVideoUri: StateFlow<Uri?> = _selectedVideoUri.asStateFlow()

    private val _selectedVideoName = MutableStateFlow<String?>(null)
    val selectedVideoName: StateFlow<String?> = _selectedVideoName.asStateFlow()

    private val _selectedVideoSize = MutableStateFlow<String?>(null)
    val selectedVideoSize: StateFlow<String?> = _selectedVideoSize.asStateFlow()

    private val _selectedVideoThumbnail = MutableStateFlow<Bitmap?>(null)
    val selectedVideoThumbnail: StateFlow<Bitmap?> = _selectedVideoThumbnail.asStateFlow()

    // Output State
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _seoResult = MutableStateFlow<SeoResult?>(null)
    val seoResult: StateFlow<SeoResult?> = _seoResult.asStateFlow()

    private val _thumbnailGuide = MutableStateFlow<ThumbnailGuide?>(null)
    val thumbnailGuide: StateFlow<ThumbnailGuide?> = _thumbnailGuide.asStateFlow()

    // Saved Projects
    private val _savedProjects = MutableStateFlow<List<ProjectEntity>>(emptyList())
    val savedProjects: StateFlow<List<ProjectEntity>> = _savedProjects.asStateFlow()

    init {
        viewModelScope.launch {
            repository.savedProjects.collectLatest { list ->
                _savedProjects.value = list
            }
        }
    }

    fun setVideoInputText(text: String) {
        _videoInputText.value = text
        if (_currentStep.value == WorkflowStep.COMPLETED) {
            _currentStep.value = WorkflowStep.INPUT
        }
    }

    fun setSelectedNiche(niche: String) {
        _selectedNiche.value = niche
    }

    fun setSelectedLanguage(language: String) {
        _selectedLanguage.value = language
    }

    fun setFaceImage(uri: Uri?) {
        _selectedFaceUri.value = uri
        if (uri != null) {
            try {
                val context = getApplication<Application>().applicationContext
                val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                _selectedFaceBitmap.value = bitmap
            } catch (e: Exception) {
                _selectedFaceBitmap.value = null
            }
        } else {
            _selectedFaceBitmap.value = null
        }
    }

    fun clearFaceImage() {
        _selectedFaceUri.value = null
        _selectedFaceBitmap.value = null
    }

    fun setVideoFile(uri: Uri?) {
        _selectedVideoUri.value = uri
        if (uri == null) {
            clearVideoFile()
            return
        }

        val context = getApplication<Application>().applicationContext
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                var name: String? = null
                var sizeStr: String? = null
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIndex != -1) name = cursor.getString(nameIndex)
                        if (sizeIndex != -1) {
                            val bytes = cursor.getLong(sizeIndex)
                            val mb = bytes.toDouble() / (1024 * 1024)
                            sizeStr = String.format("%.1f MB", mb)
                        }
                    }
                }

                _selectedVideoName.value = name ?: "Uploaded_Video.mp4"
                _selectedVideoSize.value = sizeStr ?: "Video File"

                // Extract frame thumbnail from video using MediaMetadataRetriever
                val retriever = android.media.MediaMetadataRetriever()
                retriever.setDataSource(context, uri)
                val frame = retriever.getFrameAtTime(1000000, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.frameAtTime
                retriever.release()

                _selectedVideoThumbnail.value = frame

                if (_videoInputText.value.isBlank() && name != null) {
                    _videoInputText.value = "Video Analysis: $name"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _selectedVideoName.value = "Uploaded_Video.mp4"
            }
        }
    }

    fun clearVideoFile() {
        _selectedVideoUri.value = null
        _selectedVideoName.value = null
        _selectedVideoSize.value = null
        _selectedVideoThumbnail.value = null
    }

    fun generateSeoAndGuide() {
        val input = _videoInputText.value.trim().ifBlank {
            _selectedVideoName.value ?: ""
        }
        if (input.isBlank() && _selectedVideoUri.value == null) {
            _errorMessage.value = "Please enter a video URL, topic, or upload a video file."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _currentStep.value = WorkflowStep.AI_ANALYSIS

            val result = repository.analyzeVideoAndGenerateSeo(
                inputTextOrUrl = input,
                niche = _selectedNiche.value,
                language = _selectedLanguage.value,
                faceBitmap = _selectedFaceBitmap.value,
                videoFileName = _selectedVideoName.value,
                videoThumbnail = _selectedVideoThumbnail.value
            )

            _isLoading.value = false

            result.onSuccess { response ->
                _seoResult.value = response.seoResult
                _thumbnailGuide.value = response.thumbnailGuide
                _currentStep.value = WorkflowStep.COMPLETED
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "An unexpected error occurred during AI analysis."
                _currentStep.value = WorkflowStep.INPUT
            }
        }
    }

    fun saveCurrentToHistory() {
        val seo = _seoResult.value ?: return
        val thumb = _thumbnailGuide.value ?: return
        val input = _videoInputText.value.ifBlank { "Untitled YouTube Project" }

        val bestTitle = seo.titles.maxByOrNull { it.predictedCtrScore }?.title ?: (seo.titles.firstOrNull()?.title ?: input)

        val project = ProjectEntity(
            title = bestTitle,
            niche = _selectedNiche.value,
            videoInputText = input,
            bestTitle = bestTitle,
            description = seo.mainDescription,
            tagsJson = seo.tags.joinToString(", "),
            hashtagsJson = seo.hashtags.joinToString(" "),
            facialExpressionAdvice = thumb.facialExpression,
            poseAdvice = thumb.poseAdvice,
            textOverlayAdvice = thumb.textOverlaySuggestions.joinToString(" | "),
            ctrScore = thumb.visualAttentionScore
        )

        viewModelScope.launch {
            repository.saveProject(project)
        }
    }

    fun deleteSavedProject(id: Long) {
        viewModelScope.launch {
            repository.deleteProject(id)
        }
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    fun resetWorkflow() {
        _currentStep.value = WorkflowStep.INPUT
        _videoInputText.value = ""
        _seoResult.value = null
        _thumbnailGuide.value = null
        _errorMessage.value = null
        _selectedFaceUri.value = null
        _selectedFaceBitmap.value = null
        clearVideoFile()
    }
}
