/*
 * Copyright (c) 2024 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 18/10/2020
 */

package aragones.sergio.readercollection.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import aragones.sergio.readercollection.domain.BooksRepository
import aragones.sergio.readercollection.domain.SagasRepository
import aragones.sergio.readercollection.domain.UserRepository
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.Books
import aragones.sergio.readercollection.domain.model.ErrorModel
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.presentation.components.UiSortingPickerState
import com.aragones.sergio.util.BookState
import com.aragones.sergio.util.Constants
import com.aragones.sergio.util.extensions.currentLocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.error_database

class LibraryViewModel(
    private val booksRepository: BooksRepository,
    private val sagasRepository: SagasRepository,
    userRepository: UserRepository,
) : ViewModel() {

    //region Private properties
    private var originalBooks = emptyList<Book>()
    private var originalSagas = emptyList<Saga>()
    val state: StateFlow<LibraryUiState>
        field = MutableStateFlow<LibraryUiState>(
            LibraryUiState.Empty(query = "", isLoading = false),
        )
    val sortingPickerState: StateFlow<UiSortingPickerState>
        field = MutableStateFlow<UiSortingPickerState>(
            UiSortingPickerState(
                show = false,
                sortParam = userRepository.sortParam,
                isSortDescending = userRepository.isSortDescending,
            ),
        )
    val libraryError: StateFlow<ErrorModel?>
        field = MutableStateFlow<ErrorModel?>(null)
    val sagaNameDialogMessageId: StateFlow<StringResource?>
        field = MutableStateFlow<StringResource?>(null)
    //endregion

    //region Public methods
    fun fetchBooks() {
        state.update {
            when (it) {
                is LibraryUiState.Empty -> it.copy(isLoading = true)
                is LibraryUiState.Success -> it.copy(isLoading = true)
            }
        }

        combine(
            booksRepository.getBooks(),
            sagasRepository.getSagas(),
            sortingPickerState,
        ) { books, sagas, _ ->
            originalBooks = books
            originalSagas = sagas
            sortBooks()
        }.launchIn(viewModelScope)
    }

    fun showSagaNameDialog(textId: StringResource) {
        sagaNameDialogMessageId.value = textId
    }

    fun closeDialogs() {
        libraryError.value = null
        sagaNameDialogMessageId.value = null
    }

    fun showSortingPickerState() {
        sortingPickerState.update { it.copy(show = true) }
    }

    fun updatePickerState(newSortParam: String?, newIsSortDescending: Boolean) {
        sortingPickerState.value = UiSortingPickerState(
            show = false,
            sortParam = newSortParam,
            isSortDescending = newIsSortDescending,
        )
    }

    fun searchBooks(query: String) {
        state.value = when (val currentState = state.value) {
            is LibraryUiState.Empty -> currentState.copy(query = query)
            is LibraryUiState.Success -> currentState.copy(query = query)
        }
        sortBooks()
    }

    fun switchBooksPriority(fromIndex: Int, toIndex: Int) {
        val books = when (val currentState = state.value) {
            is LibraryUiState.Empty -> emptyList()
            is LibraryUiState.Success -> currentState.books.books
        }.filter { it.isPending() }
            .sortedBy { it.priority }
            .map { it.copy() }
        if (fromIndex >= books.size || toIndex >= books.size) return
        for ((index, book) in books.withIndex()) {
            book.priority = when (index) {
                fromIndex -> toIndex
                toIndex -> fromIndex
                else -> index
            }
        }
        setPriorityFor(books)
    }

    fun setBook(book: Book) = viewModelScope.launch {
        state.value = when (val currentState = state.value) {
            is LibraryUiState.Empty -> currentState.copy(isLoading = true)
            is LibraryUiState.Success -> currentState.copy(isLoading = true)
        }
        var selectedBook = book
        if (book.readingDate == null && book.state == BookState.READ) {
            selectedBook = selectedBook.copy(
                readingDate = currentLocalDate(),
            )
        }
        if (book.priority == -1 && book.state == BookState.PENDING) {
            val maxPriority = when (val currentState = state.value) {
                is LibraryUiState.Empty -> emptyList()
                is LibraryUiState.Success -> currentState.books.books
            }.filter { it.isPending() }.maxByOrNull { it.priority }?.priority ?: -1
            selectedBook = selectedBook.copy(priority = maxPriority + 1)
        }
        booksRepository.setBook(selectedBook).fold(
            onSuccess = {
                /* no-op due to database is being observed */
            },
            onFailure = {
                state.value = when (val currentState = state.value) {
                    is LibraryUiState.Empty -> currentState.copy(isLoading = false)
                    is LibraryUiState.Success -> currentState.copy(isLoading = false)
                }
                libraryError.value = ErrorModel(Constants.EMPTY_VALUE, Res.string.error_database)
            },
        )
    }

    fun createSaga(name: String) = viewModelScope.launch {
        state.value = when (val currentState = state.value) {
            is LibraryUiState.Empty -> currentState.copy(isLoading = true)
            is LibraryUiState.Success -> currentState.copy(isLoading = true)
        }
        sagasRepository.createSaga(name).fold(
            onSuccess = {
                state.value = when (val currentState = state.value) {
                    is LibraryUiState.Empty -> currentState.copy(isLoading = false)
                    is LibraryUiState.Success -> currentState.copy(isLoading = false)
                }
            },
            onFailure = {
                state.value = when (val currentState = state.value) {
                    is LibraryUiState.Empty -> currentState.copy(isLoading = false)
                    is LibraryUiState.Success -> currentState.copy(isLoading = false)
                }
                libraryError.value = ErrorModel(Constants.EMPTY_VALUE, Res.string.error_database)
            },
        )
    }
    //endregion

    //region Private methods
    private fun sortBooks() {
        val sortedBooks = getSortedBooks()
        val filteredSagas = getFilteredSagas()
        state.value = when {
            sortedBooks.isEmpty() && filteredSagas.isEmpty() -> LibraryUiState.Empty(
                query = state.value.query,
                isLoading = false,
            )
            else -> LibraryUiState.Success(
                books = Books(sortedBooks),
                sagas = SagasUi(filteredSagas.map { it.toUi() }.sortedBy { it.name }),
                query = state.value.query,
                isLoading = false,
            )
        }
    }

    private fun getFilteredSagas(): List<Saga> {
        val query = state.value.query
        if (query.isBlank()) return originalSagas
        return originalSagas.filter { saga ->
            saga.name.contains(query, ignoreCase = true) ||
                saga.books.any { book ->
                    (book.title?.contains(query, ignoreCase = true) ?: false) ||
                        book.authorsToString().contains(query, ignoreCase = true)
                }
        }
    }

    private fun getSortedBooks(): List<Book> {
        val filteredBooks = originalBooks.filter { book ->
            (book.title?.contains(state.value.query, true) ?: false) ||
                book.authorsToString().contains(state.value.query, true)
        }
        val sortedBooks = when (sortingPickerState.value.sortParam) {
            "title" -> filteredBooks.sortedBy { it.title }
            "publishedDate" -> filteredBooks.sortedBy { it.publishedDate }
            "readingDate" -> filteredBooks.sortedBy { it.readingDate }
            "pageCount" -> filteredBooks.sortedBy { it.pageCount }
            "rating" -> filteredBooks.sortedBy { it.rating }
            "authors" -> filteredBooks.sortedBy { it.authorsToString() }
            else -> filteredBooks.sortedBy { it.id }
        }
        return if (sortingPickerState.value.isSortDescending) {
            sortedBooks.reversed()
        } else {
            sortedBooks
        }
    }

    private fun setPriorityFor(books: List<Book>) = viewModelScope.launch {
        state.value = when (val currentState = state.value) {
            is LibraryUiState.Empty -> currentState.copy(isLoading = true)
            is LibraryUiState.Success -> currentState.copy(isLoading = true)
        }
        booksRepository.setBooks(books).fold(
            onSuccess = {
                /* no-op due to database is being observed */
            },
            onFailure = {
                state.value = when (val currentState = state.value) {
                    is LibraryUiState.Empty -> currentState.copy(isLoading = false)
                    is LibraryUiState.Success -> currentState.copy(isLoading = false)
                }
                libraryError.value = ErrorModel(
                    Constants.EMPTY_VALUE,
                    Res.string.error_database,
                )
            },
        )
    }

    private fun Saga.toUi(): SagaUi {
        val authors = books
            .mapNotNull { it.authors }
            .flatten()
            .distinct()
        return SagaUi(
            id = id,
            name = name,
            author = authors.joinToString(separator = ", "),
            books = Books(books),
        )
    }
    //endregion
}