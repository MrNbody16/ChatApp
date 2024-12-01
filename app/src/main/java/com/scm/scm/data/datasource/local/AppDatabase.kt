package com.scm.scm.data.datasource.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.scm.scm.domain.model.User

@Database(entities = [User::class] , version = 1)
abstract class AppDatabase : RoomDatabase() {
    companion object {
        @Volatile
        private var INSTANCE : AppDatabase? = null

        fun getInstance(context : Context) : AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE = Room.databaseBuilder(context.applicationContext ,
                    AppDatabase::class.java , "scm").fallbackToDestructiveMigration().build()
                INSTANCE!!
            }
        }
    }
}