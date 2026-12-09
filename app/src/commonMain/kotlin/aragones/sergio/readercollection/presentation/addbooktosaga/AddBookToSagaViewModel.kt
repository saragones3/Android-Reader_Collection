/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 9/12/2026
 */

package aragones.sergio.readercollection.presentation.addbooktosaga

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import aragones.sergio.readercollection.presentation.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AddBookToSagaViewModel(
    state: SavedStateHandle,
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
    }
    //endregion
}
