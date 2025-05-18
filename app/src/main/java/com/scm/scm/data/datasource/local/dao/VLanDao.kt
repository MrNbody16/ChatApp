package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.VLanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VLanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vlan : VLanEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg vlan : VLanEntity): Array<Long>

    @Delete
    suspend fun delete(vlan : VLanEntity)
    @Delete
    suspend fun delete(vararg vlan : VLanEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vlan : VLanEntity)
    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vararg vlan : VLanEntity)


    @Query("SELECT * FROM vlan")
    fun getAllVLans() : Flow<List<VLanEntity>>


    @Query("SELECT * FROM vlan WHERE status = 1")
    fun getActive() : Flow<VLanEntity>






}