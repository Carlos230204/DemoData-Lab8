package com.illareklab.demodata.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media")
data class MediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val filePath: String,

    // "PHOTO" o "VIDEO"
    val type: String,

    val sizeBytes: Long,

    // Solo para videos. En fotos será null.
    val durationMs: Long? = null,

    // Opcional para fotos. Por ahora usaremos 0 o null según la captura.
    val widthPx: Int? = null,
    val heightPx: Int? = null,

    val timestamp: Long
)

enum class MediaType {
    PHOTO,
    VIDEO
}