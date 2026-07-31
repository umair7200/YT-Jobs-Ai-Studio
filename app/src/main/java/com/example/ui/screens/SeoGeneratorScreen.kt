package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CopyableBox
import com.example.ui.components.TitleCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.YTAiViewModel

val NicheList = listOf(
    "Tech & AI", "Gaming", "Vlogs & Lifestyle", "Education & Tutorials",
    "Finance & Crypto", "Entertainment & Reactions", "Fitness & Health", "Business"
)

val LanguageList = listOf("English", "Urdu", "Hindi", "Spanish", "German", "Arabic")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeoGeneratorScreen(
    viewModel: YTAiViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val videoInputText by viewModel.videoInputText.collectAsState()
    val selectedNiche by viewModel.selectedNiche.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val seoResult by viewModel.seoResult.collectAsState()
    val faceUri by viewModel.selectedFaceUri.collectAsState()
    val selectedVideoUri by viewModel.selectedVideoUri.collectAsState()
    val selectedVideoName by viewModel.selectedVideoName.collectAsState()
    val selectedVideoSize by viewModel.selectedVideoSize.collectAsState()
    val selectedVideoThumbnail by viewModel.selectedVideoThumbnail.collectAsState()

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        viewModel.setVideoFile(uri)
    }

    var showNicheDropdown by remember { mutableStateOf(false) }
    var showLangDropdown by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(YoutubeRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Notebook LM SEO Generator",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                    Text(
                        text = "Generate 99.98% SEO Titles, Description & Tags",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondaryDark)
                    )
                }
            }
        }

        // Input Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(SurfaceHighlightDark)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Video Topic or YouTube URL:",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = videoInputText,
                        onValueChange = { viewModel.setVideoInputText(it) },
                        placeholder = { Text("Paste YouTube URL or enter video script/topic...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = BackgroundDark,
                            unfocusedContainerColor = BackgroundDark,
                            focusedBorderColor = YoutubeRed,
                            unfocusedBorderColor = SurfaceHighlightDark,
                            focusedTextColor = TextPrimaryDark,
                            unfocusedTextColor = TextPrimaryDark,
                            focusedPlaceholderColor = TextMutedDark,
                            unfocusedPlaceholderColor = TextMutedDark
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Upload Video Section
                    if (selectedVideoUri != null) {
                        Surface(
                            color = BackgroundDark,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CtrGreen.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (selectedVideoThumbnail != null) {
                                    Image(
                                        bitmap = selectedVideoThumbnail!!.asImageBitmap(),
                                        contentDescription = "Video Thumbnail Keyframe",
                                        modifier = Modifier
                                            .size(54.dp, 36.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .border(1.dp, SurfaceHighlightDark, RoundedCornerShape(6.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp, 36.dp)
                                            .background(YoutubeDarkRed, RoundedCornerShape(6.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.VideoFile, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CtrGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Video Uploaded for SEO",
                                            style = MaterialTheme.typography.labelSmall.copy(color = CtrGreen, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    Text(
                                        text = selectedVideoName ?: "Video File",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimaryDark, fontWeight = FontWeight.SemiBold),
                                        maxLines = 1
                                    )
                                    if (!selectedVideoSize.isNullOrBlank()) {
                                        Text(
                                            text = selectedVideoSize!!,
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondaryDark, fontSize = 10.sp)
                                        )
                                    }
                                }

                                Row {
                                    IconButton(
                                        onClick = { videoPickerLauncher.launch("video/*") },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Change Video", tint = AiCyan, modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { viewModel.clearVideoFile() },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove Video", tint = TextMutedDark, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { videoPickerLauncher.launch("video/*") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = BackgroundDark,
                                contentColor = TextPrimaryDark
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceHighlightDark),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, tint = YoutubeRed, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Upload Video File (.mp4, .mov, .mkv) for AI SEO",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Options Row: Niche & Language
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Niche Selector
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedCard(
                                onClick = { showNicheDropdown = true },
                                colors = CardDefaults.outlinedCardColors(containerColor = BackgroundDark),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(SurfaceHighlightDark)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Category / Niche",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextSecondaryDark,
                                                fontSize = 10.sp
                                            )
                                        )
                                        Text(
                                            text = selectedNiche,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = AiGold
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextSecondaryDark)
                                }
                            }

                            DropdownMenu(
                                expanded = showNicheDropdown,
                                onDismissRequest = { showNicheDropdown = false },
                                modifier = Modifier.background(SurfaceDark)
                            ) {
                                NicheList.forEach { niche ->
                                    DropdownMenuItem(
                                        text = { Text(niche, color = TextPrimaryDark) },
                                        onClick = {
                                            viewModel.setSelectedNiche(niche)
                                            showNicheDropdown = false
                                        }
                                    )
                                }
                            }
                        }

                        // Language Selector
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedCard(
                                onClick = { showLangDropdown = true },
                                colors = CardDefaults.outlinedCardColors(containerColor = BackgroundDark),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(SurfaceHighlightDark)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Output Language",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextSecondaryDark,
                                                fontSize = 10.sp
                                            )
                                        )
                                        Text(
                                            text = selectedLanguage,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = AiCyan
                                            )
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextSecondaryDark)
                                }
                            }

                            DropdownMenu(
                                expanded = showLangDropdown,
                                onDismissRequest = { showLangDropdown = false },
                                modifier = Modifier.background(SurfaceDark)
                            ) {
                                LanguageList.forEach { lang ->
                                    DropdownMenuItem(
                                        text = { Text(lang, color = TextPrimaryDark) },
                                        onClick = {
                                            viewModel.setSelectedLanguage(lang)
                                            showLangDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (faceUri != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = AiGold.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Face, contentDescription = null, tint = AiGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Face Reference Image Attached",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = AiGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.clearFaceImage() },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondaryDark, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Generate Button
                    Button(
                        onClick = { viewModel.generateSeoAndGuide() },
                        enabled = !isLoading && (videoInputText.isNotBlank() || selectedVideoUri != null),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = YoutubeRed,
                            disabledContainerColor = SurfaceHighlightDark
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Notebook LM AI Analyzing...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate 99.98% SEO Metadata", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Error Message Toast / Banner
        if (errorMessage != null) {
            item {
                Surface(
                    color = CtrRed.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = CtrRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.clearErrorMessage() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.White)
                        }
                    }
                }
            }
        }

        // Results Section
        seoResult?.let { seo ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ranked High-CTR Titles",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )

                    Button(
                        onClick = {
                            viewModel.saveCurrentToHistory()
                            Toast.makeText(context, "Saved to Creator History!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CtrGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save to History", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            // Title Candidate Cards
            items(seo.titles.indices.toList()) { index ->
                val titleOpt = seo.titles[index]
                TitleCard(titleOption = titleOpt, isBestChoice = index == 0)
            }

            // Description Box
            item {
                val fullDescription = buildString {
                    append(seo.mainDescription)
                    if (seo.timestampOutline.isNotBlank()) {
                        append("\n\n⏱️ TIMESTAMPS:\n")
                        append(seo.timestampOutline)
                    }
                    if (seo.hashtags.isNotEmpty()) {
                        append("\n\n")
                        append(seo.hashtags.joinToString(" "))
                    }
                }
                CopyableBox(
                    title = "SEO Optimized Video Description",
                    content = fullDescription
                )
            }

            // Tags Box
            item {
                CopyableBox(
                    title = "YouTube Video Tags (Comma Separated)",
                    content = seo.tags.joinToString(", "),
                    isMonospace = true
                )
            }

            // Hashtags
            item {
                CopyableBox(
                    title = "Top Viral Hashtags",
                    content = seo.hashtags.joinToString(" ")
                )
            }
        }
    }
}
