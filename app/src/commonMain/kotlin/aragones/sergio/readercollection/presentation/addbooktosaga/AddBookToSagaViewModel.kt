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
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.presentation.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update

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
