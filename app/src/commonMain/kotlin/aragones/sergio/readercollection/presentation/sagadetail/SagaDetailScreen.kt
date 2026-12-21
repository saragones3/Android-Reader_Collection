/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 5/11/2026
 */

package aragones.sergio.readercollection.presentation.sagadetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import aragones.sergio.readercollection.presentation.components.CustomCard
import aragones.sergio.readercollection.presentation.components.CustomChip
import aragones.sergio.readercollection.presentation.components.CustomCircularProgressIndicator
import aragones.sergio.readercollection.presentation.components.CustomOutlinedTextField
import aragones.sergio.readercollection.presentation.components.CustomPreviewLightDarkLong
import aragones.sergio.readercollection.presentation.components.CustomToolbar
import aragones.sergio.readercollection.presentation.components.EmptyStateCard
import aragones.sergio.readercollection.presentation.components.ImageWithLoading
import aragones.sergio.readercollection.presentation.components.MainOutlinedButton
import aragones.sergio.readercollection.presentation.components.SecondaryCustomCard
import aragones.sergio.readercollection.presentation.components.SecondaryTextButton
import aragones.sergio.readercollection.presentation.components.StateCardData
import aragones.sergio.readercollection.presentation.components.TopAppBarIcon
import aragones.sergio.readercollection.presentation.components.withDescription
import aragones.sergio.readercollection.presentation.theme.LightRoseBud
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionTheme
import aragones.sergio.readercollection.presentation.theme.RoseBud
import aragones.sergio.readercollection.presentation.theme.headlineSmallEmphasized
import aragones.sergio.readercollection.presentation.theme.labelMediumEmphasized
import aragones.sergio.readercollection.presentation.theme.labelSmallEmphasized
import aragones.sergio.readercollection.presentation.theme.success
import aragones.sergio.readercollection.presentation.theme.titleMediumEmphasized
import com.aragones.sergio.util.BookState
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.add_book_to_saga
import reader_collection.app.generated.resources.author_and_pages
import reader_collection.app.generated.resources.cancel_changes
import reader_collection.app.generated.resources.delete_saga
import reader_collection.app.generated.resources.edit_saga
import reader_collection.app.generated.resources.ic_default_book_cover_blue
import reader_collection.app.generated.resources.literary_saga_label
import reader_collection.app.generated.resources.no_books_in_saga_text
import reader_collection.app.generated.resources.no_books_in_saga_title
import reader_collection.app.generated.resources.ordinal_fifth
import reader_collection.app.generated.resources.ordinal_first
import reader_collection.app.generated.resources.ordinal_fourth
import reader_collection.app.generated.resources.ordinal_second
import reader_collection.app.generated.resources.ordinal_seventh
import reader_collection.app.generated.resources.ordinal_sixth
import reader_collection.app.generated.resources.ordinal_third
import reader_collection.app.generated.resources.read
import reader_collection.app.generated.resources.reading
import reader_collection.app.generated.resources.reading_order
import reader_collection.app.generated.resources.saga_info_text
import reader_collection.app.generated.resources.saga_name
import reader_collection.app.generated.resources.saga_order
import reader_collection.app.generated.resources.saga_progress_format
import reader_collection.app.generated.resources.save_changes
import reader_collection.app.generated.resources.unlink_book
import reader_collection.app.generated.resources.volumes_assigned
import reader_collection.app.generated.resources.volumes_count

@Composable
fun SagaDetailScreen(
    state: SagaDetailUiState,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onSaveEdit: () -> Unit,
    onNameChanged: (String) -> Unit,
    onBookClick: (String) -> Unit,
    onSwapPositions: (Int, Int) -> Unit,
    onRemoveBook: (String) -> Unit,
    onAddBookClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column {
            SagaDetailToolbar(
                isEditing = state.isEditing,
                onBack = onBack,
                onDelete = onDelete,
                onEdit = onEdit,
                onCancelEdit = onCancelEdit,
                onSaveEdit = onSaveEdit,
            )
            SagaDetailScreenContent(
                saga = state.saga,
                isEditing = state.isEditing,
                onNameChanged = onNameChanged,
                onBookClick = onBookClick,
                onSwapPositions = onSwapPositions,
                onRemoveBook = onRemoveBook,
                onAddBookClick = { onAddBookClick(state.saga.id) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
            )
        }
        if (state.isLoading) {
            CustomCircularProgressIndicator()
        }
    }
}

