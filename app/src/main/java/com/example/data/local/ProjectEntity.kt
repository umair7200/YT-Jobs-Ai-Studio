package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "yt_projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val niche: String,
    val videoInputText: String,
    val bestTitle: String,
    val description: String,
    val tagsJson: String, // Comma separated or JSON string
    val hashtagsJson: String,
    val facialExpressionAdvice: String,
    val poseAdvice: String,
    val textOverlayAdvice: String,
    val ctrScore: Int,
    val createdAt: Long = System.currentTimeMillis()
)
