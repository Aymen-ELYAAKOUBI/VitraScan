package com.tintcheck.app.data.repository

import android.content.ContentValues
import android.content.Context
import com.tintcheck.app.data.database.AnalysisDatabaseHelper
import com.tintcheck.app.data.entity.AnalysisEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AnalysisRepository(context: Context) {
    private val dbHelper = AnalysisDatabaseHelper(context)
    private val _allAnalyses = MutableStateFlow<List<AnalysisEntity>>(emptyList())
    val allAnalyses: StateFlow<List<AnalysisEntity>> = _allAnalyses.asStateFlow()

    init {
        refreshData()
    }

    private fun refreshData() {
        val list = mutableListOf<AnalysisEntity>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            AnalysisDatabaseHelper.TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            "${AnalysisDatabaseHelper.COLUMN_TIMESTAMP} DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    AnalysisEntity(
                        id = it.getLong(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_ID)),
                        imageUri = it.getString(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_IMAGE_URI)),
                        timestamp = it.getLong(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_TIMESTAMP)),
                        vltPercentage = it.getFloat(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_VLT)),
                        tintCategory = it.getString(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_CATEGORY)),
                        confidence = it.getFloat(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_CONFIDENCE)),
                        isDemo = it.getInt(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_IS_DEMO)) == 1,
                        notes = it.getString(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_NOTES))
                    )
                )
            }
        }
        _allAnalyses.value = list
    }

    fun getById(id: Long): AnalysisEntity? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            AnalysisDatabaseHelper.TABLE_NAME,
            null,
            "${AnalysisDatabaseHelper.COLUMN_ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return AnalysisEntity(
                    id = it.getLong(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_ID)),
                    imageUri = it.getString(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_IMAGE_URI)),
                    timestamp = it.getLong(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_TIMESTAMP)),
                    vltPercentage = it.getFloat(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_VLT)),
                    tintCategory = it.getString(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_CATEGORY)),
                    confidence = it.getFloat(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_CONFIDENCE)),
                    isDemo = it.getInt(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_IS_DEMO)) == 1,
                    notes = it.getString(it.getColumnIndexOrThrow(AnalysisDatabaseHelper.COLUMN_NOTES))
                )
            }
        }
        return null
    }

    suspend fun insert(analysis: AnalysisEntity): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(AnalysisDatabaseHelper.COLUMN_IMAGE_URI, analysis.imageUri)
            put(AnalysisDatabaseHelper.COLUMN_TIMESTAMP, analysis.timestamp)
            put(AnalysisDatabaseHelper.COLUMN_VLT, analysis.vltPercentage)
            put(AnalysisDatabaseHelper.COLUMN_CATEGORY, analysis.tintCategory)
            put(AnalysisDatabaseHelper.COLUMN_CONFIDENCE, analysis.confidence)
            put(AnalysisDatabaseHelper.COLUMN_IS_DEMO, if (analysis.isDemo) 1 else 0)
            put(AnalysisDatabaseHelper.COLUMN_NOTES, analysis.notes)
        }
        val id = db.insert(AnalysisDatabaseHelper.TABLE_NAME, null, values)
        refreshData()
        return id
    }

    suspend fun delete(analysis: AnalysisEntity) {
        val db = dbHelper.writableDatabase
        db.delete(AnalysisDatabaseHelper.TABLE_NAME, "${AnalysisDatabaseHelper.COLUMN_ID} = ?", arrayOf(analysis.id.toString()))
        refreshData()
    }

    suspend fun clearAll() {
        val db = dbHelper.writableDatabase
        db.delete(AnalysisDatabaseHelper.TABLE_NAME, null, null)
        refreshData()
    }
}
