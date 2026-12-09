/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 9/12/2026
 */

package aragones.sergio.readercollection.presentation.addbooktosaga

import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.StringResource
import reader_collection.app.generated.resources.Res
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

sealed class AddBookToSagaUiState {
    abstract val query: String
    abstract val isLoading: Boolean
    abstract val selectedPosition: Position

    data class Empty(
        override val query: String,
        override val isLoading: Boolean,
        override val selectedPosition: Position,
    ) : AddBookToSagaUiState()

    data class Success(
        override val query: String,
        override val isLoading: Boolean,
        override val selectedPosition: Position,
        val books: BooksUi,
        val selectedBookId: String? = null,
    ) : AddBookToSagaUiState() {
        val filteredBooks: BooksUi
            get() = if (query.isBlank()) {
                books
            } else {
                BooksUi(
                    books.books.filter { book ->
                        book.title.orEmpty().contains(query, ignoreCase = true) ||
                            book.author.contains(query, ignoreCase = true)
                    },
                )
            }
    }

    data class Position(
        val cardinal: Int,
        val ordinal: StringResource,
    ) {
        companion object {
            fun getFromCardinal(cardinal: Int): Position = when (cardinal) {
                1 -> Position(1, Res.string.ordinal_first)
                2 -> Position(2, Res.string.ordinal_second)
                3 -> Position(3, Res.string.ordinal_third)
                4 -> Position(4, Res.string.ordinal_fourth)
                5 -> Position(5, Res.string.ordinal_fifth)
                6 -> Position(6, Res.string.ordinal_sixth)
                7 -> Position(7, Res.string.ordinal_seventh)
                8 -> Position(8, Res.string.ordinal_eighth)
                9 -> Position(9, Res.string.ordinal_ninth)
                10 -> Position(10, Res.string.ordinal_tenth)
                else -> Position(11, Res.string.ordinal_else)
            }
        }
    }
}

@Immutable
data class BookUi(
    val id: String,
    val title: String? = null,
    val author: String,
    val thumbnail: String? = null,
    val saga: String? = null,
)

@Immutable
data class BooksUi(val books: List<BookUi> = emptyList())