/*
 * Copyright (c) 2025 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 9/10/2025
 */

@file:OptIn(ExperimentalCoroutinesApi::class)
@file:Suppress("ktlint:standard:max-line-length")

package aragones.sergio.readercollection.presentation

import app.cash.turbine.test
import aragones.sergio.readercollection.data.BooksRepositoryImpl
import aragones.sergio.readercollection.data.SagasRepositoryImpl
import aragones.sergio.readercollection.data.UserRepositoryImpl
import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.local.UserLocalDataSource
import aragones.sergio.readercollection.data.remote.BooksRemoteDataSource
import aragones.sergio.readercollection.data.remote.ImageSearchRemoteDataSource
import aragones.sergio.readercollection.data.remote.SagasRemoteDataSource
import aragones.sergio.readercollection.data.remote.UserRemoteDataSource
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.Books
import aragones.sergio.readercollection.domain.model.ErrorModel
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.presentation.components.UiSortingPickerState
import aragones.sergio.readercollection.presentation.library.LibraryUiState
import aragones.sergio.readercollection.presentation.library.LibraryViewModel
import aragones.sergio.readercollection.presentation.library.SagaUi
import aragones.sergio.readercollection.presentation.library.SagasUi
import aragones.sergio.readercollection.presentation.utils.MainDispatcherRule
import com.aragones.sergio.util.BookState
import com.aragones.sergio.util.Constants
import com.aragones.sergio.util.extensions.currentLocalDate
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.error_database
import reader_collection.app.generated.resources.new_saga

class LibraryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val booksFlow = MutableSharedFlow<List<Book>>(replay = Int.MAX_VALUE)
    private val sagasFlow = MutableSharedFlow<List<Saga>>(replay = Int.MAX_VALUE)
    private val testSortParam = null
    private val testIsSortDescending = false
    private val booksLocalDataSource: BooksLocalDataSource = mockk {
        every { retrieveRemoteConfigValues() } just Runs
        every { getAllBooks() } returns booksFlow
    }
    private val booksRemoteDataSource: BooksRemoteDataSource = mockk()
    private val imageSearchRemoteDataSource: ImageSearchRemoteDataSource = mockk()
    private val sagasLocalDataSource: SagasLocalDataSource = mockk {
        every { getAllSagas() } returns sagasFlow
    }
    private val sagasRemoteDataSource: SagasRemoteDataSource = mockk()
    private val userLocalDataSource: UserLocalDataSource = mockk {
        every { sortParam } returns testSortParam
        every { isSortDescending } returns testIsSortDescending
    }
    private val userRemoteDataSource: UserRemoteDataSource = mockk()
    private val viewModel = LibraryViewModel(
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
        UserRepositoryImpl(
            userLocalDataSource,
            userRemoteDataSource,
            mainDispatcherRule.testDispatcher,
        ),
    )

    @Test
    fun `GIVEN books WHEN fetchBooks THEN return Success state with books sorted`() = runTest {
        val book1 = Book("1")
        val book2 = Book("2")
        val book3 = Book("3")
        booksFlow.emit(listOf(book2, book3, book1))
        sagasFlow.emit(emptyList())

        viewModel.state.test {
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.fetchBooks()

            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = true),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Success(
                    books = Books(listOf(book1, book2, book3)),
                    sagas = SagasUi(),
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )
        }
        verify(exactly = 2) { booksLocalDataSource.getAllBooks() }
        verify { sagasLocalDataSource.getAllSagas() }
    }

    @Test
    fun `GIVEN no books WHEN fetchBooks THEN return Empty state`() = runTest {
        booksFlow.emit(emptyList())
        sagasFlow.emit(emptyList())

        viewModel.state.test {
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.fetchBooks()

            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = true),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Empty(
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )
        }
        verify(exactly = 2) { booksLocalDataSource.getAllBooks() }
        verify { sagasLocalDataSource.getAllSagas() }
    }

    @Test
    fun `GIVEN book addition WHEN fetchBooks THEN return Success state with book added`() =
        runTest {
            booksFlow.emit(emptyList())
            sagasFlow.emit(emptyList())

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()

                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Empty(
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                booksFlow.emit(listOf(Book("")))

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(Book(""))),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
            verify(exactly = 2) { booksLocalDataSource.getAllBooks() }
            verify { sagasLocalDataSource.getAllSagas() }
        }

    @Test
    fun `GIVEN books and new sort param emission WHEN fetchBooks THEN return Success state with books sorted by new param`() =
        runTest {
            val book1 = Book(id = "1").copy(rating = 7.0)
            val book2 = Book(id = "2").copy(rating = 5.0)
            val book3 = Book(id = "3").copy(rating = 9.0)
            booksFlow.emit(listOf(book2, book3, book1))
            sagasFlow.emit(emptyList())

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()

                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.updatePickerState("rating", testIsSortDescending)

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book2, book1, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
            verify(exactly = 2) { booksLocalDataSource.getAllBooks() }
            verify { sagasLocalDataSource.getAllSagas() }
        }

    @Test
    fun `GIVEN no dialog shown WHEN showSagaNameDialog THEN dialog is shown`() = runTest {
        viewModel.sagaNameDialogMessageId.test {
            assertEquals(null, awaitItem())

            viewModel.showSagaNameDialog(Res.string.new_saga)

            assertEquals(Res.string.new_saga, awaitItem())
        }
    }

    @Test
    fun `GIVEN same dialog message shown WHEN showSagaNameDialog THEN do nothing`() = runTest {
        viewModel.sagaNameDialogMessageId.test {
            assertEquals(null, awaitItem())
            viewModel.showSagaNameDialog(Res.string.new_saga)
            assertEquals(Res.string.new_saga, awaitItem())

            viewModel.showSagaNameDialog(Res.string.new_saga)

            expectNoEvents()
        }
    }

    @Test
    fun `GIVEN dialog shown WHEN closeDialogs THEN dialog message is reset`() = runTest {
        viewModel.libraryError.test {
            val libraryError = this
            assertEquals(null, awaitItem())
            coEvery {
                booksLocalDataSource.updateBooks(any())
            } throws Exception()
            viewModel.setBook(Book(""))
            assertEquals(
                ErrorModel(
                    Constants.EMPTY_VALUE,
                    Res.string.error_database,
                ),
                awaitItem(),
            )
            viewModel.sagaNameDialogMessageId.test {
                val sagaNameDialogMessageId = this
                assertEquals(null, awaitItem())
                viewModel.showSagaNameDialog(Res.string.new_saga)
                assertEquals(Res.string.new_saga, awaitItem())

                viewModel.closeDialogs()

                assertEquals(null, libraryError.awaitItem())
                assertEquals(null, sagaNameDialogMessageId.awaitItem())
            }
        }
    }

    @Test
    fun `GIVEN no dialog shown WHEN closeDialogs THEN do nothing`() = runTest {
        viewModel.libraryError.test {
            assertEquals(null, awaitItem())
            viewModel.sagaNameDialogMessageId.test {
                assertEquals(null, awaitItem())

                viewModel.closeDialogs()

                expectNoEvents()
            }
        }
    }

    @Test
    fun `WHEN showSortingPickerState THEN update state with show true`() {
        assertEquals(
            UiSortingPickerState(
                show = false,
                sortParam = testSortParam,
                isSortDescending = testIsSortDescending,
            ),
            viewModel.sortingPickerState.value,
        )

        viewModel.showSortingPickerState()

        assertEquals(
            UiSortingPickerState(
                show = true,
                sortParam = testSortParam,
                isSortDescending = testIsSortDescending,
            ),
            viewModel.sortingPickerState.value,
        )
    }

    @Test
    fun `GIVEN new values WHEN updatePickerState THEN update state with new values and show false`() {
        assertEquals(
            UiSortingPickerState(
                show = false,
                sortParam = testSortParam,
                isSortDescending = testIsSortDescending,
            ),
            viewModel.sortingPickerState.value,
        )
        viewModel.showSortingPickerState()
        assertEquals(
            UiSortingPickerState(
                show = true,
                sortParam = testSortParam,
                isSortDescending = testIsSortDescending,
            ),
            viewModel.sortingPickerState.value,
        )
        val newSortParam = "newSortParam"
        val newIsSortDescending = true

        viewModel.updatePickerState(newSortParam, newIsSortDescending)

        assertEquals(
            UiSortingPickerState(
                show = false,
                sortParam = newSortParam,
                isSortDescending = newIsSortDescending,
            ),
            viewModel.sortingPickerState.value,
        )
    }

    @Test
    fun `GIVEN no query WHEN searchBooks THEN return Success state with all books`() = runTest {
        val book1 = Book("1")
        val book2 = Book("2")
        val book3 = Book("3")
        booksFlow.emit(listOf(book2, book3, book1))
        sagasFlow.emit(emptyList())

        viewModel.state.test {
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.fetchBooks()
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = true),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Success(
                    books = Books(listOf(book1, book2, book3)),
                    sagas = SagasUi(),
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )

            viewModel.searchBooks("")

            // As new state is the same, no event is emitted
            expectNoEvents()
        }
        verify { booksLocalDataSource.getAllBooks() }
    }

    @Test
    fun `GIVEN query by title or author WHEN searchBooks THEN return Success state with filtered books`() =
        runTest {
            val query = "Text to search"
            val book1 = Book("1").copy(title = "$query and more text")
            val book2 = Book("2").copy(authors = listOf(query, "author"))
            val book3 = Book("3").copy(title = "Different title")
            booksFlow.emit(listOf(book2, book3, book1))
            sagasFlow.emit(emptyList())

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.searchBooks(query)

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = query,
                        isLoading = false,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2)),
                        sagas = SagasUi(),
                        query = query,
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
        }

    @Test
    fun `GIVEN query for no books WHEN searchBooks THEN return Success state with no books`() =
        runTest {
            val query = "Text to search"
            val book1 = Book("1").copy(title = "Text")
            val book2 = Book("2").copy(authors = listOf("author"))
            val book3 = Book("3").copy(title = "Different title")
            booksFlow.emit(listOf(book2, book3, book1))
            sagasFlow.emit(emptyList())

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.searchBooks(query)

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = query,
                        isLoading = false,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Empty(
                        query = query,
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
        }

    @Test
    fun `GIVEN query and no books WHEN searchBooks THEN return Empty state`() = runTest {
        val query = "Text to search"
        booksFlow.emit(emptyList())
        sagasFlow.emit(emptyList())

        viewModel.state.test {
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.fetchBooks()
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = true),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Empty(
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )

            viewModel.searchBooks(query)

            assertEquals(
                LibraryUiState.Empty(
                    query = query,
                    isLoading = false,
                ),
                awaitItem(),
            )
        }
        verify { booksLocalDataSource.getAllBooks() }
    }

    @Test
    fun `GIVEN 2 pending book indexes WHEN switchBooksPriority THEN update books with new index`() =
        runTest {
            val book1 = Book("1").copy(state = BookState.PENDING, priority = 0)
            val book2 = Book("2").copy(state = BookState.PENDING, priority = 1)
            val book3 = Book("3").copy(state = BookState.PENDING, priority = 2)
            booksFlow.emit(listOf(book2, book3, book1))
            sagasFlow.emit(emptyList())
            coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.switchBooksPriority(fromIndex = 0, toIndex = 1)
                booksFlow.emit(
                    listOf(
                        book1.copy(priority = 1),
                        book2.copy(priority = 0),
                        book3,
                    ),
                )

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = true,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(
                            listOf(book1.copy(priority = 1), book2.copy(priority = 0), book3),
                        ),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
            coVerify {
                booksLocalDataSource.updateBooks(
                    listOf(
                        book1.copy(priority = 1),
                        book2.copy(priority = 0),
                        book3,
                    ),
                )
            }
        }

    @Test
    fun `GIVEN 2 pending book indexes out of list WHEN switchBooksPriority THEN do nothing`() =
        runTest {
            val book1 = Book("1").copy(state = BookState.PENDING, priority = 0)
            val book2 = Book("2").copy(state = BookState.PENDING, priority = 1)
            booksFlow.emit(listOf(book2, book1))
            sagasFlow.emit(emptyList())
            coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.switchBooksPriority(fromIndex = 2, toIndex = 3)

                expectNoEvents()
            }
            verify { booksLocalDataSource.getAllBooks() }
            coVerify(exactly = 0) {
                booksLocalDataSource.updateBooks(listOf(book1, book2))
            }
        }

    @Test
    fun `GIVEN no pending book indexes WHEN switchBooksPriority THEN do nothing`() = runTest {
        val book1 = Book("1").copy(state = BookState.READING, priority = 0)
        val book2 = Book("2").copy(state = BookState.READ, priority = 1)
        booksFlow.emit(listOf(book2, book1))
        sagasFlow.emit(emptyList())
        coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

        viewModel.state.test {
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.fetchBooks()
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = true),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Success(
                    books = Books(listOf(book1, book2)),
                    sagas = SagasUi(),
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )

            viewModel.switchBooksPriority(fromIndex = 2, toIndex = 3)

            expectNoEvents()
        }
        verify { booksLocalDataSource.getAllBooks() }
        coVerify(exactly = 0) {
            booksLocalDataSource.updateBooks(listOf(book1, book2))
        }
    }

    @Test
    fun `GIVEN failure response WHEN switchBooksPriority THEN show error`() = runTest {
        val book1 = Book("1").copy(state = BookState.PENDING, priority = 0)
        val book2 = Book("2").copy(state = BookState.PENDING, priority = 1)
        val book3 = Book("3").copy(state = BookState.PENDING, priority = 2)
        booksFlow.emit(listOf(book2, book3, book1))
        sagasFlow.emit(emptyList())
        coEvery { booksLocalDataSource.updateBooks(any()) } throws RuntimeException()

        viewModel.state.test {
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.fetchBooks()
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = true),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Success(
                    books = Books(listOf(book1, book2, book3)),
                    sagas = SagasUi(),
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )

            val state = this
            viewModel.libraryError.test {
                assertEquals(null, awaitItem())

                viewModel.switchBooksPriority(fromIndex = 0, toIndex = 1)

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = true,
                    ),
                    state.awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    state.awaitItem(),
                )
                assertEquals(
                    ErrorModel(
                        Constants.EMPTY_VALUE,
                        Res.string.error_database,
                    ),
                    awaitItem(),
                )
            }
        }
        verify { booksLocalDataSource.getAllBooks() }
        coVerify {
            booksLocalDataSource.updateBooks(
                listOf(
                    book1.copy(priority = 1),
                    book2.copy(priority = 0),
                    book3,
                ),
            )
        }
    }

    @Test
    fun `GIVEN book with all data WHEN setBook THEN update successfully`() = runTest {
        val book1 = Book("1").copy(state = BookState.READ)
        val book2 = Book("2").copy(state = BookState.READ)
        val book3 = Book("3").copy(state = BookState.PENDING, priority = 0)
        val modifiedBook = book3.copy(state = BookState.READING)
        booksFlow.emit(listOf(book2, book3, book1))
        sagasFlow.emit(emptyList())
        coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

        viewModel.state.test {
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.fetchBooks()
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = true),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Success(
                    books = Books(listOf(book1, book2, book3)),
                    sagas = SagasUi(),
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )

            viewModel.setBook(modifiedBook)
            booksFlow.emit(listOf(book1, book2, modifiedBook))

            assertEquals(
                LibraryUiState.Success(
                    books = Books(listOf(book1, book2, book3)),
                    sagas = SagasUi(),
                    query = "",
                    isLoading = true,
                ),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Success(
                    books = Books(listOf(book1, book2, modifiedBook)),
                    sagas = SagasUi(),
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )
        }
        verify { booksLocalDataSource.getAllBooks() }
        coVerify { booksLocalDataSource.updateBooks(listOf(modifiedBook)) }
    }

    @Test
    fun `GIVEN read book without reading date WHEN setBook THEN update successfully with current date as reading date`() =
        runTest {
            val book1 = Book("1").copy(state = BookState.READ)
            val book2 = Book("2").copy(state = BookState.READ)
            val book3 = Book("3").copy(state = BookState.READING)
            val modifiedBook = book3.copy(state = BookState.READ)
            val modifiedReadBook = modifiedBook.copy(
                readingDate = currentLocalDate(),
            )
            booksFlow.emit(listOf(book2, book3, book1))
            sagasFlow.emit(emptyList())
            coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.setBook(modifiedBook)
                booksFlow.emit(
                    listOf(book1, book2, modifiedReadBook),
                )

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = true,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, modifiedReadBook)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
            coVerify { booksLocalDataSource.updateBooks(listOf(modifiedReadBook)) }
        }

    @Test
    fun `GIVEN pending book and no pending books WHEN setBook THEN update successfully with new priority as 0`() =
        runTest {
            val book1 = Book("1").copy(state = BookState.READ, priority = 0)
            val book2 = Book("2").copy(state = BookState.READ, priority = 1)
            val book3 = Book("3").copy(state = BookState.READING)
            val modifiedBook = book3.copy(state = BookState.PENDING)
            val modifiedPendingBook = modifiedBook.copy(priority = 0)
            booksFlow.emit(listOf(book2, book3, book1))
            sagasFlow.emit(emptyList())
            coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.setBook(modifiedBook)
                booksFlow.emit(
                    listOf(book1, book2, modifiedPendingBook),
                )

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = true,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, modifiedPendingBook)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
            coVerify { booksLocalDataSource.updateBooks(listOf(modifiedPendingBook)) }
        }

    @Test
    fun `GIVEN pending book and pending books WHEN setBook THEN update successfully with new priority as max priority + 1`() =
        runTest {
            val book1 = Book("1").copy(state = BookState.PENDING, priority = 0)
            val book2 = Book("2").copy(state = BookState.READ, priority = 1)
            val book3 = Book("3").copy(state = BookState.READING)
            val modifiedBook = book3.copy(state = BookState.PENDING)
            val modifiedPendingBook = modifiedBook.copy(priority = 1)
            booksFlow.emit(listOf(book2, book3, book1))
            sagasFlow.emit(emptyList())
            coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.setBook(modifiedBook)
                booksFlow.emit(
                    listOf(book1, book2, modifiedPendingBook),
                )

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = true,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, modifiedPendingBook)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
            coVerify { booksLocalDataSource.updateBooks(listOf(modifiedPendingBook)) }
        }

    @Test
    fun `GIVEN failure response WHEN setBook THEN show error`() = runTest {
        val book1 = Book("1").copy(state = BookState.READ)
        val book2 = Book("2").copy(state = BookState.READ)
        val book3 = Book("3").copy(state = BookState.PENDING, priority = 0)
        val modifiedBook = book3.copy(state = BookState.READING)
        booksFlow.emit(listOf(book2, book3, book1))
        sagasFlow.emit(emptyList())
        coEvery { booksLocalDataSource.updateBooks(any()) } throws RuntimeException()

        viewModel.state.test {
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.fetchBooks()
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = true),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Success(
                    books = Books(listOf(book1, book2, book3)),
                    sagas = SagasUi(),
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )

            val state = this
            viewModel.libraryError.test {
                assertEquals(null, awaitItem())

                viewModel.setBook(modifiedBook)

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = true,
                    ),
                    state.awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(listOf(book1, book2, book3)),
                        sagas = SagasUi(),
                        query = "",
                        isLoading = false,
                    ),
                    state.awaitItem(),
                )
                assertEquals(
                    ErrorModel(
                        Constants.EMPTY_VALUE,
                        Res.string.error_database,
                    ),
                    awaitItem(),
                )
            }
        }
        verify { booksLocalDataSource.getAllBooks() }
        coVerify { booksLocalDataSource.updateBooks(listOf(modifiedBook)) }
    }

    @Test
    fun `GIVEN sagas WHEN fetchBooks THEN return Success state with mapped sagas`() = runTest {
        val saga1 = Saga("1", "Harry Potter", emptyList())
        val saga2 = Saga("2", "Lord of the Rings", emptyList())
        val sagasFlow = MutableSharedFlow<List<Saga>>(replay = Int.MAX_VALUE)
        sagasFlow.emit(listOf(saga1, saga2))
        every { sagasLocalDataSource.getAllSagas() } returns sagasFlow
        booksFlow.emit(emptyList())

        viewModel.state.test {
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.fetchBooks()

            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = true),
                awaitItem(),
            )
            assertEquals(
                LibraryUiState.Success(
                    books = Books(emptyList()),
                    sagas = SagasUi(
                        listOf(
                            SagaUi("1", "Harry Potter", "", Books(emptyList())),
                            SagaUi("2", "Lord of the Rings", "", Books(emptyList())),
                        ),
                    ),
                    query = "",
                    isLoading = false,
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `GIVEN sagas and query WHEN searchBooks THEN return Success state with filtered sagas`() =
        runTest {
            val saga1 = Saga("1", "Harry Potter", emptyList())
            val saga2 = Saga("2", "Lord of the Rings", emptyList())
            val sagasFlow = MutableSharedFlow<List<Saga>>(replay = Int.MAX_VALUE)
            sagasFlow.emit(listOf(saga1, saga2))
            every { sagasLocalDataSource.getAllSagas() } returns sagasFlow
            booksFlow.emit(emptyList())

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.fetchBooks()

                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(emptyList()),
                        sagas = SagasUi(
                            listOf(
                                SagaUi("1", "Harry Potter", "", Books(emptyList())),
                                SagaUi("2", "Lord of the Rings", "", Books(emptyList())),
                            ),
                        ),
                        query = "",
                        isLoading = false,
                    ),
                    awaitItem(),
                )

                viewModel.searchBooks("Harry")

                assertEquals(
                    LibraryUiState.Success(
                        books = Books(emptyList()),
                        sagas = SagasUi(
                            listOf(
                                SagaUi("1", "Harry Potter", "", Books(emptyList())),
                                SagaUi("2", "Lord of the Rings", "", Books(emptyList())),
                            ),
                        ),
                        query = "Harry",
                        isLoading = false,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Success(
                        books = Books(emptyList()),
                        sagas = SagasUi(
                            listOf(
                                SagaUi("1", "Harry Potter", "", Books(emptyList())),
                            ),
                        ),
                        query = "Harry",
                        isLoading = false,
                    ),
                    awaitItem(),
                )
            }
        }

    @Test
    fun `GIVEN valid name WHEN createSaga THEN saga is created and synced successfully`() =
        runTest {
            val sagaName = "Harry Potter"
            coEvery { sagasLocalDataSource.insertSagas(any()) } just Runs

            viewModel.state.test {
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )

                viewModel.createSaga(sagaName)

                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    awaitItem(),
                )
            }
            coVerify { sagasLocalDataSource.insertSagas(match { it.first().name == sagaName }) }
        }

    @Test
    fun `GIVEN failure response WHEN createSaga THEN show error`() = runTest {
        val sagaName = "Harry Potter"
        coEvery { sagasLocalDataSource.insertSagas(any()) } throws RuntimeException()

        viewModel.state.test {
            val state = this
            assertEquals(
                LibraryUiState.Empty(query = "", isLoading = false),
                awaitItem(),
            )

            viewModel.libraryError.test {
                assertEquals(null, awaitItem())

                viewModel.createSaga(sagaName)

                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = true),
                    state.awaitItem(),
                )
                assertEquals(
                    LibraryUiState.Empty(query = "", isLoading = false),
                    state.awaitItem(),
                )
                assertEquals(
                    ErrorModel(
                        Constants.EMPTY_VALUE,
                        Res.string.error_database,
                    ),
                    awaitItem(),
                )
            }
        }
        coVerify { sagasLocalDataSource.insertSagas(any()) }
    }
}