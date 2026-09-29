/*
 * Copyright (c) 2025 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 11/11/2025
 */

@file:OptIn(ExperimentalCoroutinesApi::class)
@file:Suppress("ktlint:standard:max-line-length")

package aragones.sergio.readercollection.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import aragones.sergio.readercollection.data.BooksRepositoryImpl
import aragones.sergio.readercollection.data.UserRepositoryImpl
import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.local.UserLocalDataSource
import aragones.sergio.readercollection.data.remote.BooksRemoteDataSource
import aragones.sergio.readercollection.data.remote.ImageSearchRemoteDataSource
import aragones.sergio.readercollection.data.remote.UserRemoteDataSource
import aragones.sergio.readercollection.data.remote.model.FORMATS
import aragones.sergio.readercollection.data.remote.model.FormatResponse
import aragones.sergio.readercollection.data.remote.model.GENRES
import aragones.sergio.readercollection.data.remote.model.GenreResponse
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.Books
import aragones.sergio.readercollection.domain.model.ErrorModel
import aragones.sergio.readercollection.domain.toRemoteData
import aragones.sergio.readercollection.presentation.booklist.BookListUiState
import aragones.sergio.readercollection.presentation.booklist.BookListViewModel
import aragones.sergio.readercollection.presentation.components.UiSortingPickerState
import aragones.sergio.readercollection.presentation.utils.MainDispatcherRule
import com.aragones.sergio.util.BookState
import com.aragones.sergio.util.Constants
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
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.error_database

