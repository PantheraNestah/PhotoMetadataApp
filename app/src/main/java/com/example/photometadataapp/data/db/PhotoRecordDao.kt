package com.example.photometadataapp.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.photometadataapp.data.model.PhotoRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoRecordDao {
    @Insert suspend fun insert(record: PhotoRecord)
    @Query("SELECT * FROM photo_records ORDER BY timestamp DESC")
    fun getAll(): Flow<List<PhotoRecord>>
}