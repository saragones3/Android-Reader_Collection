/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 5/11/2026
 */

package aragones.sergio.readercollection.presentation.sagadetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import aragones.sergio.readercollection.domain.SagasRepository
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.ErrorModel
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.presentation.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import reader_collection.app.generated.resources.Res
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

class SagaDetailViewModel(
    state: SavedStateHandle,
    private val sagasRepository: SagasRepository,
) : ViewModel() {

    //region Private properties
    private val params = state.toRoute<Route.SagaDetail>()
    private lateinit var originalSaga: Saga
    //endregion

    //region Public properties
    val state: StateFlow<SagaDetailUiState>
        field = MutableStateFlow(SagaDetailUiState())
    val sagaDetailError: StateFlow<ErrorModel?>
        field = MutableStateFlow<ErrorModel?>(null)
    val confirmationDialogMessageId: StateFlow<Pair<StringResource, String>?>
        field = MutableStateFlow<Pair<StringResource, String>?>(null)
    val isSagaDeleted: StateFlow<Boolean>
        field = MutableStateFlow(false)
    //endregion

    //region Lifecycle methods
    fun onCreate() {
        fetchSaga()
    }
    //endregion

    //region Public methods
    fun fetchSaga() = viewModelScope.launch {
        state.update { it.copy(isLoading = true) }
        sagasRepository
            .getSaga(params.sagaId)
            .filterNotNull()
            .onEach { saga ->
                state.update {
                    originalSaga = saga
                    it.copy(
                        saga = saga.toUi(),
                        isLoading = false,
                    )
                }
            }.launchIn(viewModelScope)
    }

    fun enableEdition() {
        state.update { it.copy(isEditing = true) }
    }

    fun cancelEdition() {
        state.update { currentState ->
            currentState.copy(
                saga = currentState.saga.copy(
                    name = originalSaga.name,
                    books = BooksUi(
                        originalSaga
                            .toUi()
                            .books.books
                            .sortedBy { it.sagaPosition.cardinal },
                    ),
                ),
                isEditing = false,
            )
        }
    }

    fun setSagaName(name: String) {
        state.update { it.copy(saga = it.saga.copy(name = name)) }
    }

    fun saveSaga() = viewModelScope.launch {
        state.update { it.copy(isLoading = true) }
        val updatedSaga = state.value.saga.toDomain(originalSaga)
        sagasRepository
            .updateSaga(updatedSaga)
            .onSuccess {
                state.update { currentState ->
                    originalSaga = updatedSaga
                    currentState.copy(
                        isLoading = false,
                        isEditing = false,
                    )
                }
            }.onFailure {
                sagaDetailError.value = ErrorModel("", Res.string.error_database)
                state.update { it.copy(isLoading = false) }
            }
    }

    fun onSwapPositions(from: Int, to: Int) {
        val currentBooks = state.value.saga.books.books
            .toMutableList()
        if (from == to || from !in currentBooks.indices || to !in currentBooks.indices) return

        val bookToMove = currentBooks[from]
        currentBooks[from] = currentBooks[to]
        currentBooks[to] = bookToMove
        val updatedBooks = currentBooks.mapIndexed { index, bookUi ->
            val newPosition = index + 1
            bookUi.copy(
                sagaPosition = BookUi.Position(
                    cardinal = newPosition,
                    ordinal = getOrdinalString(newPosition),
                ),
            )
        }
        state.update {
            it.copy(saga = it.saga.copy(books = BooksUi(updatedBooks)))
        }
    }

    fun removeBookFromSaga(bookId: String) = viewModelScope.launch {
        state.update { it.copy(isLoading = true) }
        sagasRepository
            .removeBookFromSaga(bookId)
            .onSuccess {
                state.update { currentState -> currentState.copy(isLoading = false) }
            }.onFailure {
                sagaDetailError.value = ErrorModel("", Res.string.error_database)
                state.update { currentState -> currentState.copy(isLoading = false) }
            }
    }

    fun deleteSaga() = viewModelScope.launch {
        state.update { it.copy(isLoading = true) }
        sagasRepository
            .deleteSaga(params.sagaId)
            .onSuccess {
                isSagaDeleted.value = true
            }.onFailure {
                sagaDetailError.value = ErrorModel("", Res.string.error_database)
                state.update { currentState -> currentState.copy(isLoading = false) }
            }
    }

    fun showConfirmationDialog(textId: StringResource, bookId: String) {
        confirmationDialogMessageId.value = textId to bookId
    }

    fun closeDialogs() {
        sagaDetailError.value = null
        confirmationDialogMessageId.value = null
    }
    //endregion

    //region Private methods
    private fun Saga.toUi(): SagaUi {
        val authors = books
            .mapNotNull { it.authors }
            .flatten()
            .distinct()
        val categories = books
            .mapNotNull { it.categories }
            .flatten()
            .groupingBy { it.name }
            .eachCount()
            .toList()
            .sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }.then(compareBy { it.first }),
            ).take(2)
            .map { it.first }
        return SagaUi(
            id = id,
            name = name,
            author = authors.joinToString(separator = ", "),
            category = categories.joinToString(separator = ", "),
            books = BooksUi(books.map { it.toUi() }.sortedBy { it.sagaPosition.cardinal }),
        )
    }

    private fun Book.toUi(): BookUi = BookUi(
        id = id,
        title = title,
        author = authorsToString(),
        pageCount = pageCount,
        thumbnail = thumbnail,
        state = state,
        sagaPosition = BookUi.Position(sagaPosition, getOrdinalString(sagaPosition)),
    )

    private fun SagaUi.toDomain(original: Saga): Saga = original.copy(
        name = this.name,
        books = this.books.books.map { bookUi ->
            bookUi.toDomain(original.books.first { it.id == bookUi.id })
        },
    )

    private fun BookUi.toDomain(original: Book): Book = original.copy(
        sagaPosition = this.sagaPosition.cardinal,
    )

    private fun getOrdinalString(position: Int): StringResource = when (position) {
        1 -> Res.string.ordinal_first
        2 -> Res.string.ordinal_second
        3 -> Res.string.ordinal_third
        4 -> Res.string.ordinal_fourth
        5 -> Res.string.ordinal_fifth
        6 -> Res.string.ordinal_sixth
        7 -> Res.string.ordinal_seventh
        8 -> Res.string.ordinal_eighth
        9 -> Res.string.ordinal_ninth
        10 -> Res.string.ordinal_tenth
        else -> Res.string.ordinal_else
    }
    //endregion
}
