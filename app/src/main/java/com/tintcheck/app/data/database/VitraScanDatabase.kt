package com.tintcheck.app.data.database

import android.content.Context

// Marker class for architectural continuity
class VitraScanDatabase private constructor(context: Context) {
    val helper = AnalysisDatabaseHelper(context)

    companion object {
        @Volatile
        private var INSTANCE: VitraScanDatabase? = null

        fun getInstance(context: Context): VitraScanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: VitraScanDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
