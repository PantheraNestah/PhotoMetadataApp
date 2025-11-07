package com.example.photometadataapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.photometadataapp.data.db.AppDatabase
import com.example.photometadataapp.data.model.PhotoRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PhotoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "photo_db"
    ).build()

    val allRecords: Flow<List<PhotoRecord>> = db.photoRecordDao().getAll()

    fun insertRecord(record: PhotoRecord) {
        viewModelScope.launch {
            db.photoRecordDao().insert(record)
        }
    }
}