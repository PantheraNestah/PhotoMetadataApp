package com.example.photometadataapp.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.photometadataapp.data.model.PhotoRecord

@Database(entities = [PhotoRecord::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun photoRecordDao(): PhotoRecordDao
}