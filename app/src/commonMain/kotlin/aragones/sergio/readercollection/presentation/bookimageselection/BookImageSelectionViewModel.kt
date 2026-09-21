/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 17/9/2026
 */

package aragones.sergio.readercollection.presentation.bookimageselection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import aragones.sergio.readercollection.domain.BooksRepository
import aragones.sergio.readercollection.presentation.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookImageSelectionViewModel(
    state: SavedStateHandle,
    private val booksRepository: BooksRepository,
) : ViewModel() {

    //region Private properties
    private val params = state.toRoute<Route.BookImageSelection>()
    //endregion

    //region Public properties
    val state: StateFlow<BookImageSelectionUiState>
        field = MutableStateFlow(BookImageSelectionUiState())
    //endregion

    //region Lifecycle methods
    fun onCreate() {
        val initialTitle = params.bookTitle
        state.update { it.copy(searchQuery = initialTitle) }
        searchImages(initialTitle)
    }
    //endregion

    //region Public methods
    fun setManualUrlInput(url: String) {
        state.update {
            it.copy(
                manualUrlInput = url.takeIf { value -> value.isNotBlank() },
                selectedImageUrl = url.takeIf { value -> value.isNotBlank() },
            )
        }
    }

    fun searchImages(query: String) = viewModelScope.launch {
        if (query.isBlank()) return@launch
        state.update { it.copy(searchQuery = query, isSearching = true, visibleResultsCount = 4) }
        booksRepository.searchImagesFor(query).fold(
            onSuccess = { results ->
                state.update {
                    it.copy(
                        isSearching = false,
                        searchResults = results.mapNotNull { doc -> doc.imageUrl },
                    )
                }
            },
            onFailure = {
                state.update {
                    it.copy(
                        isSearching = false,
                        searchResults = emptyList(),
                    )
                }
            },
        )
    }

    fun showMoreResults() {
        state.update { it.copy(visibleResultsCount = it.visibleResultsCount + 4) }
    }

    fun selectImageUrl(url: String?) {
        state.update { it.copy(selectedImageUrl = url ?: it.manualUrlInput) }
    }
    //endregion
}
