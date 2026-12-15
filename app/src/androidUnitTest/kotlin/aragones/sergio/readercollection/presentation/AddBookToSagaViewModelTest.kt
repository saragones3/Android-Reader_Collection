/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 9/12/2026
 */

@file:Suppress("ktlint:standard:max-line-length", "UnusedFlow")

package aragones.sergio.readercollection.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import aragones.sergio.readercollection.data.BooksRepositoryImpl
import aragones.sergio.readercollection.data.SagasRepositoryImpl
import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.remote.BooksRemoteDataSource
import aragones.sergio.readercollection.data.remote.ImageSearchRemoteDataSource
import aragones.sergio.readercollection.data.remote.SagasRemoteDataSource
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.ErrorModel
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.presentation.addbooktosaga.AddBookToSagaUiState
import aragones.sergio.readercollection.presentation.addbooktosaga.AddBookToSagaViewModel
import aragones.sergio.readercollection.presentation.addbooktosaga.BookUi
import aragones.sergio.readercollection.presentation.addbooktosaga.BooksUi
import aragones.sergio.readercollection.presentation.utils.MainDispatcherRule
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.error_database

@RunWith(RobolectricTestRunner::class)
class AddBookToSagaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testSagaId = "sagaId"
    private val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
        this["sagaId"] = testSagaId
    }
    private val booksFlow = MutableSharedFlow<List<Book>>(replay = Int.MAX_VALUE)
    private val booksLocalDataSource: BooksLocalDataSource = mockk {
        every { retrieveRemoteConfigValues() } just Runs
        every { getAllBooks() } returns booksFlow
    }
    private val booksRemoteDataSource: BooksRemoteDataSource = mockk()
    private val imageSearchRemoteDataSource: ImageSearchRemoteDataSource = mockk()
    private val sagasFlow = MutableSharedFlow<List<Saga>>(replay = Int.MAX_VALUE)
    private val sagasLocalDataSource: SagasLocalDataSource = mockk {
        every { getAllSagas() } returns sagasFlow
    }
    private val sagasRemoteDataSource: SagasRemoteDataSource = mockk()

    private val viewModel = AddBookToSagaViewModel(
        savedStateHandle,
        BooksRepositoryImpl(
            booksLocalDataSource,
            booksRemoteDataSource,
            imageSearchRemoteDataSource,
            sagasLocalDataSource,
            mainDispatcherRule.testDispatcher,
        ),
        SagasRepositoryImpl(
            booksLocalDataSource,
            sagasLocalDataSource,
            sagasRemoteDataSource,
            mainDispatcherRule.testDispatcher,
        ),
    )

    @Test
    fun `WHEN onCreate THEN fetchBooks is called`() = runTest {
        booksFlow.emit(emptyList())
        sagasFlow.emit(emptyList())

        viewModel.onCreate()
        testScheduler.advanceUntilIdle()

        verify(exactly = 2) { booksLocalDataSource.getAllBooks() }
        verify { sagasLocalDataSource.getAllSagas() }
    }

    @Test
    fun `GIVEN books with saga WHEN fetchBooks THEN state is Success with books`() = runTest {
        val book1 = Book("1").copy(sagaId = testSagaId, sagaPosition = 1)
        val book2 = Book("2")
        booksFlow.emit(listOf(book1, book2))
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagasFlow.emit(listOf(saga))

        viewModel.state.test {
            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )

            viewModel.fetchBooks()

            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = true,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )
            assertEquals(
                AddBookToSagaUiState.Success(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(2),
                    books = BooksUi(
                        listOf(
                            BookUi(
                                id = "1",
                                author = "",
                                saga = "Harry Potter",
                            ),
                            BookUi(
                                id = "2",
                                author = "",
                            ),
                        ),
                    ),
                    selectedBookId = null,
                ),
                awaitItem(),
            )
        }
        verify(exactly = 2) { booksLocalDataSource.getAllBooks() }
        verify { sagasLocalDataSource.getAllSagas() }
    }

    @Test
    fun `GIVEN books without saga WHEN fetchBooks THEN state is Success with books`() = runTest {
        val book1 = Book("1")
        val book2 = Book("2")
        booksFlow.emit(listOf(book1, book2))
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagasFlow.emit(listOf(saga))

        viewModel.state.test {
            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )

            viewModel.fetchBooks()

            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = true,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )
            assertEquals(
                AddBookToSagaUiState.Success(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                    books = BooksUi(
                        listOf(
                            BookUi(
                                id = "1",
                                author = "",
                            ),
                            BookUi(
                                id = "2",
                                author = "",
                            ),
                        ),
                    ),
                    selectedBookId = null,
                ),
                awaitItem(),
            )
        }
        verify(exactly = 2) { booksLocalDataSource.getAllBooks() }
        verify { sagasLocalDataSource.getAllSagas() }
    }

    @Test
    fun `GIVEN no books WHEN fetchBooks THEN state is Empty`() = runTest {
        booksFlow.emit(emptyList())
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagasFlow.emit(listOf(saga))

        viewModel.state.test {
            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )

            viewModel.fetchBooks()

            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = true,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )
            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )
        }
        verify(exactly = 2) { booksLocalDataSource.getAllBooks() }
        verify { sagasLocalDataSource.getAllSagas() }
    }

    @Test
    fun `GIVEN text WHEN searchBooks THEN query is updated`() = runTest {
        viewModel.state.test {
            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )

            viewModel.searchBooks("value")

            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "value",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `GIVEN books WHEN selectBook THEN state is updated with selected book`() = runTest {
        val book1 = Book("1")
        booksFlow.emit(listOf(book1))
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagasFlow.emit(listOf(saga))
        viewModel.fetchBooks()
        testScheduler.advanceUntilIdle()

        viewModel.state.test {
            assertEquals(
                AddBookToSagaUiState.Success(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                    books = BooksUi(
                        listOf(
                            BookUi(
                                id = "1",
                                author = "",
                            ),
                        ),
                    ),
                    selectedBookId = null,
                ),
                awaitItem(),
            )

            viewModel.selectBook("1")

            assertEquals(
                AddBookToSagaUiState.Success(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                    books = BooksUi(
                        listOf(
                            BookUi(
                                id = "1",
                                author = "",
                            ),
                        ),
                    ),
                    selectedBookId = "1",
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `GIVEN no books WHEN selectBook THEN nothing`() = runTest {
        booksFlow.emit(emptyList())
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagasFlow.emit(listOf(saga))
        viewModel.fetchBooks()
        testScheduler.advanceUntilIdle()

        viewModel.state.test {
            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )

            viewModel.selectBook("1")

            expectNoEvents()
        }
    }

    @Test
    fun `GIVEN position WHEN setPosition THEN updates state with new position`() = runTest {
        viewModel.state.test {
            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )

            viewModel.setPosition(2)

            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(2),
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `GIVEN position less than 1 WHEN setPosition THEN nothing`() = runTest {
        viewModel.state.test {
            assertEquals(
                AddBookToSagaUiState.Empty(
                    query = "",
                    isLoading = false,
                    selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
                ),
                awaitItem(),
            )

            viewModel.setPosition(0)

            expectNoEvents()
        }
    }

    @Test
    fun `GIVEN success response WHEN addBookToSaga THEN book is added`() = runTest {
        val book1 = Book("1")
        booksFlow.emit(listOf(book1))
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagasFlow.emit(listOf(saga))
        viewModel.fetchBooks()
        testScheduler.advanceUntilIdle()
        viewModel.selectBook("1")
        coEvery { booksLocalDataSource.getBook(any()) } returns book1
        coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

        viewModel.isBookAdded.test {
            assertEquals(false, awaitItem())

            viewModel.addBookToSaga()

            assertEquals(true, awaitItem())
        }
        coVerify { booksLocalDataSource.getBook("1") }
        coVerify {
            booksLocalDataSource.updateBooks(
                listOf(book1.copy(sagaId = testSagaId, sagaPosition = 1)),
            )
        }
    }

    @Test
    fun `GIVEN failure response WHEN addBookToSaga THEN show error`() = runTest {
        val book1 = Book("1")
        booksFlow.emit(listOf(book1))
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagasFlow.emit(listOf(saga))
        viewModel.fetchBooks()
        testScheduler.advanceUntilIdle()
        viewModel.selectBook("1")
        coEvery { booksLocalDataSource.getBook(any()) } throws RuntimeException("Database error")

        viewModel.addBookError.test {
            assertEquals(null, awaitItem())

            viewModel.addBookToSaga()

            assertEquals(
                ErrorModel("", Res.string.error_database),
                awaitItem(),
            )
        }
        coVerify { booksLocalDataSource.getBook("1") }
        coVerify(exactly = 0) { booksLocalDataSource.updateBooks(any()) }
    }

    @Test
    fun `GIVEN dialog shown WHEN closeDialogs THEN dialog is reset`() = runTest {
        val book1 = Book("1")
        booksFlow.emit(listOf(book1))
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagasFlow.emit(listOf(saga))
        viewModel.fetchBooks()
        testScheduler.advanceUntilIdle()
        viewModel.selectBook("1")
        coEvery { booksLocalDataSource.getBook(any()) } throws RuntimeException("Database error")

        viewModel.addBookError.test {
            assertEquals(null, awaitItem())
            viewModel.addBookToSaga()
            assertEquals(
                ErrorModel("", Res.string.error_database),
                awaitItem(),
            )

            viewModel.closeDialogs()

            assertEquals(null, awaitItem())
        }
    }

    @Test
    fun `GIVEN no dialog shown WHEN closeDialogs THEN do nothing`() = runTest {
        viewModel.addBookError.test {
            assertEquals(null, awaitItem())

            viewModel.closeDialogs()

            expectNoEvents()
        }
    }
}
