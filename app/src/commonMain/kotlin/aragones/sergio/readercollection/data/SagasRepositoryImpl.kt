/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 6/10/2026
 */

package aragones.sergio.readercollection.data

import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.domain.SagasRepository
import aragones.sergio.readercollection.domain.model.Saga
import com.aragones.sergio.util.extensions.currentTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class SagasRepositoryImpl(
    private val booksLocalDataSource: BooksLocalDataSource,
    private val sagasLocalDataSource: SagasLocalDataSource,
) : SagasRepository {

    override fun getSagas(): Flow<List<Saga>> = combine(
        sagasLocalDataSource.getAllSagas(),
        booksLocalDataSource.getAllBooks(),
    ) { sagas, books ->
        sagas.map { saga ->
            saga.copy(
                books = books
                    .filter { it.sagaId == saga.id }
                    .sortedBy { it.sagaPosition },
            )
        }
    }.distinctUntilChanged()

    override suspend fun createSaga(name: String): Result<Saga> = runCatching {
        val sagaId = currentTime().toString()
        val saga = Saga(id = sagaId, name = name, books = emptyList())
        sagasLocalDataSource.insertSagas(listOf(saga))
        saga
    }
}