@RunWith(RobolectricTestRunner::class)
class BookListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testUserId = "userId"
    private val testState = ""
    private val booksFlow = MutableSharedFlow<List<Book>>(replay = Int.MAX_VALUE)
    private val testSortParam = null
    private val testIsSortDescending = false
    private val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
        this["state"] = testState
        this["sortParam"] = testSortParam
        this["isSortDescending"] = testIsSortDescending
        this["query"] = ""
    }
    private val booksLocalDataSource: BooksLocalDataSource = mockk {
        every { retrieveRemoteConfigValues() } just Runs
        every { getAllBooks() } returns booksFlow
    }
    private val booksRemoteDataSource: BooksRemoteDataSource = mockk()
    private val imageSearchRemoteDataSource: ImageSearchRemoteDataSource = mockk()
    private val sagasLocalDataSource: SagasLocalDataSource = mockk()
    private val userLocalDataSource: UserLocalDataSource = mockk {
        every { userId } returns testUserId
        every { language } returns "en"
    }
    private val userRemoteDataSource: UserRemoteDataSource = mockk()
    private val viewModel = BookListViewModel(
        savedStateHandle,
        BooksRepositoryImpl(
            booksLocalDataSource,
            booksRemoteDataSource,
            imageSearchRemoteDataSource,
            sagasLocalDataSource,
            mainDispatcherRule.testDispatcher,
        ),
        UserRepositoryImpl(
            userLocalDataSource,
            userRemoteDataSource,
            mainDispatcherRule.testDispatcher,
        ),
    )

    @Test
    fun `GIVEN friendId param WHEN friendId property accessed THEN return friendId`() {
        val testFriendId = "friendId"
        val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
            this["state"] = ""
            this["sortParam"] = null
            this["isSortDescending"] = false
            this["query"] = ""
            this["friendId"] = testFriendId
        }
        val viewModel = BookListViewModel(
            savedStateHandle,
            mockk(),
            mockk(),
        )
        assertEquals(testFriendId, viewModel.friendId)
    }

    @Test
    fun `GIVEN books WHEN fetchBooks THEN return Success state`() = runTest {
        val book1 = Book("1")
        val book2 = Book("2")
        val book3 = Book("3")
        booksFlow.emit(listOf(book2, book3, book1))

        viewModel.state.test {
            assertEquals(
                BookListUiState.initial(),
                awaitItem(),
            )

            viewModel.fetchBooks()

            assertEquals(
                BookListUiState(
                    isLoading = false,
                    books = Books(listOf(book1, book2, book3)),
                    subtitle = "",
                    canDrag = false,
                    isDraggingEnabled = false,
                ),
                awaitItem(),
            )
        }
        verify { booksLocalDataSource.getAllBooks() }
    }

    @Test
    fun `GIVEN no books WHEN fetchBooks THEN show error`() = runTest {
        booksFlow.emit(emptyList())

        viewModel.state.test {
            val state = this
            assertEquals(
                BookListUiState.initial(),
                awaitItem(),
            )
            viewModel.booksError.test {
                assertEquals(null, awaitItem())

                viewModel.fetchBooks()

                assertEquals(
                    BookListUiState(
                        isLoading = false,
                        books = Books(),
                        subtitle = "",
                        canDrag = false,
                        isDraggingEnabled = false,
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
    }

    @Test
    fun `GIVEN books update WHEN fetchBooks THEN return Success state with books updated`() =
        runTest {
            val book1 = Book("1")
            val book2 = Book("2")
            val book3 = Book("3")
            booksFlow.emit(listOf(book2, book3, book1))

            viewModel.state.test {
                assertEquals(
                    BookListUiState.initial(),
                    awaitItem(),
                )

                viewModel.fetchBooks()

                assertEquals(
                    BookListUiState(
                        isLoading = false,
                        books = Books(listOf(book1, book2, book3)),
                        subtitle = "",
                        canDrag = false,
                        isDraggingEnabled = false,
                    ),
                    awaitItem(),
                )

                val book1Updated = book1.copy(title = "1")
                val book2Updated = book2.copy(title = "2")
                val book3Updated = book3.copy(title = "3")
                booksFlow.emit(listOf(book1Updated, book2Updated, book3Updated))

                assertEquals(
                    BookListUiState(
                        isLoading = false,
                        books = Books(listOf(book1Updated, book2Updated, book3Updated)),
                        subtitle = "",
                        canDrag = false,
                        isDraggingEnabled = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
        }

    @Test
    fun `GIVEN friendId WHEN fetchBooks THEN return Success state with friend books`() = runTest {
        val testFriendId = "friendId"
        val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
            this["state"] = ""
            this["sortParam"] = null
            this["isSortDescending"] = false
            this["query"] = ""
            this["friendId"] = testFriendId
        }
        val viewModel = BookListViewModel(
            savedStateHandle,
            BooksRepositoryImpl(
                booksLocalDataSource,
                booksRemoteDataSource,
                imageSearchRemoteDataSource,
                sagasLocalDataSource,
                mainDispatcherRule.testDispatcher,
            ),
            UserRepositoryImpl(
                userLocalDataSource,
                userRemoteDataSource,
                mainDispatcherRule.testDispatcher,
            ),
        )

        val book1 = Book("1")
        val book2 = Book("2")
        coEvery { booksRemoteDataSource.getBooks(testFriendId) } returns Result.success(
            listOf(
                book2.toRemoteData(),
                book1.toRemoteData(),
            ),
        )

        viewModel.state.test {
            assertEquals(BookListUiState.initial(), awaitItem())

            viewModel.fetchBooks()

            assertEquals(
                BookListUiState(
                    isLoading = false,
                    books = Books(listOf(book1, book2)),
                    subtitle = "",
                    isDraggingEnabled = false,
                    canDrag = false,
                ),
                awaitItem(),
            )
        }
        coVerify { booksRemoteDataSource.getBooks(testFriendId) }
    }

    @Test
    fun `GIVEN friendId and failure WHEN fetchBooks THEN show server error`() = runTest {
        val testFriendId = "friendId"
        val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
            this["state"] = ""
            this["sortParam"] = null
            this["isSortDescending"] = false
            this["query"] = ""
            this["friendId"] = testFriendId
        }
        val viewModel = BookListViewModel(
            savedStateHandle,
            BooksRepositoryImpl(
                booksLocalDataSource,
                booksRemoteDataSource,
                imageSearchRemoteDataSource,
                sagasLocalDataSource,
                mainDispatcherRule.testDispatcher,
            ),
            UserRepositoryImpl(
                userLocalDataSource,
                userRemoteDataSource,
                mainDispatcherRule.testDispatcher,
            ),
        )

        coEvery {
            booksRemoteDataSource.getBooks(
                testFriendId,
            )
        } returns Result.failure(RuntimeException())

        viewModel.state.test {
            val state = this
            assertEquals(BookListUiState.initial(), awaitItem())

            viewModel.booksError.test {
                assertEquals(null, awaitItem())

                viewModel.fetchBooks()

                assertEquals(
                    BookListUiState(
                        isLoading = false,
                        books = Books(),
                        subtitle = "",
                        isDraggingEnabled = false,
                        canDrag = false,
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
        coVerify { booksRemoteDataSource.getBooks(testFriendId) }
    }

    @Test
    fun `GIVEN books and new sort param emission WHEN fetchBooks THEN return Success state with books sorted by new param`() =
        runTest {
            val book1 = Book(id = "1").copy(rating = 7.0)
            val book2 = Book(id = "2").copy(rating = 5.0)
            val book3 = Book(id = "3").copy(rating = 9.0)
            booksFlow.emit(listOf(book2, book3, book1))

            viewModel.state.test {
                assertEquals(
                    BookListUiState.initial(),
                    awaitItem(),
                )

                viewModel.fetchBooks()

                assertEquals(
                    BookListUiState(
                        isLoading = false,
                        books = Books(listOf(book1, book2, book3)),
                        subtitle = "",
                        canDrag = false,
                        isDraggingEnabled = false,
                    ),
                    awaitItem(),
                )

                viewModel.updatePickerState("rating", testIsSortDescending)

                assertEquals(
                    BookListUiState(
                        isLoading = false,
                        books = Books(listOf(book2, book1, book3)),
                        subtitle = "",
                        canDrag = false,
                        isDraggingEnabled = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
        }

    @Test
    fun `GIVEN params pass to view model WHEN fetchBooks THEN return Success state with books filtered and subtitle formed`() =
        runTest {
            FORMATS = listOf(FormatResponse("PHYSICAL", "Physical"))
            GENRES = listOf(GenreResponse("FICTION", "Fiction"))
            val testState = BookState.READ
            val testSortParam = "rating"
            val testIsSortDescending = true
            val testQuery = "test"
            val testYear = 2025
            val testAuthor = "writer"
            val testFormat = "PHYSICAL"
            val testGenre = "FICTION"
            val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
                this["state"] = testState
                this["sortParam"] = testSortParam
                this["isSortDescending"] = testIsSortDescending
                this["query"] = testQuery
                this["year"] = testYear
                this["author"] = testAuthor
                this["format"] = testFormat
                this["genre"] = testGenre
            }
            val viewModel = BookListViewModel(
                savedStateHandle,
                BooksRepositoryImpl(
                    booksLocalDataSource,
                    booksRemoteDataSource,
                    imageSearchRemoteDataSource,
                    sagasLocalDataSource,
                    mainDispatcherRule.testDispatcher,
                ),
                UserRepositoryImpl(
                    userLocalDataSource,
                    userRemoteDataSource,
                    mainDispatcherRule.testDispatcher,
                ),
            )
            val book1 = Book("1").copy(
                title = testQuery,
                authors = listOf(testAuthor, "another author"),
                readingDate = LocalDate(2025, 11, 22),
                categories = listOf(GenreResponse(testGenre, "Fiction")),
                rating = 0.0,
                format = testFormat,
                state = testState,
            )
            val book2 = book1.copy(id = "2", rating = 10.0)
            val book3 = book1.copy(id = "3", rating = 5.0)
            booksFlow.emit(
                listOf(
                    book1,
                    book2,
                    book3,
                    book1.copy(id = "4", title = "title"),
                    book1.copy(id = "5", authors = listOf("another author")),
                    book1.copy(id = "6", readingDate = LocalDate(2024, 11, 22)),
                    book1.copy(id = "7", format = "DIGITAL"),
                    book1.copy(id = "8", state = BookState.PENDING),
                ),
            )

            viewModel.state.test {
                assertEquals(
                    BookListUiState.initial(),
                    awaitItem(),
                )

                viewModel.fetchBooks()

                assertEquals(
                    BookListUiState(
                        isLoading = true,
                        books = Books(),
                        subtitle = "2025,writer,Physical,Fiction",
                        canDrag = false,
                        isDraggingEnabled = false,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    BookListUiState(
                        isLoading = false,
                        books = Books(listOf(book2, book3, book1)),
                        subtitle = "2025,writer,Physical,Fiction",
                        canDrag = false,
                        isDraggingEnabled = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
        }

    @Test
    fun `GIVEN pending state and no friendId WHEN fetchBooks THEN canDrag is true`() = runTest {
        val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
            this["state"] = BookState.PENDING
            this["sortParam"] = null
            this["isSortDescending"] = false
            this["query"] = ""
        }
        val viewModel = BookListViewModel(
            savedStateHandle,
            BooksRepositoryImpl(
                booksLocalDataSource,
                booksRemoteDataSource,
                imageSearchRemoteDataSource,
                sagasLocalDataSource,
                mainDispatcherRule.testDispatcher,
            ),
            UserRepositoryImpl(
                userLocalDataSource,
                userRemoteDataSource,
                mainDispatcherRule.testDispatcher,
            ),
        )
        val book1 = Book("1").copy(state = BookState.PENDING)
        booksFlow.emit(listOf(book1))

        viewModel.state.test {
            assertEquals(BookListUiState.initial(), awaitItem())

            viewModel.fetchBooks()

            assertEquals(
                BookListUiState(
                    isLoading = true,
                    books = Books(),
                    subtitle = "",
                    isDraggingEnabled = false,
                    canDrag = true,
                ),
                awaitItem(),
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN pending state and friendId WHEN fetchBooks THEN canDrag is false`() = runTest {
        val testFriendId = "friendId"
        val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
            this["state"] = BookState.PENDING
            this["sortParam"] = null
            this["isSortDescending"] = false
            this["query"] = ""
            this["friendId"] = testFriendId
        }
        val viewModel = BookListViewModel(
            savedStateHandle,
            BooksRepositoryImpl(
                booksLocalDataSource,
                booksRemoteDataSource,
                imageSearchRemoteDataSource,
                sagasLocalDataSource,
                mainDispatcherRule.testDispatcher,
            ),
            UserRepositoryImpl(
                userLocalDataSource,
                userRemoteDataSource,
                mainDispatcherRule.testDispatcher,
            ),
        )
        coEvery { booksRemoteDataSource.getBooks(testFriendId) } returns Result.success(emptyList())

        viewModel.state.test {
            assertEquals(BookListUiState.initial(), awaitItem())

            viewModel.fetchBooks()

            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GIVEN Success state with isDraggingEnabled false WHEN switchDraggingState THEN update state with isDraggingEnabled true`() =
        runTest {
            viewModel.state.test {
                assertEquals(
                    BookListUiState.initial(),
                    awaitItem(),
                )

                viewModel.switchDraggingState()

                assertEquals(
                    BookListUiState(
                        isLoading = true,
                        books = Books(),
                        subtitle = "",
                        canDrag = false,
                        isDraggingEnabled = true,
                    ),
                    awaitItem(),
                )
            }
        }

    @Test
    fun `GIVEN books WHEN updateBookOrdering THEN update state with books`() = runTest {
        val book1 = Book("1").copy(priority = 0)
        val book2 = Book("2").copy(priority = 1)
        val book3 = Book("3").copy(priority = 2)
        viewModel.state.test {
            assertEquals(
                BookListUiState.initial(),
                awaitItem(),
            )

            viewModel.updateBookOrdering(listOf(book2, book3, book1))

            assertEquals(
                BookListUiState(
                    isLoading = true,
                    books = Books(
                        listOf(
                            book1.copy(priority = 2),
                            book2.copy(priority = 0),
                            book3.copy(priority = 1),
                        ),
                    ),
                    subtitle = "",
                    canDrag = false,
                    isDraggingEnabled = false,
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `GIVEN success response WHEN setPriorityFor THEN update books with new priority`() =
        runTest {
            val book1 = Book("1").copy(priority = 0)
            val book2 = Book("2").copy(priority = 1)
            val book3 = Book("3").copy(priority = 2)
            val updatedBook1 = book1.copy(priority = 1)
            val updatedBook2 = book2.copy(priority = 0)
            booksFlow.emit(listOf(book2, book3, book1))
            coEvery { booksLocalDataSource.updateBooks(any()) } just Runs

            viewModel.state.test {
                assertEquals(
                    BookListUiState.initial(),
                    awaitItem(),
                )
                viewModel.fetchBooks()
                assertEquals(
                    BookListUiState(
                        isLoading = false,
                        books = Books(listOf(book1, book2, book3)),
                        subtitle = "",
                        canDrag = false,
                        isDraggingEnabled = false,
                    ),
                    awaitItem(),
                )

                viewModel.setPriorityFor(listOf(updatedBook1, updatedBook2, book3))
                booksFlow.emit(listOf(updatedBook1, updatedBook2, book3))

                assertEquals(
                    BookListUiState(
                        isLoading = false,
                        books = Books(listOf(updatedBook1, updatedBook2, book3)),
                        subtitle = "",
                        canDrag = false,
                        isDraggingEnabled = false,
                    ),
                    awaitItem(),
                )
            }
            verify { booksLocalDataSource.getAllBooks() }
            coVerify {
                booksLocalDataSource.updateBooks(
                    listOf(
                        updatedBook1,
                        updatedBook2,
                        book3,
                    ),
                )
            }
        }

    @Test
    fun `GIVEN failure response WHEN setPriorityFor THEN show error`() = runTest {
        val book1 = Book("1").copy(priority = 0)
        val book2 = Book("2").copy(priority = 1)
        val book3 = Book("3").copy(priority = 2)
        booksFlow.emit(listOf(book2, book3, book1))
        coEvery { booksLocalDataSource.updateBooks(any()) } throws RuntimeException()

        viewModel.state.test {
            val state = this
            assertEquals(
                BookListUiState.initial(),
                awaitItem(),
            )
            viewModel.fetchBooks()
            assertEquals(
                BookListUiState(
                    isLoading = false,
                    books = Books(listOf(book1, book2, book3)),
                    subtitle = "",
                    canDrag = false,
                    isDraggingEnabled = false,
                ),
                awaitItem(),
            )

            viewModel.booksError.test {
                assertEquals(null, awaitItem())

                viewModel.setPriorityFor(listOf(book1, book2, book3))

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
        coVerify { booksLocalDataSource.updateBooks(listOf(book1, book2, book3)) }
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
}