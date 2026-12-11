/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 17/9/2026
 */

@file:OptIn(ExperimentalCoroutinesApi::class)
@file:Suppress("ktlint:standard:max-line-length")

package aragones.sergio.readercollection.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import aragones.sergio.readercollection.data.BooksRepositoryImpl
import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.remote.BooksRemoteDataSource
import aragones.sergio.readercollection.data.remote.ImageSearchRemoteDataSource
import aragones.sergio.readercollection.data.remote.model.OpenLibraryDoc
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.presentation.bookimageselection.BookImageSelectionUiState
import aragones.sergio.readercollection.presentation.bookimageselection.BookImageSelectionViewModel
import aragones.sergio.readercollection.presentation.utils.MainDispatcherRule
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BookImageSelectionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val title = "Test Title"
    private val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
        this["bookTitle"] = title
    }
    private val booksFlow = MutableSharedFlow<List<Book>>(replay = Int.MAX_VALUE)
    private val booksLocalDataSource: BooksLocalDataSource = mockk {
        every { retrieveRemoteConfigValues() } just Runs
        every { getAllBooks() } returns booksFlow
    }
    private val booksRemoteDataSource: BooksRemoteDataSource = mockk()
    private val imageSearchRemoteDataSource: ImageSearchRemoteDataSource = mockk()
    private val sagasLocalDataSource: SagasLocalDataSource = mockk()
    private val viewModel = BookImageSelectionViewModel(
        savedStateHandle,
        BooksRepositoryImpl(
            booksLocalDataSource,
            booksRemoteDataSource,
            imageSearchRemoteDataSource,
            sagasLocalDataSource,
            mainDispatcherRule.testDispatcher,
        ),
    )

    @Test
    fun `GIVEN title WHEN onCreate THEN update state and search images`() = runTest {
        coEvery {
            imageSearchRemoteDataSource.searchImages(any())
        } returns Result.success(emptyList())

        viewModel.state.test {
            assertEquals(BookImageSelectionUiState(), awaitItem())

            viewModel.onCreate()

            assertEquals(
                BookImageSelectionUiState(searchQuery = title),
                awaitItem(),
            )
            assertEquals(
                BookImageSelectionUiState(
                    searchQuery = title,
                    isSearching = true,
                    visibleResultsCount = 4,
                ),
                awaitItem(),
            )
            assertEquals(
                BookImageSelectionUiState(
                    searchQuery = title,
                    isSearching = false,
                    visibleResultsCount = 4,
                ),
                awaitItem(),
            )
        }
        coVerify { imageSearchRemoteDataSource.searchImages(title) }
        confirmVerified(imageSearchRemoteDataSource)
    }

    @Test
    fun `GIVEN no title WHEN onCreate THEN update state and do not search images`() = runTest {
        coEvery {
            imageSearchRemoteDataSource.searchImages(any())
        } returns Result.success(emptyList())
        val viewModel = BookImageSelectionViewModel(
            SavedStateHandle().apply { this["bookTitle"] = "" },
            BooksRepositoryImpl(
                booksLocalDataSource,
                booksRemoteDataSource,
                imageSearchRemoteDataSource,
                sagasLocalDataSource,
                mainDispatcherRule.testDispatcher,
            ),
        )

        viewModel.state.test {
            assertEquals(BookImageSelectionUiState(), awaitItem())

            viewModel.onCreate()

            expectNoEvents()
        }
        coVerify(exactly = 0) { imageSearchRemoteDataSource.searchImages(title) }
        confirmVerified(imageSearchRemoteDataSource)
    }

    @Test
    fun `GIVEN value WHEN setManualUrlInput THEN update state`() = runTest {
        viewModel.state.test {
            assertEquals(BookImageSelectionUiState(), awaitItem())

            viewModel.setManualUrlInput("https://example.com/image.webp")

            assertEquals(
                BookImageSelectionUiState(
                    manualUrlInput = "https://example.com/image.webp",
                    selectedImageUrl = "https://example.com/image.webp",
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `GIVEN blank value WHEN setManualUrlInput THEN do not update state`() = runTest {
        viewModel.state.test {
            assertEquals(BookImageSelectionUiState(), awaitItem())

            viewModel.setManualUrlInput("  ")

            expectNoEvents()
        }
    }

    @Test
    fun `GIVEN book title and success response WHEN searchImages THEN return images`() = runTest {
        coEvery {
            imageSearchRemoteDataSource.searchImages(any())
        } returns Result.success(
            listOf(
                OpenLibraryDoc(cover = 1L),
                OpenLibraryDoc(cover = 2L),
            ),
        )
        val viewModel = BookImageSelectionViewModel(
            SavedStateHandle().apply { this["bookTitle"] = "" },
            BooksRepositoryImpl(
                booksLocalDataSource,
                booksRemoteDataSource,
                imageSearchRemoteDataSource,
                sagasLocalDataSource,
                mainDispatcherRule.testDispatcher,
            ),
        )

        viewModel.state.test {
            assertEquals(BookImageSelectionUiState(), awaitItem())

            viewModel.searchImages("Title")

            assertEquals(
                BookImageSelectionUiState(
                    searchQuery = "Title",
                    isSearching = true,
                    visibleResultsCount = 4,
                ),
                awaitItem(),
            )
            assertEquals(
                BookImageSelectionUiState(
                    searchQuery = "Title",
                    isSearching = false,
                    searchResults = listOf(
                        "https://covers.openlibrary.org/b/id/1-L.jpg",
                        "https://covers.openlibrary.org/b/id/2-L.jpg",
                    ),
                    visibleResultsCount = 4,
                ),
                awaitItem(),
            )
        }
        coVerify { imageSearchRemoteDataSource.searchImages("Title") }
        confirmVerified(imageSearchRemoteDataSource)
    }

    @Test
    fun `GIVEN book title and failure response WHEN searchImages THEN return empty list`() =
        runTest {
            coEvery {
                imageSearchRemoteDataSource.searchImages(any())
            } returns Result.failure(RuntimeException("Server error"))
            val viewModel = BookImageSelectionViewModel(
                SavedStateHandle().apply { this["bookTitle"] = "" },
                BooksRepositoryImpl(
                    booksLocalDataSource,
                    booksRemoteDataSource,
                    imageSearchRemoteDataSource,
                    sagasLocalDataSource,
                    mainDispatcherRule.testDispatcher,
                ),
            )

            viewModel.state.test {
                assertEquals(BookImageSelectionUiState(), awaitItem())

                viewModel.searchImages("Title")

                assertEquals(
                    BookImageSelectionUiState(
                        searchQuery = "Title",
                        isSearching = true,
                        visibleResultsCount = 4,
                    ),
                    awaitItem(),
                )
                assertEquals(
                    BookImageSelectionUiState(
                        searchQuery = "Title",
                        isSearching = false,
                        visibleResultsCount = 4,
                    ),
                    awaitItem(),
                )
            }
            coVerify { imageSearchRemoteDataSource.searchImages("Title") }
            confirmVerified(imageSearchRemoteDataSource)
        }

    @Test
    fun `WHEN showMoreResults THEN update state with more result count`() = runTest {
        viewModel.state.test {
            assertEquals(BookImageSelectionUiState(), awaitItem())

            viewModel.showMoreResults()

            assertEquals(
                BookImageSelectionUiState(
                    visibleResultsCount = 8,
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `GIVEN not null url WHEN selectImageUrl THEN update state with url`() = runTest {
        viewModel.state.test {
            assertEquals(BookImageSelectionUiState(), awaitItem())

            viewModel.selectImageUrl("https://example.com/image.jpg")

            assertEquals(
                BookImageSelectionUiState(
                    selectedImageUrl = "https://example.com/image.jpg",
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `GIVEN null url without manual url WHEN selectImageUrl THEN update state with null`() =
        runTest {
            viewModel.state.test {
                assertEquals(BookImageSelectionUiState(), awaitItem())
                viewModel.selectImageUrl("https://example.com/image.jpg")
                assertEquals(
                    BookImageSelectionUiState(
                        selectedImageUrl = "https://example.com/image.jpg",
                    ),
                    awaitItem(),
                )

                viewModel.selectImageUrl(null)

                assertEquals(
                    BookImageSelectionUiState(),
                    awaitItem(),
                )
            }
        }

    @Test
    fun `GIVEN not null url with manual url WHEN selectImageUrl THEN update state with manual url`() =
        runTest {
            viewModel.state.test {
                assertEquals(BookImageSelectionUiState(), awaitItem())
                viewModel.setManualUrlInput("https://example.com/image-manual.jpg")
                assertEquals(
                    BookImageSelectionUiState(
                        manualUrlInput = "https://example.com/image-manual.jpg",
                        selectedImageUrl = "https://example.com/image-manual.jpg",
                    ),
                    awaitItem(),
                )
                viewModel.selectImageUrl("https://example.com/image.jpg")
                assertEquals(
                    BookImageSelectionUiState(
                        manualUrlInput = "https://example.com/image-manual.jpg",
                        selectedImageUrl = "https://example.com/image.jpg",
                    ),
                    awaitItem(),
                )

                viewModel.selectImageUrl(null)

                assertEquals(
                    BookImageSelectionUiState(
                        manualUrlInput = "https://example.com/image-manual.jpg",
                        selectedImageUrl = "https://example.com/image-manual.jpg",
                    ),
                    awaitItem(),
                )
            }
        }
}
