/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 9/12/2026
 */

package aragones.sergio.readercollection.presentation.addbooktosaga

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import aragones.sergio.readercollection.domain.BooksRepository
import aragones.sergio.readercollection.domain.SagasRepository
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.ErrorModel
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.presentation.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.error_database

class AddBookToSagaViewModel(
    state: SavedStateHandle,
    private val booksRepository: BooksRepository,
    private val sagasRepository: SagasRepository,
) : ViewModel() {

    //region Private properties
    private val params = state.toRoute<Route.AddBookToSaga>()
    //endregion

    //region Public properties
    val state: StateFlow<AddBookToSagaUiState>
        field = MutableStateFlow<AddBookToSagaUiState>(
            AddBookToSagaUiState.Empty(
                query = "",
                isLoading = false,
                selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
            ),
        )
    val addBookError: StateFlow<ErrorModel?>
        field = MutableStateFlow<ErrorModel?>(null)
    val isBookAdded: StateFlow<Boolean>
        field = MutableStateFlow(false)
    //endregion

    //region Lifecycle methods
    fun onCreate() {
        fetchBooks()
    }
    //endregion

    //region Public methods
    fun fetchBooks() {
        state.update {
            when (it) {
                is AddBookToSagaUiState.Empty -> it.copy(isLoading = true)
                is AddBookToSagaUiState.Success -> it.copy(isLoading = true)
            }
        }
        combine(
            booksRepository.getBooks(),
            sagasRepository.getSagas(),
        ) { books, sagas ->
            val nextPosition = sagas
                .firstOrNull { it.id == params.sagaId }
                ?.books
                .orEmpty()
                .size + 1
            state.update { currentState ->
                if (books.isEmpty()) {
                    AddBookToSagaUiState.Empty(
                        query = currentState.query,
                        isLoading = false,
                        selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(
                            nextPosition,
                        ),
                    )
                } else {
                    AddBookToSagaUiState.Success(
                        query = currentState.query,
                        isLoading = false,
                        selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(
                            nextPosition,
                        ),
                        books = BooksUi(books.map { it.toUi(sagas) }),
                        selectedBookId = null,
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun searchBooks(query: String) {
        state.update {
            when (it) {
                is AddBookToSagaUiState.Empty -> it.copy(query = query)
                is AddBookToSagaUiState.Success -> it.copy(query = query)
            }
        }
    }

    fun selectBook(bookId: String) {
        state.update {
            when (it) {
                is AddBookToSagaUiState.Empty -> it
                is AddBookToSagaUiState.Success -> it.copy(selectedBookId = bookId)
            }
        }
    }

    fun setPosition(position: Int) {
        if (position < 1) return
        val newPosition = AddBookToSagaUiState.Position.getFromCardinal(position)
        state.update {
            when (it) {
                is AddBookToSagaUiState.Empty -> it.copy(selectedPosition = newPosition)
                is AddBookToSagaUiState.Success -> it.copy(selectedPosition = newPosition)
            }
        }
    }

    fun addBookToSaga() = viewModelScope.launch {
        val bookId = when (val currentState = state.value) {
            is AddBookToSagaUiState.Empty -> null
            is AddBookToSagaUiState.Success -> currentState.selectedBookId
        } ?: return@launch
        val position = (state.value.selectedPosition.cardinal).coerceAtLeast(1)

        state.update {
            when (it) {
                is AddBookToSagaUiState.Empty -> it.copy(isLoading = true)
                is AddBookToSagaUiState.Success -> it.copy(isLoading = true)
            }
        }
        sagasRepository
            .addBookToSaga(params.sagaId, bookId, position)
            .onSuccess {
                isBookAdded.value = true
            }.onFailure {
                addBookError.value = ErrorModel("", Res.string.error_database)
                state.update {
                    when (it) {
                        is AddBookToSagaUiState.Empty -> it.copy(isLoading = false)
                        is AddBookToSagaUiState.Success -> it.copy(isLoading = false)
                    }
                }
            }
    }

    fun closeDialogs() {
        addBookError.value = null
    }
    //endregion

    //region Private methods
    private fun Book.toUi(sagas: List<Saga>) = BookUi(
        id = id,
        title = title,
        author = authorsToString(),
        thumbnail = thumbnail,
        saga = sagas.firstOrNull { it.id == sagaId }?.name,
    )
    //endregion
}
