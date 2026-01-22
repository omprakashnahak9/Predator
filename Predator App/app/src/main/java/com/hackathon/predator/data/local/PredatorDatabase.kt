package com.hackathon.predator.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hackathon.predator.data.model.Alert
import com.hackathon.predator.data.model.Camera

@Database(
    entities = [Camera::class, Alert::class],
    version = 1,
    exportSchema = false
)
abstract class PredatorDatabase : RoomDatabase() {
    abstract fun cameraDao(): CameraDao
    abstract fun alertDao(): AlertDao

    companion object {
        @Volatile
        private var INSTANCE: PredatorDatabase? = null

        fun getDatabase(context: Context): PredatorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PredatorDatabase::class.java,
                    "predator_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
