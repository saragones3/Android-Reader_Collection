/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 5/11/2026
 */

package aragones.sergio.readercollection.presentation.sagadetail

import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.StringResource

@Immutable
data class SagaDetailUiState(
    val saga: SagaUi = SagaUi(),
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
)

@Immutable
data class SagaUi(
    val id: String = "",
    val name: String = "",
    val author: String = "",
    val category: String = "",
    val books: BooksUi = BooksUi(),
)

@Immutable
data class BookUi(
    val id: String,
    val title: String? = null,
    val author: String,
    val pageCount: Int,
    val thumbnail: String? = null,
    var state: String? = null,
    var sagaPosition: Position,
) {
    data class Position(
        val cardinal: Int,
        val ordinal: StringResource,
    )
}

@Immutable
data class BooksUi(val books: List<BookUi> = emptyList())