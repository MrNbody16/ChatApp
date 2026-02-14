package com.scm.scm.data.datasource.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.scm.scm.data.datasource.local.dao.BitMapsDao
import com.scm.scm.data.datasource.local.dao.BufferedMessagesDao
import com.scm.scm.data.datasource.local.dao.ChatDao
import com.scm.scm.data.datasource.local.dao.FileListDao
import com.scm.scm.data.datasource.local.dao.LastMessageDao
import com.scm.scm.data.datasource.local.dao.MessageDao
import com.scm.scm.data.datasource.local.dao.UserDao
import com.scm.scm.data.datasource.local.dao.VLanDao
import com.scm.scm.data.datasource.local.db.converters.Converters
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.BufferedMessageEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.data.model.VLanEntity

@Database(
    entities = [UserEntity::class, ChatEntity::class, FileItemEntity::class,
        MessageEntity::class, LastMessageEntity::class , VLanEntity::class , BitMapSpecsEntity::class , BufferedMessageEntity::class ], version = 1 ,
    views = [ProfiledUser::class , ProfiledChat::class , MessageModel::class ]
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun fileListDao(): FileListDao
    abstract fun lastMessageDao(): LastMessageDao
    abstract fun messageDao(): MessageDao
    abstract fun userDao(): UserDao
    abstract fun vLanDao() : VLanDao
    abstract fun bitMapsDao() : BitMapsDao
    abstract fun bufferedMessagesDao() : BufferedMessagesDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java, "scm"
                ).fallbackToDestructiveMigration().build()
                INSTANCE!!
            }
        }
    }
}