/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/9/2026
 */

package aragones.sergio.readercollection.data.local

import aragones.sergio.readercollection.domain.model.Saga
import kotlinx.coroutines.flow.Flow

interface SagasLocalDataSource {
    fun getAllSagas(): Flow<List<Saga>>
    fun getSaga(id: String): Flow<Saga?>
    suspend fun insertSagas(sagas: List<Saga>)
    suspend fun updateSagas(sagas: List<Saga>)
    suspend fun deleteSagas(sagas: List<Saga>)
}
