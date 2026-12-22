/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 5/11/2026
 */

@file:Suppress("ktlint:standard:max-line-length", "UnusedFlow")

package aragones.sergio.readercollection.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import aragones.sergio.readercollection.data.SagasRepositoryImpl
import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.remote.SagasRemoteDataSource
import aragones.sergio.readercollection.data.remote.model.GenreResponse
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.ErrorModel
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.presentation.sagadetail.BookUi
import aragones.sergio.readercollection.presentation.sagadetail.BookUi.Position
import aragones.sergio.readercollection.presentation.sagadetail.BooksUi
import aragones.sergio.readercollection.presentation.sagadetail.SagaDetailUiState
import aragones.sergio.readercollection.presentation.sagadetail.SagaDetailViewModel
import aragones.sergio.readercollection.presentation.sagadetail.SagaUi
import aragones.sergio.readercollection.presentation.utils.MainDispatcherRule
import com.aragones.sergio.util.Constants
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.book_remove_confirmation
import reader_collection.app.generated.resources.error_database
import reader_collection.app.generated.resources.ordinal_eighth
import reader_collection.app.generated.resources.ordinal_else
import reader_collection.app.generated.resources.ordinal_fifth
import reader_collection.app.generated.resources.ordinal_first
import reader_collection.app.generated.resources.ordinal_fourth
import reader_collection.app.generated.resources.ordinal_ninth
import reader_collection.app.generated.resources.ordinal_second
import reader_collection.app.generated.resources.ordinal_seventh
import reader_collection.app.generated.resources.ordinal_sixth
import reader_collection.app.generated.resources.ordinal_tenth
import reader_collection.app.generated.resources.ordinal_third

