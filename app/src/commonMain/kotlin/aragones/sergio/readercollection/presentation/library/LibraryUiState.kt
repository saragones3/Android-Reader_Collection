/*
 * Copyright (c) 2024 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 28/12/2024
 */

package aragones.sergio.readercollection.presentation.library

import androidx.compose.runtime.Immutable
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
        val sagas: SagasUi,
        override val query: String,
        override val isLoading: Boolean,
    ) : LibraryUiState()
}

@Immutable
data class SagaUi(
    val id: String,
    val name: String,
    val author: String,
    val books: Books,
)

@Immutable
data class SagasUi(val sagas: List<SagaUi> = emptyList())
