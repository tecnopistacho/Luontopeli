package com.example.luontopeli.data.local

import androidx.room.Database
import com.example.luontopeli.data.local.entity.*
import androidx.room.RoomDatabase
import androidx.room.Room
import android.content.Context
import com.example.luontopeli.data.local.dao.*

@Database(
    entities = [
        NatureSpot::class,
        WalkSession::class   // Viikolta 2
    ],
    version = 2,             // ← Kasvatettu 1→2 koska lisättiin NatureSpot
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun natureSpotDao(): NatureSpotDao
    abstract fun walkSessionDao(): WalkSessionDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "luontopeli_database"
                )
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}

// Week 4 OK (päivitetty)

