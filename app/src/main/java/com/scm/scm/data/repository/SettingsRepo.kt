package com.scm.scm.data.repository

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity

class SettingsRepo(override val context: Context) : Repository {
    private val db = AppDatabase.getInstance(context)

    fun getFileAsFlow (related : String , purpose: FileItemEntity.Purpose) = db.fileListDao().getFileAsFlow(purpose , related)
    fun profileBitmapColors() = db.bitMapsDao().getSpecsAsFlow(purpose = BitMapSpecsEntity.Purpose.PROFILE)


}