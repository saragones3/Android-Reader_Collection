/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 9/12/2026
 */

package aragones.sergio.readercollection.presentation.addbooktosaga

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import aragones.sergio.readercollection.presentation.components.CustomCard
import aragones.sergio.readercollection.presentation.components.CustomChip
import aragones.sergio.readercollection.presentation.components.CustomCircularProgressIndicator
import aragones.sergio.readercollection.presentation.components.CustomPreviewLightDarkLong
import aragones.sergio.readercollection.presentation.components.CustomToolbar
import aragones.sergio.readercollection.presentation.components.EmptyStateCard
import aragones.sergio.readercollection.presentation.components.ImageWithLoading
import aragones.sergio.readercollection.presentation.components.MainActionButton
import aragones.sergio.readercollection.presentation.components.NoResultsStateCard
import aragones.sergio.readercollection.presentation.components.SearchBar
import aragones.sergio.readercollection.presentation.components.SecondaryCustomCard
import aragones.sergio.readercollection.presentation.theme.EbonyClay
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionTheme
import aragones.sergio.readercollection.presentation.theme.RoseBud
import aragones.sergio.readercollection.presentation.theme.titleLargeEmphasized
import aragones.sergio.readercollection.presentation.theme.titleMediumEmphasized
import com.aragones.sergio.util.extensions.isNotBlank
import org.jetbrains.compose.resources.stringResource
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.add_book_to_saga
import reader_collection.app.generated.resources.already_belongs_to_saga
import reader_collection.app.generated.resources.assigned_as_ordinal_volume
import reader_collection.app.generated.resources.available_tag
import reader_collection.app.generated.resources.books_already_in_saga_warning
import reader_collection.app.generated.resources.confirm_and_assign_position
import reader_collection.app.generated.resources.ic_default_book_cover_blue
import reader_collection.app.generated.resources.link_to_collection
import reader_collection.app.generated.resources.no_results_text
import reader_collection.app.generated.resources.position_in_saga_section
import reader_collection.app.generated.resources.reading_ordinal_order
import reader_collection.app.generated.resources.search_in_library
import reader_collection.app.generated.resources.select_book_from_library

@Composable
fun AddBookToSagaScreen(
    state: AddBookToSagaUiState,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onSelectBook: (String) -> Unit,
    onPositionChanged: (Int) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AddBookToSagaToolbar(onBack)
            },
            bottomBar = {
                MainActionButton(
                    text = stringResource(Res.string.confirm_and_assign_position),
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    enabled = when (state) {
                        is AddBookToSagaUiState.Empty -> false
                        is AddBookToSagaUiState.Success -> state.selectedBookId != null
                    },
                )
            },
        ) { paddingValues ->
            AddBookToSagaScreenContent(
                state = state,
                onSearch = onSearch,
                onSelectBook = onSelectBook,
                onPositionChanged = onPositionChanged,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            )
        }
        if (state.isLoading) {
            CustomCircularProgressIndicator()
        }
    }
}

@Composable
private fun AddBookToSagaToolbar(onBack: () -> Unit, modifier: Modifier = Modifier) {
    CustomToolbar(
        title = stringResource(Res.string.add_book_to_saga),
        modifier = modifier,
        subtitle = stringResource(Res.string.link_to_collection),
        onBack = onBack,
    )
}

@Composable
private fun AddBookToSagaScreenContent(
    state: AddBookToSagaUiState,
    onSearch: (String) -> Unit,
    onSelectBook: (String) -> Unit,
    onPositionChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item {
            SearchBar(
                text = state.query,
                onSearch = onSearch,
                modifier = Modifier.fillMaxWidth(),
                showLeadingIcon = true,
                inputHintText = stringResource(Res.string.search_in_library),
                requestFocusByDefault = false,
                searchOnClear = true,
            )
        }
        item {
            Spacer(Modifier.height(24.dp))
        }
        item {
            Text(
                text = stringResource(Res.string.select_book_from_library),
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        when (state) {
            is AddBookToSagaUiState.Empty -> item {
                EmptyStateCard(subtitle = stringResource(Res.string.no_results_text))
            }
            is AddBookToSagaUiState.Success -> if (state.filteredBooks.books.isEmpty()) {
                item {
                    NoResultsStateCard(query = state.query)
                }
            } else {
                item {
                    InfoBannerCard(
                        text = stringResource(Res.string.books_already_in_saga_warning),
                    )
                }
                items(state.filteredBooks.books, key = { it.id }) { book ->
                    SelectableBookRowItem(
                        book = book,
                        isSelected = book.id == state.selectedBookId,
                        onSelect = { onSelectBook(book.id) },
                    )
                }
            }
        }
        item {
            Spacer(Modifier.height(24.dp))
        }
        item {
            PositionSection(
                position = state.selectedPosition,
                onPositionChanged = onPositionChanged,
            )
        }
    }
}

@Composable
private fun InfoBannerCard(text: String, modifier: Modifier = Modifier) {
    SecondaryCustomCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                painter = rememberVectorPainter(Icons.Default.Lock),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun SelectableBookRowItem(
    book: BookUi,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val belongsToOtherSaga = book.saga != null
    CustomCard(
        modifier = modifier,
        contentModifier = Modifier
            .fillMaxWidth()
            .then(
                if (!belongsToOtherSaga) {
                    Modifier.clickable(onClick = onSelect)
                } else {
                    Modifier
                },
            ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary,
        ).takeIf { isSelected },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ImageWithLoading(
                imageUrl = book.thumbnail,
                placeholder = Res.drawable.ic_default_book_cover_blue,
                modifier = Modifier.widthIn(max = 80.dp).height(150.dp),
                contentDescription = book.title,
                shape = MaterialTheme.shapes.extraSmall,
            )
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = book.title ?: "-",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.primary,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 3,
                )
                if (book.author.isNotBlank()) {
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.weight(1f))
                if (belongsToOtherSaga) {
                    CustomChip(
                        title = stringResource(
                            Res.string.already_belongs_to_saga,
                            book.saga,
                        ),
                        color = MaterialTheme.colorScheme.error,
                        backgroundColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                    )
                } else {
                    CustomChip(
                        title = stringResource(Res.string.available_tag),
                        color = EbonyClay,
                        backgroundColor = RoseBud,
                    )
                }
            }
            if (belongsToOtherSaga) {
                Icon(
                    painter = rememberVectorPainter(Icons.Default.Lock),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp).align(Alignment.CenterVertically),
                )
            } else {
                RadioButton(
                    selected = isSelected,
                    onClick = onSelect,
                    modifier = Modifier.align(Alignment.CenterVertically),
                    colors = RadioButtonDefaults.colors(
                        selectedColor = MaterialTheme.colorScheme.primary,
                        unselectedColor = MaterialTheme.colorScheme.tertiary,
                        disabledUnselectedColor = MaterialTheme.colorScheme.tertiary.copy(
                            alpha = 0.3f,
                        ),
                    ),
                )
            }
        }
    }
}

