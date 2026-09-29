/*
 * Copyright (c) 2024 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 19/11/2020
 */

package aragones.sergio.readercollection.data

import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.remote.BooksRemoteDataSource
import aragones.sergio.readercollection.data.remote.ImageSearchRemoteDataSource
import aragones.sergio.readercollection.data.remote.model.BackupResponse
import aragones.sergio.readercollection.data.remote.model.BookResponse
import aragones.sergio.readercollection.data.remote.model.OpenLibraryDoc
import aragones.sergio.readercollection.domain.BooksRepository
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.toDomain
import aragones.sergio.readercollection.domain.toRemoteData
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray

class BooksRepositoryImpl(
    private val booksLocalDataSource: BooksLocalDataSource,
    private val booksRemoteDataSource: BooksRemoteDataSource,
    private val imageSearchRemoteDataSource: ImageSearchRemoteDataSource,
    private val sagasLocalDataSource: SagasLocalDataSource,
    private val ioDispatcher: CoroutineDispatcher,
) : BooksRepository {

    private val jsonDecoder = Json {
        ignoreUnknownKeys = false
    }
    private val jsonEncoder = Json {
        encodeDefaults = true
    }

    init {
        booksLocalDataSource.retrieveRemoteConfigValues()
    }

    //region Public methods
    override suspend fun loadBooks(uuid: String): Result<Unit> = withContext(ioDispatcher) {
        withTimeout(TIMEOUT) {
            booksRemoteDataSource.getBooks(uuid)
        }.fold(
            onSuccess = { remoteBooks ->
                booksLocalDataSource.insertBooks(
                    remoteBooks.map { it.toDomain() },
                )
                Result.success(Unit)
            },
            onFailure = {
                Result.failure(it)
            },
        )
    }

    override suspend fun syncBooks(uuid: String): Result<Unit> = withContext(ioDispatcher) {
        val remoteBooks = withTimeout(TIMEOUT) {
            booksRemoteDataSource.getBooks(uuid)
        }.fold(
            onSuccess = { it },
            onFailure = { emptyList() },
        )
        val localBooks = booksLocalDataSource.getAllBooks().firstOrNull().orEmpty()

        val disabledContent = arrayListOf<BookResponse>()
        for (remoteBook in remoteBooks) {
            if (localBooks.firstOrNull { it.id == remoteBook.id } == null) {
                disabledContent.add(remoteBook)
            }
        }
        val currentBooks = localBooks.map {
            it.toRemoteData()
        }
        withTimeout(TIMEOUT) {
            booksRemoteDataSource.syncBooks(
                uuid = uuid,
                booksToSave = currentBooks,
                booksToRemove = disabledContent,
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

    override fun getBooks(): Flow<List<Book>> = booksLocalDataSource
        .getAllBooks()
        .distinctUntilChanged()

    override fun getReadBooks(): Flow<List<Book>> = booksLocalDataSource
        .getReadBooks()
        .distinctUntilChanged()

    override suspend fun importDataFrom(jsonData: String): Result<Unit> = runCatching {
        val jsonElement = jsonDecoder.parseToJsonElement(jsonData)
        if (jsonElement is JsonArray) {
            val books = jsonDecoder
                .decodeFromString<List<BookResponse?>>(jsonData)
                .mapNotNull { it }
            booksLocalDataSource.importDataFrom(books.map { it.toDomain() })
        } else {
            val backup = jsonDecoder.decodeFromString<BackupResponse>(jsonData)
            val books = backup.books.map { it.toDomain() }
            val sagas = backup.sagas.map { it.toDomain() }
            booksLocalDataSource.importDataFrom(books)
            sagasLocalDataSource.insertSagas(sagas)
        }
    }

    override suspend fun exportDataTo(): Result<String> = runCatching {
        val books = booksLocalDataSource
            .getAllBooks()
            .firstOrNull()
            ?.map { it.toRemoteData() }
            .orEmpty()
        val sagas = sagasLocalDataSource
            .getAllSagas()
            .firstOrNull()
            ?.map { it.toRemoteData() }
            .orEmpty()
        val backup = BackupResponse(books = books, sagas = sagas)
        val jsonString = jsonEncoder.encodeToString(backup)
        return Result.success(jsonString)
    }

    override suspend fun getBook(id: String): Result<Pair<Book, Boolean>> = runCatching {
        booksLocalDataSource.getBook(id)
    }.fold(
        onSuccess = { localBook ->
            if (localBook != null) {
                Result.success(localBook to true)
            } else {
                withTimeout(TIMEOUT) {
                    booksRemoteDataSource.getBook(id)
                }.fold(
                    onSuccess = {
                        Result.success(it.toDomain() to false)
                    },
                    onFailure = {
                        Result.failure(it)
                    },
                )
            }
        },
        onFailure = {
            Result.failure(it)
        },
    )

    override suspend fun createBook(newBook: Book): Result<Unit> = runCatching {
        booksLocalDataSource.insertBooks(listOf(newBook))
    }

    override suspend fun setBook(book: Book): Result<Book> = runCatching {
        booksLocalDataSource.updateBooks(listOf(book))
        return Result.success(book)
    }

    override suspend fun setBooks(books: List<Book>): Result<Unit> = runCatching {
        booksLocalDataSource.updateBooks(books)
    }

    override suspend fun deleteBook(bookId: String): Result<Unit> = runCatching {
        val book = booksLocalDataSource.getBook(bookId)
        if (book != null) {
            booksLocalDataSource.deleteBooks(listOf(book))
        }
        Result.success(Unit)
    }

    override suspend fun resetTable(): Result<Unit> = runCatching {
        val books = booksLocalDataSource.getAllBooks().firstOrNull().orEmpty()
        booksLocalDataSource.deleteBooks(books)
        Result.success(Unit)
    }

    override suspend fun searchBooks(
        query: String,
        filter: String,
        page: Int,
        order: String?,
    ): Result<List<Book>> = withTimeout(TIMEOUT) {
        withContext(ioDispatcher) {
            booksRemoteDataSource.searchBooks(query, filter, page, order)
        }
    }.fold(
        onSuccess = { books ->
            Result.success(books.items?.map { it.toDomain() } ?: listOf())
        },
        onFailure = {
            Result.failure(it)
        },
    )

    override fun fetchRemoteConfigValues(language: String) {
        booksRemoteDataSource.fetchRemoteConfigValues(language) {
            booksLocalDataSource.saveRemoteConfigValues()
        }
    }

    override suspend fun getBooksFrom(uuid: String): Result<List<Book>> = withTimeout(TIMEOUT) {
        booksRemoteDataSource.getBooks(uuid)
    }.fold(
        onSuccess = { remoteBooks ->
            Result.success(remoteBooks.map { it.toDomain() })
        },
        onFailure = {
            Result.failure(it)
        },
    )

    override suspend fun getFriendBook(friendId: String, bookId: String): Result<Book> =
        withTimeout(TIMEOUT) {
            booksRemoteDataSource.getFriendBook(friendId, bookId)
        }.fold(
            onSuccess = {
                Result.success(it.toDomain())
            },
            onFailure = {
                Result.failure(it)
            },
        )

    override suspend fun searchImagesFor(title: String): Result<List<OpenLibraryDoc>> =
        withContext(ioDispatcher) {
            withTimeout(TIMEOUT) {
                imageSearchRemoteDataSource.searchImages(title)
            }.fold(
                onSuccess = {
                    Result.success(it)
                },
                onFailure = {
                    Result.failure(it)
                },
            )
        }
    //endregion
}

private val TIMEOUT = 10.seconds