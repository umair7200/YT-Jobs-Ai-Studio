package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ytjobs_settings", Context.MODE_PRIVATE)

    private val _customApiKey = MutableStateFlow(getSavedApiKey())
    val customApiKey: StateFlow<String> = _customApiKey.asStateFlow()

    private val _selectedModel = MutableStateFlow(getSavedModel())
    val selectedModel: StateFlow<String> = _selectedModel.asStateFlow()

    private val _defaultNiche = MutableStateFlow(getSavedNiche())
    val defaultNiche: StateFlow<String> = _defaultNiche.asStateFlow()

    private val _defaultLanguage = MutableStateFlow(getSavedLanguage())
    val defaultLanguage: StateFlow<String> = _defaultLanguage.asStateFlow()

    fun getActiveApiKey(): String {
        val userKey = _customApiKey.value.trim()
        if (userKey.isNotBlank()) return userKey
        return try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
    }

    private fun getSavedApiKey(): String = prefs.getString("custom_api_key", "") ?: ""

    fun saveApiKey(key: String) {
        prefs.edit().putString("custom_api_key", key).apply()
        _customApiKey.value = key
    }

    private fun getSavedModel(): String = prefs.getString("selected_model", "gemini-3.1-flash-lite-preview") ?: "gemini-3.1-flash-lite-preview"

    fun saveModel(model: String) {
        prefs.edit().putString("selected_model", model).apply()
        _selectedModel.value = model
    }

    private fun getSavedNiche(): String = prefs.getString("default_niche", "Tech & AI") ?: "Tech & AI"

    fun saveNiche(niche: String) {
        prefs.edit().putString("default_niche", niche).apply()
        _defaultNiche.value = niche
    }

    private fun getSavedLanguage(): String = prefs.getString("default_language", "English") ?: "English"

    fun saveLanguage(language: String) {
        prefs.edit().putString("default_language", language).apply()
        _defaultLanguage.value = language
    }
}
