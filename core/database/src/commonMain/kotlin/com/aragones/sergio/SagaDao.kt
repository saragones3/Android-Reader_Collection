/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 28/9/2026
 */

package com.aragones.sergio

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aragones.sergio.model.Saga
import kotlinx.coroutines.flow.Flow

@Dao
interface SagaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSagas(sagas: List<Saga>)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSagas(sagas: List<Saga>)

    @Delete
    suspend fun deleteSagas(sagas: List<Saga>)

    @Query("SELECT * FROM saga")
    fun getAllSagas(): Flow<List<Saga>>

    @Query("SELECT * FROM saga WHERE id == :id")
    fun getSaga(id: String): Flow<Saga?>
}
