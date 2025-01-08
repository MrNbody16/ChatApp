package com.scm.scm.data.repository

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.VLanEntity

class VLanRepo(override val context: Context) : Repository {
    private val db = AppDatabase.getInstance(context)

    suspend fun updateVLan(vLanEntity: VLanEntity) = db.vLanDao().update(vLanEntity)
    suspend fun updateVLan(vararg vLanEntity: VLanEntity) = db.vLanDao().update(*vLanEntity)

    suspend fun addVLan(vLanEntity: VLanEntity) = db.vLanDao().insert(vLanEntity)
    suspend fun addVLan(vararg vLanEntity: VLanEntity) = db.vLanDao().insert(*vLanEntity)

    fun getAllVLands() = db.vLanDao().getAllVLans()
    fun getActive() = db.vLanDao().getActive()


}