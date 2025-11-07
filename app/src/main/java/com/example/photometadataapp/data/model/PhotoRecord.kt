package com.example.photometadataapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photo_records")
data class PhotoRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imagePath: String,
    val description: String,
    val timestamp: Long,
    val latitude: Double?,
    val longitude: Double?
)