package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [StudentEntity::class, AttendanceRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RahimiyahDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile
        private var instance: RahimiyahDatabase? = null

        fun getInstance(context: Context): RahimiyahDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RahimiyahDatabase::class.java,
                    "darul_uloom_rahimiyah.db"
                ).build().also { instance = it }
            }
        }
    }
}
