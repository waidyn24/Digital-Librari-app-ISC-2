package com.aidynbek.digitallibrary.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val type: String,
    val author: String,
    val year: Int,
    val imageUrl: String,
    val externalUrl: String,
    val isFavorite: Boolean = false,
    val viewCount: Int = 0,
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val message: String,
    val createdAt: Long,
)

@Entity(tableName = "view_events")
data class ViewEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val resourceId: Int,
    val timestamp: Long,
)
