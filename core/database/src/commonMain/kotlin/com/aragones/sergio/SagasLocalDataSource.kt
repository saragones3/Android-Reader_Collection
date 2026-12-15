/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/9/2026
 */

package com.aragones.sergio

import com.aragones.sergio.model.Saga
import kotlinx.coroutines.flow.Flow

class SagasLocalDataSource(
    private val sagaDao: SagaDao,
) {

    //region Public methods
    fun getAllSagas(): Flow<List<Saga>> = sagaDao.getAllSagas()

    fun getSaga(id: String): Flow<Saga?> = sagaDao.getSaga(id)

    suspend fun insertSagas(sagas: List<Saga>) = sagaDao.insertSagas(sagas)

    suspend fun updateSagas(sagas: List<Saga>) = sagaDao.updateSagas(sagas)

    suspend fun deleteSagas(sagas: List<Saga>) = sagaDao.deleteSagas(sagas)
    //endregion
}
