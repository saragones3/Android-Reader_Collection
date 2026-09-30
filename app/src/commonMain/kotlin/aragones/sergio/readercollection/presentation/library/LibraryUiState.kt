/*
 * Copyright (c) 2024 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 28/12/2024
 */

package aragones.sergio.readercollection.presentation.library

import aragones.sergio.readercollection.domain.model.Books

sealed class LibraryUiState {
    abstract val query: String
    abstract val isLoading: Boolean

    data class Empty(
        override val query: String,
        override val isLoading: Boolean,
    ) : LibraryUiState()

    data class Success(
        val books: Books,
        override val query: String,
        override val isLoading: Boolean,
    ) : LibraryUiState()
}
