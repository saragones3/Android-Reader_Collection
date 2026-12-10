/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 6/10/2026
 */

package aragones.sergio.readercollection.domain

import aragones.sergio.readercollection.domain.model.Saga
import kotlinx.coroutines.flow.Flow

interface SagasRepository {
    fun getSagas(): Flow<List<Saga>>
    fun getSaga(sagaId: String): Flow<Saga?>
    suspend fun loadSagas(uuid: String): Result<Unit>
    suspend fun syncSagas(uuid: String): Result<Unit>
    suspend fun createSaga(name: String): Result<Saga>
    suspend fun updateSaga(saga: Saga): Result<Saga>
    suspend fun deleteSaga(sagaId: String): Result<Unit>
    suspend fun addBookToSaga(sagaId: String, bookId: String, position: Int): Result<Unit>
    suspend fun removeBookFromSaga(bookId: String): Result<Unit>
    suspend fun resetTable(): Result<Unit>
}