@Composable
private fun PositionSection(
    position: AddBookToSagaUiState.Position,
    onPositionChanged: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.position_in_saga_section),
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        CustomCard(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.reading_ordinal_order),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    PositionStepper(
                        position = position.cardinal,
                        onPositionChanged = onPositionChanged,
                    )
                }
                Text(
                    text = stringResource(
                        Res.string.assigned_as_ordinal_volume,
                        stringResource(position.ordinal, position.cardinal).lowercase(),
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = RoseBud,
                )
            }
        }
    }
}

@Composable
private fun PositionStepper(position: Int, onPositionChanged: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedIconButton(
            onClick = { onPositionChanged((position - 1).coerceAtLeast(1)) },
            enabled = position > 1,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(36.dp),
            colors = IconButtonDefaults.outlinedIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                contentColor = MaterialTheme.colorScheme.primary,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)),
        ) {
            Icon(
                painter = rememberVectorPainter(Icons.Default.Remove),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = "#$position",
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        OutlinedIconButton(
            onClick = { onPositionChanged(position + 1) },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(36.dp),
            colors = IconButtonDefaults.outlinedIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                contentColor = MaterialTheme.colorScheme.primary,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)),
        ) {
            Icon(
                painter = rememberVectorPainter(Icons.Default.Add),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@CustomPreviewLightDarkLong
@Composable
fun AddBookToSagaScreenPreview(
    @PreviewParameter(AddBookToSagaScreenPreviewParameterProvider::class)
    state: AddBookToSagaUiState,
) {
    ReaderCollectionTheme {
        AddBookToSagaScreen(
            state = state,
            onBack = {},
            onSearch = {},
            onSelectBook = {},
            onPositionChanged = {},
            onConfirm = {},
            modifier = Modifier.background(MaterialTheme.colorScheme.background),
        )
    }
}

private class AddBookToSagaScreenPreviewParameterProvider :
    PreviewParameterProvider<AddBookToSagaUiState> {

    private val seed = BooksUi(
        listOf(
            BookUi(
                id = "1",
                title = "Harry Potter y la piedra filosofal",
                author = "J.K. Rowling",
                saga = "Harry Potter",
            ),
            BookUi(
                id = "2",
                title = "Harry Potter y la cámara secreta",
                author = "J.K. Rowling",
                saga = "Harry Potter",
            ),
            BookUi(
                id = "3",
                title = "Harry Potter y el prisionero de azkaban",
                author = "J.K. Rowling",
            ),
            BookUi(
                id = "4",
                title = "Harry Potter y el cáliz de fuego",
                author = "J.K. Rowling",
            ),
            BookUi(
                id = "5",
                title = "Harry Potter y la orden del fénix",
                author = "J.K. Rowling",
            ),
            BookUi(
                id = "6",
                title = "Harry Potter y el misterio del príncipe",
                author = "J.K. Rowling",
            ),
            BookUi(
                id = "7",
                title = "Harry Potter y las reliquias de la muerte",
                author = "J.K. Rowling",
            ),
        ),
    )

    override val values: Sequence<AddBookToSagaUiState>
        get() = sequenceOf(
            AddBookToSagaUiState.Success(
                query = "",
                isLoading = false,
                selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(3),
                books = seed,
                selectedBookId = null,
            ),
            AddBookToSagaUiState.Success(
                query = "Potter",
                isLoading = false,
                selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(11),
                books = seed,
                selectedBookId = "3",
            ),
            AddBookToSagaUiState.Success(
                query = "Eragon",
                isLoading = false,
                selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(11),
                books = seed,
                selectedBookId = "3",
            ),
            AddBookToSagaUiState.Empty(
                query = "",
                isLoading = false,
                selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
            ),
            AddBookToSagaUiState.Empty(
                query = "",
                isLoading = true,
                selectedPosition = AddBookToSagaUiState.Position.getFromCardinal(1),
            ),
        )
}
