package com.radiofree.wave.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LibraryStationEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class ShortwaveDatabase : RoomDatabase() {
    abstract fun libraryStationDao(): LibraryStationDao

    companion object {
        private const val DATABASE_NAME = "shortwavenet.db"

        fun create(context: Context): ShortwaveDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                ShortwaveDatabase::class.java,
                DATABASE_NAME,
            ).build()
    }
}