@Composable
private fun SagaDetailToolbar(
    isEditing: Boolean,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onSaveEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CustomToolbar(
        title = stringResource(Res.string.edit_saga),
        modifier = modifier,
        onBack = onBack,
        actions = {
            if (isEditing) {
                TopAppBarIcon(
                    accessibilityPainter = rememberVectorPainter(Icons.Default.Save)
                        .withDescription(stringResource(Res.string.save_changes)),
                    onClick = onSaveEdit,
                )
                TopAppBarIcon(
                    accessibilityPainter = rememberVectorPainter(Icons.Default.Cancel)
                        .withDescription(stringResource(Res.string.cancel_changes)),
                    onClick = onCancelEdit,
                )
            } else {
                TopAppBarIcon(
                    accessibilityPainter = rememberVectorPainter(Icons.Default.Edit)
                        .withDescription(stringResource(Res.string.edit_saga)),
                    onClick = onEdit,
                )
                TopAppBarIcon(
                    accessibilityPainter = rememberVectorPainter(Icons.Default.Delete)
                        .withDescription(stringResource(Res.string.delete_saga)),
                    onClick = onDelete,
                )
            }
        },
    )
}

@Composable
private fun SagaDetailScreenContent(
    saga: SagaUi,
    isEditing: Boolean,
    onNameChanged: (String) -> Unit,
    onBookClick: (String) -> Unit,
    onSwapPositions: (Int, Int) -> Unit,
    onRemoveBook: (String) -> Unit,
    onAddBookClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            SagaMainInfo(
                name = saga.name,
                author = saga.author,
                booksCount = saga.books.books.size,
                readBooksCount = saga.books.books.count { it.state == BookState.READ },
                isEditing = isEditing,
                onNameChanged = onNameChanged,
            )
        }
        item {
            BooksHeader(booksCount = saga.books.books.size)
        }
        if (saga.books.books.isEmpty()) {
            item {
                EmptyStateCard(
                    subtitle = stringResource(Res.string.no_books_in_saga_text),
                    title = stringResource(Res.string.no_books_in_saga_title),
                    action = StateCardData.Action(
                        title = stringResource(Res.string.add_book_to_saga),
                        onClick = onAddBookClick,
                    ),
                )
            }
        } else {
            itemsIndexed(saga.books.books, key = { _, book -> book.id }) { index, book ->
                SagaBookRowItem(
                    book = book,
                    isEditing = isEditing,
                    isFirst = index == 0,
                    isLast = index == saga.books.books.size - 1,
                    onBookClick = { onBookClick(book.id) },
                    onMoveUp = { onSwapPositions(index, index - 1) },
                    onMoveDown = { onSwapPositions(index, index + 1) },
                    onRemoveBook = { onRemoveBook(book.id) },
                )
            }
            item {
                MainOutlinedButton(
                    text = stringResource(Res.string.add_book_to_saga),
                    onClick = onAddBookClick,
                    modifier = Modifier.fillMaxWidth(),
                    painter = rememberVectorPainter(Icons.Default.AddCircle)
                        .withDescription(null),
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SagaMainInfo(
    name: String,
    author: String,
    booksCount: Int,
    readBooksCount: Int,
    isEditing: Boolean,
    onNameChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    CustomCard(modifier = modifier) {
        Text(
            text = stringResource(Res.string.literary_saga_label).uppercase(),
            style = MaterialTheme.typography.labelSmallEmphasized,
            color = RoseBud,
        )
        Spacer(Modifier.height(8.dp))
        if (isEditing) {
            CustomOutlinedTextField(
                text = name,
                labelText = stringResource(Res.string.saga_name),
                onTextChanged = onNameChanged,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = author,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        ReadingProgress(
            booksCount = booksCount,
            readBooksCount = readBooksCount,
        )
        InfoCard()
    }
}

@Composable
private fun ReadingProgress(booksCount: Int, readBooksCount: Int, modifier: Modifier = Modifier) {
    val progress = if (booksCount > 0) {
        readBooksCount.toFloat() / booksCount.toFloat()
    } else {
        0f
    }
    val progressPercent = (progress * 100).toInt()

    SecondaryCustomCard(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = rememberVectorPainter(Icons.AutoMirrored.Filled.MenuBook),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = pluralStringResource(Res.plurals.volumes_assigned, booksCount, booksCount),
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(
                    Res.string.saga_progress_format,
                    readBooksCount,
                    booksCount,
                    progressPercent,
                ),
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(MaterialTheme.shapes.large),
            color = if (booksCount == readBooksCount) {
                MaterialTheme.colorScheme.success
            } else {
                RoseBud
            },
            trackColor = if (booksCount == readBooksCount && booksCount > 0) {
                MaterialTheme.colorScheme.success
            } else {
                MaterialTheme.colorScheme.secondary
            },
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun InfoCard(modifier: Modifier = Modifier) {
    SecondaryCustomCard(modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                painter = rememberVectorPainter(Icons.Default.Info),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = stringResource(Res.string.saga_info_text),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BooksHeader(booksCount: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.reading_order),
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.primary,
            )
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primary,
            ) {
                Text(
                    text = pluralStringResource(Res.plurals.volumes_count, booksCount, booksCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun SagaBookRowItem(
    book: BookUi,
    isEditing: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onBookClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemoveBook: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CustomCard(
        modifier = modifier,
        contentModifier = Modifier
            .fillMaxWidth()
            .clickable { onBookClick() },
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isEditing) {
                ReorderArrows(
                    showUp = !isFirst,
                    showDown = !isLast,
                    onMoveUp = onMoveUp,
                    onMoveDown = onMoveDown,
                )
            }
            ImageWithLoading(
                imageUrl = book.thumbnail,
                placeholder = Res.drawable.ic_default_book_cover_blue,
                modifier = Modifier.widthIn(max = 80.dp).height(150.dp),
                contentDescription = book.title,
                shape = MaterialTheme.shapes.extraSmall,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SagaBookHeader(book.sagaPosition, book.state)
                Text(
                    text = book.title ?: "-",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.primary,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                )
                Text(
                    text = stringResource(Res.string.author_and_pages, book.author, book.pageCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
                if (!isEditing) {
                    SecondaryTextButton(
                        text = stringResource(Res.string.unlink_book),
                        onClick = onRemoveBook,
                        color = MaterialTheme.colorScheme.error,
                        typography = MaterialTheme.typography.labelSmallEmphasized,
                        contentPadding = PaddingValues(0.dp),
                        painter = rememberVectorPainter(Icons.Default.LinkOff)
                            .withDescription(null),
                    )
                }
            }
        }
    }
}

@Composable
private fun SagaBookHeader(
    position: BookUi.Position,
    state: String?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CustomChip(
            title = stringResource(
                Res.string.saga_order,
                position.cardinal,
                stringResource(position.ordinal, position.cardinal),
            ),
            backgroundColor = LightRoseBud,
            modifier = Modifier.weight(1f),
        )
        when (state) {
            BookState.READ -> {
                CustomChip(
                    title = stringResource(Res.string.read),
                    backgroundColor = Color.Transparent,
                    startIcon = rememberVectorPainter(Icons.Default.CheckCircle)
                        .withDescription(null),
                )
            }
            BookState.READING -> {
                CustomChip(
                    title = stringResource(Res.string.reading),
                    backgroundColor = Color.Transparent,
                    startIcon = rememberVectorPainter(Icons.AutoMirrored.Filled.MenuBook)
                        .withDescription(null),
                )
            }
            else -> {}
        }
    }
}

@Composable
private fun ReorderArrows(
    showUp: Boolean,
    showDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showUp) {
            IconButton(
                onClick = onMoveUp,
                modifier = Modifier.size(36.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
                shape = MaterialTheme.shapes.extraSmall,
            ) {
                Icon(
                    painter = rememberVectorPainter(Icons.Default.ArrowUpward),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        if (showDown) {
            IconButton(
                onClick = onMoveDown,
                modifier = Modifier.size(36.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
                shape = MaterialTheme.shapes.extraSmall,
            ) {
                Icon(
                    painter = rememberVectorPainter(Icons.Default.ArrowDownward),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@CustomPreviewLightDarkLong
@Composable
fun SagaDetailScreenPreview(
    @PreviewParameter(SagaDetailScreenPreviewParameterProvider::class) state: SagaDetailUiState,
) {
    ReaderCollectionTheme {
        SagaDetailScreen(
            state = state,
            onBack = {},
            onDelete = {},
            onEdit = {},
            onCancelEdit = {},
            onSaveEdit = {},
            onNameChanged = {},
            onBookClick = {},
            onSwapPositions = { _, _ -> },
            onRemoveBook = {},
            onAddBookClick = {},
            modifier = Modifier.background(MaterialTheme.colorScheme.background),
        )
    }
}

private class SagaDetailScreenPreviewParameterProvider :
    PreviewParameterProvider<SagaDetailUiState> {

    private val seed = SagaUi(
        name = "Harry Potter",
        author = "J.K. Rowling",
        books = BooksUi(
            listOf(
                BookUi(
                    id = "1",
                    title = "Harry Potter y la piedra filosofal",
                    author = "J.K. Rowling",
                    pageCount = 100,
                    state = BookState.READ,
                    sagaPosition = BookUi.Position(1, Res.string.ordinal_first),
                ),
                BookUi(
                    id = "2",
                    title = "Harry Potter y la cámara secreta",
                    author = "J.K. Rowling",
                    pageCount = 200,
                    state = BookState.READ,
                    sagaPosition = BookUi.Position(2, Res.string.ordinal_second),
                ),
                BookUi(
                    id = "3",
                    title = "Harry Potter y el prisionero de azkaban",
                    author = "J.K. Rowling",
                    pageCount = 300,
                    state = BookState.READ,
                    sagaPosition = BookUi.Position(3, Res.string.ordinal_third),
                ),
                BookUi(
                    id = "4",
                    title = "Harry Potter y el cáliz de fuego",
                    author = "J.K. Rowling",
                    pageCount = 400,
                    state = BookState.READ,
                    sagaPosition = BookUi.Position(4, Res.string.ordinal_fourth),
                ),
                BookUi(
                    id = "5",
                    title = "Harry Potter y la orden del fénix",
                    author = "J.K. Rowling",
                    pageCount = 500,
                    state = BookState.READ,
                    sagaPosition = BookUi.Position(5, Res.string.ordinal_fifth),
                ),
                BookUi(
                    id = "6",
                    title = "Harry Potter y el misterio del príncipe",
                    author = "J.K. Rowling",
                    pageCount = 600,
                    state = BookState.READING,
                    sagaPosition = BookUi.Position(6, Res.string.ordinal_sixth),
                ),
                BookUi(
                    id = "7",
                    title = "Harry Potter y las reliquias de la muerte",
                    author = "J.K. Rowling",
                    pageCount = 700,
                    state = BookState.PENDING,
                    sagaPosition = BookUi.Position(7, Res.string.ordinal_seventh),
                ),
            ),
        ),
    )
    override val values: Sequence<SagaDetailUiState>
        get() = sequenceOf(
            SagaDetailUiState(
                saga = seed,
                isLoading = false,
                isEditing = false,
            ),
            SagaDetailUiState(
                saga = seed.copy(books = BooksUi(listOf(seed.books.books.first()))),
                isLoading = false,
                isEditing = true,
            ),
            SagaDetailUiState(
                saga = seed.copy(books = BooksUi()),
                isLoading = false,
                isEditing = false,
            ),
            SagaDetailUiState(
                saga = SagaUi(),
                isLoading = true,
                isEditing = false,
            ),
        )
}
