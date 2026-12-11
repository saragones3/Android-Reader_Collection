/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 6/10/2026
 */

package aragones.sergio.readercollection.data

import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.remote.SagasRemoteDataSource
import aragones.sergio.readercollection.data.remote.model.SagaResponse
import aragones.sergio.readercollection.domain.SagasRepository
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.domain.toDomain
import aragones.sergio.readercollection.domain.toRemoteData
import com.aragones.sergio.util.extensions.currentTime
import kotlin.collections.firstOrNull
import kotlin.collections.map
import kotlin.collections.orEmpty
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

class SagasRepositoryImpl(
    private val booksLocalDataSource: BooksLocalDataSource,
    private val sagasLocalDataSource: SagasLocalDataSource,
    private val sagasRemoteDataSource: SagasRemoteDataSource,
    private val ioDispatcher: CoroutineDispatcher,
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

    override fun getSaga(sagaId: String): Flow<Saga?> = combine(
        sagasLocalDataSource.getSaga(sagaId),
        booksLocalDataSource.getBooksBySaga(sagaId),
    ) { saga, books ->
        saga?.copy(
            books = books
                .filter { it.sagaId == saga.id }
                .sortedBy { it.sagaPosition },
        )
    }.distinctUntilChanged()

    override suspend fun loadSagas(uuid: String): Result<Unit> = withContext(ioDispatcher) {
        withTimeout(TIMEOUT) {
            sagasRemoteDataSource.getSagas(uuid)
        }.fold(
            onSuccess = { remoteSagas ->
                sagasLocalDataSource.insertSagas(
                    remoteSagas.map { it.toDomain() },
                )
                Result.success(Unit)
            },
            onFailure = {
                Result.failure(it)
            },
        )
    }

    override suspend fun syncSagas(uuid: String): Result<Unit> = withContext(ioDispatcher) {
        val remoteSagas = withTimeout(TIMEOUT) {
            sagasRemoteDataSource.getSagas(uuid)
        }.fold(
            onSuccess = { it },
            onFailure = { emptyList() },
        )
        val localSagas = sagasLocalDataSource.getAllSagas().firstOrNull().orEmpty()

        val disabledContent = arrayListOf<SagaResponse>()
        for (remoteSaga in remoteSagas) {
            if (localSagas.firstOrNull { it.id == remoteSaga.id } == null) {
                disabledContent.add(remoteSaga)
            }
        }
        val currentSagas = localSagas.map {
            it.toRemoteData()
        }
        withTimeout(TIMEOUT) {
            sagasRemoteDataSource.syncSagas(
                uuid = uuid,
                sagasToSave = currentSagas,
                sagasToRemove = disabledContent,
            )
        }.fold(
            onSuccess = {
                Result.success(Unit)
            },
            onFailure = {
                Result.failure(it)
            },
        )
    }

    override suspend fun createSaga(name: String): Result<Saga> = runCatching {
        val sagaId = currentTime().toString()
        val saga = Saga(id = sagaId, name = name, books = emptyList())
        sagasLocalDataSource.insertSagas(listOf(saga))
        saga
    }

    override suspend fun updateSaga(saga: Saga): Result<Saga> = runCatching {
        sagasLocalDataSource.updateSagas(listOf(saga))
        if (saga.books.isNotEmpty()) {
            booksLocalDataSource.updateBooks(saga.books)
        }
        saga
    }

    override suspend fun deleteSaga(sagaId: String): Result<Unit> = runCatching {
        val saga = sagasLocalDataSource.getSaga(sagaId).firstOrNull()
        if (saga != null) {
            val books = booksLocalDataSource.getAllBooks().firstOrNull().orEmpty()
            val booksToUpdate = books.filter { it.sagaId == sagaId }.map {
                it.copy(sagaId = null, sagaPosition = -1)
            }
            if (booksToUpdate.isNotEmpty()) {
                booksLocalDataSource.updateBooks(booksToUpdate)
            }
            sagasLocalDataSource.deleteSagas(listOf(saga))
        }
        Result.success(Unit)
    }

    override suspend fun addBookToSaga(
        sagaId: String,
        bookId: String,
        position: Int,
    ): Result<Unit> = runCatching {
        val book = booksLocalDataSource.getBook(bookId)
        if (book != null) {
            val updatedBook = book.copy(sagaId = sagaId, sagaPosition = position)
            booksLocalDataSource.updateBooks(listOf(updatedBook))
        }
    }

    override suspend fun removeBookFromSaga(bookId: String): Result<Unit> = runCatching {
        val book = booksLocalDataSource.getBook(bookId)
        if (book != null) {
            val updatedBook = book.copy(sagaId = null, sagaPosition = -1)
            booksLocalDataSource.updateBooks(listOf(updatedBook))
        }
    }

    override suspend fun resetTable(): Result<Unit> = runCatching {
        val sagas = sagasLocalDataSource.getAllSagas().firstOrNull().orEmpty()
        sagasLocalDataSource.deleteSagas(sagas)
    }
}

private val TIMEOUT = 10.seconds