@RunWith(RobolectricTestRunner::class)
class SagaDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testSagaId = "sagaId"
    private val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
        this["sagaId"] = testSagaId
    }
    private val booksFlow = MutableSharedFlow<List<Book>>(replay = Int.MAX_VALUE)
    private val booksLocalDataSource: BooksLocalDataSource = mockk {
        every { retrieveRemoteConfigValues() } just Runs
        every { getBooksBySaga(testSagaId) } returns booksFlow
    }
    private val sagaFlow = MutableSharedFlow<Saga?>(replay = Int.MAX_VALUE)
    private val sagasLocalDataSource: SagasLocalDataSource = mockk {
        every { getSaga(testSagaId) } returns sagaFlow
    }
    private val sagasRemoteDataSource: SagasRemoteDataSource = mockk()
    private val viewModel = SagaDetailViewModel(
        state = savedStateHandle,
        sagasRepository = SagasRepositoryImpl(
            booksLocalDataSource,
            sagasLocalDataSource,
            sagasRemoteDataSource,
            mainDispatcherRule.testDispatcher,
        ),
    )

    @Test
    fun `WHEN onCreate THEN fetchSaga is called`() = runTest {
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagaFlow.emit(saga)
        booksFlow.emit(emptyList())

        viewModel.state.test {
            assertEquals(SagaDetailUiState(), awaitItem())

            viewModel.onCreate()

            assertEquals(SagaDetailUiState(isLoading = true), awaitItem())
            assertEquals(
                SagaDetailUiState(
                    saga = SagaUi(
                        id = testSagaId,
                        name = "Harry Potter",
                        author = "",
                        books = BooksUi(),
                    ),
                    isLoading = false,
                ),
                awaitItem(),
            )
        }
        verify { sagasLocalDataSource.getSaga(testSagaId) }
        verify { booksLocalDataSource.getBooksBySaga(testSagaId) }
        confirmVerified(
            sagasLocalDataSource,
            booksLocalDataSource,
        )
    }

    @Test
    fun `GIVEN saga WHEN fetchSaga THEN getSaga is called and state is updated`() = runTest {
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagaFlow.emit(saga)
        val generalBook = Book("").copy(
            authors = listOf("J.K. Rowling"),
            categories = listOf(
                GenreResponse("1", "Fiction"),
                GenreResponse("2", "Fantasy"),
            ),
            sagaId = testSagaId,
        )
        val book1 = generalBook.copy(
            id = "1",
            title = "Book 1",
            sagaPosition = 1,
        )
        val book2 = generalBook.copy(
            id = "2",
            title = "Book 2",
            categories = generalBook.categories?.let {
                val list = it.toMutableList()
                list.add(GenreResponse("3", "Other"))
                list
            },
            sagaPosition = 2,
        )
        val book3 = generalBook.copy(
            id = "3",
            title = "Book 3",
            sagaPosition = 3,
        )
        val book4 = generalBook.copy(
            id = "4",
            title = "Book 4",
            categories = generalBook.categories?.let {
                val list = it.toMutableList()
                list.add(GenreResponse("3", "Other"))
                list.add(GenreResponse("4", "Another"))
                list
            },
            sagaPosition = 4,
        )
        val book5 = generalBook.copy(
            id = "5",
            title = "Book 5",
            sagaPosition = 5,
        )
        val book6 = generalBook.copy(
            id = "6",
            title = "Book 6",
            categories = generalBook.categories?.let {
                val list = it.toMutableList()
                list.add(GenreResponse("3", "Other"))
                list.add(GenreResponse("5", "Different one"))
                list
            },
            sagaPosition = 6,
        )
        val book7 = generalBook.copy(
            id = "7",
            title = "Book 7",
            sagaPosition = 7,
        )
        val book8 = generalBook.copy(
            id = "8",
            title = "Book 8",
            categories = generalBook.categories?.let {
                val list = it.toMutableList()
                list.add(GenreResponse("6", "New one"))
                list
            },
            sagaPosition = 8,
        )
        val book9 = generalBook.copy(
            id = "9",
            title = "Book 9",
            sagaPosition = 9,
        )
        val book10 = generalBook.copy(
            id = "10",
            title = "Book 10",
            sagaPosition = 10,
        )
        val book11 = generalBook.copy(
            id = "11",
            title = "Book 11",
            sagaPosition = 11,
        )
        booksFlow.emit(
            listOf(book2, book10, book3, book7, book5, book1, book4, book8, book6, book11, book9),
        )

        viewModel.state.test {
            assertEquals(SagaDetailUiState(), awaitItem())

            viewModel.fetchSaga()

            assertEquals(SagaDetailUiState(isLoading = true), awaitItem())
            assertEquals(
                SagaDetailUiState(
                    saga = SagaUi(
                        id = testSagaId,
                        name = "Harry Potter",
                        author = "J.K. Rowling",
                        category = "Fantasy, Fiction",
                        books = BooksUi(
                            listOf(
                                BookUi(
                                    id = "1",
                                    title = "Book 1",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(1, Res.string.ordinal_first),
                                ),
                                BookUi(
                                    id = "2",
                                    title = "Book 2",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(2, Res.string.ordinal_second),
                                ),
                                BookUi(
                                    id = "3",
                                    title = "Book 3",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(3, Res.string.ordinal_third),
                                ),
                                BookUi(
                                    id = "4",
                                    title = "Book 4",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(4, Res.string.ordinal_fourth),
                                ),
                                BookUi(
                                    id = "5",
                                    title = "Book 5",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(5, Res.string.ordinal_fifth),
                                ),
                                BookUi(
                                    id = "6",
                                    title = "Book 6",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(6, Res.string.ordinal_sixth),
                                ),
                                BookUi(
                                    id = "7",
                                    title = "Book 7",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(7, Res.string.ordinal_seventh),
                                ),
                                BookUi(
                                    id = "8",
                                    title = "Book 8",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(8, Res.string.ordinal_eighth),
                                ),
                                BookUi(
                                    id = "9",
                                    title = "Book 9",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(9, Res.string.ordinal_ninth),
                                ),
                                BookUi(
                                    id = "10",
                                    title = "Book 10",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(10, Res.string.ordinal_tenth),
                                ),
                                BookUi(
                                    id = "11",
                                    title = "Book 11",
                                    author = "J.K. Rowling",
                                    pageCount = 0,
                                    sagaPosition = Position(11, Res.string.ordinal_else),
                                ),
                            ),
                        ),
                    ),
                    isLoading = false,
                ),
                awaitItem(),
            )
        }
        verify { sagasLocalDataSource.getSaga(testSagaId) }
        verify { booksLocalDataSource.getBooksBySaga(testSagaId) }
        confirmVerified(
            sagasLocalDataSource,
            booksLocalDataSource,
        )
    }

    @Test
    fun `GIVEN no saga WHEN fetchSaga THEN getSaga is called and state is not updated`() = runTest {
        sagaFlow.emit(null)
        booksFlow.emit(emptyList())

        viewModel.state.test {
            assertEquals(SagaDetailUiState(), awaitItem())

            viewModel.fetchSaga()

            assertEquals(SagaDetailUiState(isLoading = true), awaitItem())
            testScheduler.advanceUntilIdle()
            expectNoEvents()
        }
        verify { sagasLocalDataSource.getSaga(testSagaId) }
        verify { booksLocalDataSource.getBooksBySaga(testSagaId) }
        confirmVerified(
            sagasLocalDataSource,
            booksLocalDataSource,
        )
    }

    @Test
    fun `WHEN enableEdition THEN state is updated with edition true`() = runTest {
        viewModel.state.test {
            assertEquals(SagaDetailUiState(), awaitItem())

            viewModel.enableEdition()

            assertEquals(SagaDetailUiState(isEditing = true), awaitItem())
        }
    }

    @Test
    fun `WHEN cancelEdition THEN state is updated with edition false`() = runTest {
        val saga = Saga(testSagaId, "", emptyList())
        sagaFlow.emit(saga)
        booksFlow.emit(emptyList())

        viewModel.fetchSaga()
        testScheduler.advanceUntilIdle()
        viewModel.enableEdition()

        viewModel.state.test {
            assertEquals(
                SagaDetailUiState(
                    saga = SagaUi(id = testSagaId),
                    isEditing = true,
                ),
                awaitItem(),
            )

            viewModel.cancelEdition()

            assertEquals(
                SagaDetailUiState(
                    saga = SagaUi(id = testSagaId),
                    isEditing = false,
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `GIVEN name WHEN setSagaName THEN state is updated with name`() = runTest {
        viewModel.state.test {
            assertEquals(SagaDetailUiState(), awaitItem())

            viewModel.setSagaName("New name")

            assertEquals(SagaDetailUiState(SagaUi(name = "New name")), awaitItem())
        }
    }

    @Test
    fun `GIVEN success response WHEN saveSaga THEN saga is updated and edition is disabled`() =
        runTest {
            val saga = Saga(testSagaId, "Harry Potter", emptyList())
            sagaFlow.emit(saga)
            booksFlow.emit(emptyList())
            coEvery { sagasLocalDataSource.updateSagas(any()) } just Runs

            viewModel.fetchSaga()
            testScheduler.advanceUntilIdle()
            viewModel.enableEdition()
            viewModel.setSagaName("Harry Potter Updated")

            viewModel.state.test {
                assertEquals(
                    SagaDetailUiState(
                        saga = SagaUi(
                            id = testSagaId,
                            name = "Harry Potter Updated",
                            author = "",
                            books = BooksUi(),
                        ),
                        isEditing = true,
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.saveSaga()

                assertEquals(
                    SagaDetailUiState(
                        saga = SagaUi(
                            id = testSagaId,
                            name = "Harry Potter Updated",
                            author = "",
                            books = BooksUi(),
                        ),
                        isEditing = true,
                        isLoading = true,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    SagaDetailUiState(
                        saga = SagaUi(
                            id = testSagaId,
                            name = "Harry Potter Updated",
                            author = "",
                            books = BooksUi(),
                        ),
                        isEditing = false,
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
            verify { sagasLocalDataSource.getSaga(testSagaId) }
            verify { booksLocalDataSource.getBooksBySaga(testSagaId) }
            coVerify {
                sagasLocalDataSource.updateSagas(listOf(saga.copy(name = "Harry Potter Updated")))
            }
            confirmVerified(
                sagasLocalDataSource,
                booksLocalDataSource,
            )
        }

    @Test
    fun `GIVEN failure response WHEN saveSaga THEN error is shown`() = runTest {
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        sagaFlow.emit(saga)
        booksFlow.emit(emptyList())
        coEvery { sagasLocalDataSource.updateSagas(any()) } throws Exception("Database error")

        viewModel.fetchSaga()
        testScheduler.advanceUntilIdle()
        viewModel.enableEdition()
        viewModel.setSagaName("Harry Potter Updated")

        viewModel.state.test {
            val state = this
            assertEquals(
                SagaDetailUiState(
                    saga = SagaUi(
                        id = testSagaId,
                        name = "Harry Potter Updated",
                        author = "",
                        books = BooksUi(),
                    ),
                    isEditing = true,
                    isLoading = false,
                ),
                state.awaitItem(),
            )
            viewModel.sagaDetailError.test {
                assertEquals(null, awaitItem())

                viewModel.saveSaga()

                assertEquals(
                    SagaDetailUiState(
                        saga = SagaUi(
                            id = testSagaId,
                            name = "Harry Potter Updated",
                            author = "",
                            books = BooksUi(),
                        ),
                        isEditing = true,
                        isLoading = true,
                    ),
                    state.awaitItem(),
                )
                assertEquals(
                    ErrorModel("", Res.string.error_database),
                    awaitItem(),
                )
                assertEquals(
                    SagaDetailUiState(
                        saga = SagaUi(
                            id = testSagaId,
                            name = "Harry Potter Updated",
                            author = "",
                            books = BooksUi(),
                        ),
                        isEditing = true,
                        isLoading = false,
                    ),
                    state.awaitItem(),
                )
            }
        }
        verify { sagasLocalDataSource.getSaga(testSagaId) }
        verify { booksLocalDataSource.getBooksBySaga(testSagaId) }
        coVerify {
            sagasLocalDataSource.updateSagas(listOf(saga.copy(name = "Harry Potter Updated")))
        }
        confirmVerified(
            sagasLocalDataSource,
            booksLocalDataSource,
        )
    }

    @Test
    fun `GIVEN valid positions WHEN onSwapPositions THEN positions are swapped and books are updated`() =
        runTest {
            val saga = Saga(testSagaId, "Harry Potter", emptyList())
            val book1 = Book("1").copy(sagaId = testSagaId, sagaPosition = 1)
            val book2 = Book("2").copy(sagaId = testSagaId, sagaPosition = 2)
            sagaFlow.emit(saga)
            booksFlow.emit(listOf(book1, book2))

            viewModel.fetchSaga()
            testScheduler.advanceUntilIdle()

            viewModel.state.test {
                val initialState = awaitItem()
                assertEquals(
                    Position(1, Res.string.ordinal_first),
                    initialState.saga.books.books
                        .firstOrNull { it.id == "1" }
                        ?.sagaPosition,
                )
                assertEquals(
                    Position(2, Res.string.ordinal_second),
                    initialState.saga.books.books
                        .firstOrNull { it.id == "2" }
                        ?.sagaPosition,
                )

                viewModel.onSwapPositions(0, 1)

                val swappedState = awaitItem()
                assertEquals(
                    Position(1, Res.string.ordinal_first),
                    swappedState.saga.books.books
                        .firstOrNull { it.id == "2" }
                        ?.sagaPosition,
                )
                assertEquals(
                    Position(2, Res.string.ordinal_second),
                    swappedState.saga.books.books
                        .firstOrNull { it.id == "1" }
                        ?.sagaPosition,
                )
            }
        }

    @Test
    fun `GIVEN invalid positions WHEN onSwapPositions THEN state is not updated`() = runTest {
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        val book1 = Book("1").copy(title = "Book 1", sagaId = testSagaId, sagaPosition = 1)
        sagaFlow.emit(saga)
        booksFlow.emit(listOf(book1))

        viewModel.fetchSaga()
        testScheduler.advanceUntilIdle()

        viewModel.state.test {
            awaitItem()

            viewModel.onSwapPositions(0, 5)

            expectNoEvents()
        }
    }

    @Test
    fun `GIVEN same positions WHEN onSwapPositions THEN state is not updated`() = runTest {
        val saga = Saga(testSagaId, "Harry Potter", emptyList())
        val book1 = Book("1").copy(title = "Book 1", sagaId = testSagaId, sagaPosition = 1)
        sagaFlow.emit(saga)
        booksFlow.emit(listOf(book1))

        viewModel.fetchSaga()
        testScheduler.advanceUntilIdle()

        viewModel.state.test {
            awaitItem()

            viewModel.onSwapPositions(1, 1)

            expectNoEvents()
        }
    }

    @Test
    fun `GIVEN success response WHEN removeBookFromSaga THEN state is updated`() = runTest {
        val bookToRemove = Book("1").copy(sagaId = testSagaId, sagaPosition = 1)
        coEvery { booksLocalDataSource.getBook(any()) } returns bookToRemove
        coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

        viewModel.state.test {
            assertEquals(
                SagaDetailUiState(),
                awaitItem(),
            )

            viewModel.removeBookFromSaga(bookToRemove.id)

            assertEquals(
                SagaDetailUiState(isLoading = true),
                awaitItem(),
            )
            assertEquals(
                SagaDetailUiState(isLoading = false),
                awaitItem(),
            )
        }
        coVerify { booksLocalDataSource.getBook(bookToRemove.id) }
        coVerify {
            booksLocalDataSource.updateBooks(
                listOf(bookToRemove.copy(sagaId = null, sagaPosition = -1)),
            )
        }
        confirmVerified(
            sagasLocalDataSource,
            booksLocalDataSource,
        )
    }

    @Test
    fun `GIVEN failure response WHEN removeBookFromSaga THEN error is shown`() = runTest {
        val bookToRemove = Book("1").copy(sagaId = testSagaId, sagaPosition = 1)
        coEvery { booksLocalDataSource.getBook(any()) } returns bookToRemove
        coEvery { booksLocalDataSource.updateBooks(any()) } throws Exception("Database error")

        viewModel.state.test {
            val state = this
            assertEquals(
                SagaDetailUiState(),
                state.awaitItem(),
            )
            viewModel.sagaDetailError.test {
                assertEquals(null, awaitItem())

                viewModel.removeBookFromSaga(bookToRemove.id)

                assertEquals(
                    SagaDetailUiState(isLoading = true),
                    state.awaitItem(),
                )
                assertEquals(
                    ErrorModel("", Res.string.error_database),
                    awaitItem(),
                )
                assertEquals(
                    SagaDetailUiState(isLoading = false),
                    state.awaitItem(),
                )
            }
        }
        coVerify { booksLocalDataSource.getBook(bookToRemove.id) }
        coVerify {
            booksLocalDataSource.updateBooks(
                listOf(bookToRemove.copy(sagaId = null, sagaPosition = -1)),
            )
        }
        confirmVerified(
            sagasLocalDataSource,
            booksLocalDataSource,
        )
    }

    @Test
    fun `GIVEN existent saga with books and success response WHEN deleteSaga THEN saga is removed from books and isSagaDeleted is updated to true`() =
        runTest {
            val book1 = Book("1").copy(sagaId = testSagaId, sagaPosition = 1)
            val book2 = Book("2")
            val book3 = Book("3").copy(sagaId = testSagaId, sagaPosition = 2)
            val deletedSaga = Saga(testSagaId, "Harry Potter", emptyList())
            sagaFlow.emit(deletedSaga)
            coEvery {
                booksLocalDataSource.getAllBooks()
            } returns flowOf(listOf(book1, book2, book3))
            coEvery {
                booksLocalDataSource.updateBooks(any())
            } just Runs
            coEvery {
                sagasLocalDataSource.deleteSagas(any())
            } just Runs

            viewModel.isSagaDeleted.test {
                assertEquals(false, awaitItem())

                viewModel.deleteSaga()

                assertEquals(true, awaitItem())
            }
            coVerify { sagasLocalDataSource.getSaga(testSagaId) }
            coVerify { booksLocalDataSource.getAllBooks() }
            coVerify {
                booksLocalDataSource.updateBooks(
                    listOf(
                        book1.copy(sagaId = null, sagaPosition = -1),
                        book3.copy(sagaId = null, sagaPosition = -1),
                    ),
                )
            }
            coVerify { sagasLocalDataSource.deleteSagas(listOf(deletedSaga)) }
            confirmVerified(booksLocalDataSource, sagasLocalDataSource)
        }

    @Test
    fun `GIVEN existent saga without books and success response WHEN deleteSaga THEN isSagaDeleted is updated to true`() =
        runTest {
            val deletedSaga = Saga(testSagaId, "Harry Potter", emptyList())
            sagaFlow.emit(deletedSaga)
            coEvery {
                booksLocalDataSource.getAllBooks()
            } returns flowOf(emptyList())
            coEvery {
                sagasLocalDataSource.deleteSagas(any())
            } just Runs

            viewModel.isSagaDeleted.test {
                assertEquals(false, awaitItem())

                viewModel.deleteSaga()

                assertEquals(true, awaitItem())
            }
            coVerify { sagasLocalDataSource.getSaga(testSagaId) }
            coVerify { booksLocalDataSource.getAllBooks() }
            coVerify(exactly = 0) { booksLocalDataSource.updateBooks(any()) }
            coVerify { sagasLocalDataSource.deleteSagas(listOf(deletedSaga)) }
            confirmVerified(booksLocalDataSource, sagasLocalDataSource)
        }

    @Test
    fun `GIVEN non existent saga and success response WHEN deleteSaga THEN isSagaDeleted is updated to true`() =
        runTest {
            coEvery {
                sagasLocalDataSource.getSaga(any())
            } returns flowOf(null)

            viewModel.isSagaDeleted.test {
                assertEquals(false, awaitItem())

                viewModel.deleteSaga()

                assertEquals(true, awaitItem())
            }
            coVerify { sagasLocalDataSource.getSaga(testSagaId) }
            coVerify(exactly = 0) { booksLocalDataSource.getAllBooks() }
            coVerify(exactly = 0) { sagasLocalDataSource.deleteSagas(any()) }
            confirmVerified(booksLocalDataSource, sagasLocalDataSource)
        }

    @Test
    fun `GIVEN failure response WHEN deleteSaga THEN error is shown`() = runTest {
        coEvery {
            sagasLocalDataSource.getSaga(any())
        } throws RuntimeException("Database error")
        viewModel.sagaDetailError.test {
            assertEquals(null, awaitItem())

            viewModel.deleteSaga()

            assertEquals(
                ErrorModel(
                    Constants.EMPTY_VALUE,
                    Res.string.error_database,
                ),
                awaitItem(),
            )
        }
        coVerify { sagasLocalDataSource.getSaga(testSagaId) }
        coVerify(exactly = 0) { booksLocalDataSource.getAllBooks() }
        coVerify(exactly = 0) { sagasLocalDataSource.deleteSagas(any()) }
        confirmVerified(booksLocalDataSource, sagasLocalDataSource)
    }

    @Test
    fun `GIVEN no dialog shown WHEN showConfirmationDialog THEN dialog is shown`() = runTest {
        viewModel.confirmationDialogMessageId.test {
            assertEquals(null, awaitItem())

            viewModel.showConfirmationDialog(Res.string.book_remove_confirmation, "")

            assertEquals(Res.string.book_remove_confirmation to "", awaitItem())
        }
    }

    @Test
    fun `GIVEN same dialog message shown WHEN showConfirmationDialog THEN do nothing`() = runTest {
        viewModel.confirmationDialogMessageId.test {
            assertEquals(null, awaitItem())
            viewModel.showConfirmationDialog(Res.string.book_remove_confirmation, "")
            assertEquals(Res.string.book_remove_confirmation to "", awaitItem())

            viewModel.showConfirmationDialog(Res.string.book_remove_confirmation, "")

            expectNoEvents()
        }
    }

    @Test
    fun `GIVEN dialog shown WHEN closeDialogs THEN dialog is reset`() = runTest {
        viewModel.confirmationDialogMessageId.test {
            assertEquals(null, awaitItem())
            viewModel.showConfirmationDialog(Res.string.book_remove_confirmation, "")
            assertEquals(
                Res.string.book_remove_confirmation to "",
                awaitItem(),
            )

            viewModel.closeDialogs()

            assertEquals(null, awaitItem())
        }
    }

    @Test
    fun `GIVEN no dialog shown WHEN closeDialogs THEN do nothing`() = runTest {
        viewModel.confirmationDialogMessageId.test {
            assertEquals(null, awaitItem())

            viewModel.closeDialogs()

            expectNoEvents()
        }
    }
}
