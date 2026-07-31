package com.example.data.model

import com.squareup.moshi.JsonClass

enum class WorkflowStep(val stepNumber: Int, val title: String, val description: String) {
    INPUT(1, "Input", "Provide video URL, topic, or image reference"),
    AI_ANALYSIS(2, "AI Analysis", "Multimodal evaluation by Gemini AI"),
    OPTIMIZATION(3, "Optimization", "SEO ranking & thumbnail visual refinement"),
    COMPLETED(4, "Result", "Ready to publish SEO Metadata & CTR Guide")
}

@JsonClass(generateAdapter = true)
data class TitleOption(
    val title: String = "",
    val predictedCtrScore: Int = 90, // 1-100
    val hookType: String = "Curiosity Gap", // e.g., Curiosity, How-To, High Stakes, Secret
    val reasoning: String = ""
)

@JsonClass(generateAdapter = true)
data class SeoResult(
    val titles: List<TitleOption> = emptyList(),
    val mainDescription: String = "",
    val timestampOutline: String = "",
    val tags: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val targetCategory: String = "Entertainment",
    val estimatedCtrBoost: String = "+38%"
)

@JsonClass(generateAdapter = true)
data class ThumbnailGuide(
    val facialExpression: String = "",
    val poseAdvice: String = "",
    val colorPalette: List<String> = listOf("#FF0000", "#FFFF00", "#000000", "#FFFFFF"),
    val textOverlaySuggestions: List<String> = emptyList(),
    val visualFocalPoints: List<String> = emptyList(),
    val visualAttentionScore: Int = 92,
    val compositionNotes: String = ""
)

data class AiAnalysisResponse(
    val seoResult: SeoResult = SeoResult(),
    val thumbnailGuide: ThumbnailGuide = ThumbnailGuide()
)
