package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import com.scm.scm.domain.model.Message


@Dao
interface MessageDao {

    @Insert
    suspend fun insert(message : Message)

    @Insert
    suspend fun insert(vararg messages : Message)

    @Update
    suspend fun update(message: Message)

    @Update
    suspend fun update(vararg message: Message)

}