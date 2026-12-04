package com.tintcheck.app.data.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AnalysisDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        const val DATABASE_NAME = "vitrascan_tp.db"
        const val DATABASE_VERSION = 2
        const val TABLE_NAME = "analysis_history"

        const val COLUMN_ID = "id"
        const val COLUMN_IMAGE_URI = "imageUri"
        const val COLUMN_TIMESTAMP = "timestamp"
        const val COLUMN_VLT = "vltPercentage"
        const val COLUMN_CATEGORY = "tintCategory"
        const val COLUMN_CONFIDENCE = "confidence"
        const val COLUMN_IS_DEMO = "isDemo"
        const val COLUMN_NOTES = "notes"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = "CREATE TABLE $TABLE_NAME (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_IMAGE_URI TEXT, " +
                "$COLUMN_TIMESTAMP INTEGER, " +
                "$COLUMN_VLT REAL, " +
                "$COLUMN_CATEGORY TEXT, " +
                "$COLUMN_CONFIDENCE REAL, " +
                "$COLUMN_IS_DEMO INTEGER, " +
                "$COLUMN_NOTES TEXT)"
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }
}
