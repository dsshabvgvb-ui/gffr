package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val lastModified: Long = System.currentTimeMillis(),
    val totalDurationMs: Long = 12000L,
    val resolution: String = "1080P",
    val fps: Int = 60,
    val aspectRatioName: String = "RATIO_9_16",
    val coverResId: Int = 0,
    val clipsCount: Int = 3
)
