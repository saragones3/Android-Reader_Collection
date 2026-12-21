/*
 * Copyright (c) 2024 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 28/12/2024
 */

package aragones.sergio.readercollection.presentation.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import aragones.sergio.readercollection.data.remote.model.STATES
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.Books
import aragones.sergio.readercollection.presentation.components.BooksSection
import aragones.sergio.readercollection.presentation.components.CustomCard
import aragones.sergio.readercollection.presentation.components.CustomCircularProgressIndicator
import aragones.sergio.readercollection.presentation.components.CustomFilterChip
import aragones.sergio.readercollection.presentation.components.CustomPreviewLightDarkLong
import aragones.sergio.readercollection.presentation.components.CustomToolbar
import aragones.sergio.readercollection.presentation.components.EmptyStateCard
import aragones.sergio.readercollection.presentation.components.ListButton
import aragones.sergio.readercollection.presentation.components.MainActionButton
import aragones.sergio.readercollection.presentation.components.NoResultsStateCard
import aragones.sergio.readercollection.presentation.components.ReadingBookItem
import aragones.sergio.readercollection.presentation.components.SearchBar
import aragones.sergio.readercollection.presentation.components.SecondaryButton
import aragones.sergio.readercollection.presentation.components.SecondaryCustomCard
import aragones.sergio.readercollection.presentation.components.ShowMoreItems
import aragones.sergio.readercollection.presentation.components.StateCardData
import aragones.sergio.readercollection.presentation.components.TopAppBarIcon
import aragones.sergio.readercollection.presentation.components.VerticalBookItem
import aragones.sergio.readercollection.presentation.components.withDescription
import aragones.sergio.readercollection.presentation.theme.AppUiProvider.getScreenWidth
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionTheme
import aragones.sergio.readercollection.presentation.theme.RoseBud
import aragones.sergio.readercollection.presentation.theme.headlineSmallEmphasized
import aragones.sergio.readercollection.presentation.theme.labelMediumEmphasized
import aragones.sergio.readercollection.presentation.theme.labelSmallEmphasized
import aragones.sergio.readercollection.presentation.theme.success
import aragones.sergio.readercollection.presentation.theme.titleLargeEmphasized
import aragones.sergio.readercollection.presentation.theme.titleMediumEmphasized
import com.aragones.sergio.util.BookState
import com.aragones.sergio.util.Constants
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.accept
import reader_collection.app.generated.resources.add_book
import reader_collection.app.generated.resources.create_saga_action
import reader_collection.app.generated.resources.empty_library_description
import reader_collection.app.generated.resources.empty_saga_description
import reader_collection.app.generated.resources.empty_saga_title
import reader_collection.app.generated.resources.empty_sagas_description
import reader_collection.app.generated.resources.explore_catalog_action
import reader_collection.app.generated.resources.go_to_add_new_book
import reader_collection.app.generated.resources.ic_save_book
import reader_collection.app.generated.resources.image_user_reading
import reader_collection.app.generated.resources.new_saga
import reader_collection.app.generated.resources.not_reading_anything_yet
import reader_collection.app.generated.resources.pending
import reader_collection.app.generated.resources.read
import reader_collection.app.generated.resources.saga_progress_format
import reader_collection.app.generated.resources.search_in_library
import reader_collection.app.generated.resources.sort_books
import reader_collection.app.generated.resources.title_library
import reader_collection.app.generated.resources.title_sagas

@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onSortClick: () -> Unit,
    onSearch: (String) -> Unit,
    onBookClick: (String) -> Unit,
    onShowAll: (String) -> Unit,
    onSwitchToLeft: (Int) -> Unit,
    onSwitchToRight: (Int) -> Unit,
    onBookStateChange: (Book) -> Unit,
    onAddBook: () -> Unit,
    onSagaClick: (String) -> Unit,
    onCreateSagaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        Column {
            LibraryToolbar(scrollState, onSortClick)
            LibraryScreenContent(
                state = state,
                scrollState = scrollState,
                onSearch = onSearch,
                onBookClick = onBookClick,
                onBookStateChange = onBookStateChange,
                onShowAll = onShowAll,
                onSwitchToLeft = onSwitchToLeft,
                onSwitchToRight = onSwitchToRight,
                onAddBook = onAddBook,
                onSagaClick = onSagaClick,
                onCreateSagaClick = onCreateSagaClick,
            )
        }
        ListButton(
            painter = painterResource(Res.drawable.ic_save_book)
                .withDescription(stringResource(Res.string.go_to_add_new_book)),
            onClick = onAddBook,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
    }
    if (state.isLoading) {
        CustomCircularProgressIndicator()
    }
}

@Composable
private fun LibraryScreenContent(
    state: LibraryUiState,
    scrollState: ScrollState,
    onSearch: (String) -> Unit,
    onBookClick: (String) -> Unit,
    onBookStateChange: (Book) -> Unit,
    onShowAll: (String) -> Unit,
    onSwitchToLeft: (Int) -> Unit,
    onSwitchToRight: (Int) -> Unit,
    onAddBook: () -> Unit,
    onSagaClick: (String) -> Unit,
    onCreateSagaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .verticalScroll(scrollState),
    ) {
        SearchBar(
            text = state.query,
            onSearch = onSearch,
            modifier = Modifier
                .widthIn(max = 500.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            showLeadingIcon = true,
            inputHintText = stringResource(Res.string.search_in_library),
            requestFocusByDefault = false,
            searchOnClear = true,
        )
        Spacer(Modifier.height(16.dp))
        when (state) {
            is LibraryUiState.Empty -> if (state.query.isEmpty()) {
                EmptyStateCard(
                    subtitle = stringResource(Res.string.empty_library_description),
                    modifier = Modifier
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                        }.padding(vertical = 24.dp),
                    action = StateCardData.Action(
                        title = stringResource(Res.string.explore_catalog_action),
                        onClick = onAddBook,
                    ),
                )
            } else {
                NoResultsStateCard(
                    query = state.query,
                    modifier = Modifier
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                        }.padding(vertical = 24.dp),
                )
            }
            is LibraryUiState.Success -> LibraryComponent(
                books = state.books,
                sagas = state.sagas,
                query = state.query,
                onBookClick = onBookClick,
                onBookStateChange = onBookStateChange,
                onShowAll = onShowAll,
                onSwitchToLeft = onSwitchToLeft,
                onSwitchToRight = onSwitchToRight,
                onSagaClick = onSagaClick,
                onCreateSagaClick = onCreateSagaClick,
                modifier = Modifier.fillMaxSize().semantics {
                    liveRegion = LiveRegionMode.Polite
                },
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun LibraryToolbar(
    scrollState: ScrollState,
    onSortClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val elevation by remember {
        derivedStateOf {
            when (scrollState.value) {
                0 -> 0.dp
                else -> 4.dp
            }
        }
    }
    CustomToolbar(
        title = stringResource(Res.string.title_library),
        modifier = modifier.shadow(elevation),
        backgroundColor = MaterialTheme.colorScheme.background,
        actions = {
            TopAppBarIcon(
                accessibilityPainter = rememberVectorPainter(Icons.AutoMirrored.Filled.Sort)
                    .withDescription(stringResource(Res.string.sort_books)),
                onClick = onSortClick,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibraryComponent(
    books: Books,
    sagas: SagasUi,
    query: String,
    onBookClick: (String) -> Unit,
    onBookStateChange: (Book) -> Unit,
    onShowAll: (String) -> Unit,
    onSwitchToLeft: (Int) -> Unit,
    onSwitchToRight: (Int) -> Unit,
    onSagaClick: (String) -> Unit,
    onCreateSagaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val readingBooks = books.books.filter { it.isReading() }
    val pendingBooks = books.books.filter { it.isPending() }.sortedBy { it.priority }
    val readBooks = books.books.filter { !it.isReading() && !it.isPending() }

    val sheetState = rememberModalBottomSheetState()
    val coroutineScope = rememberCoroutineScope()
    var selectedBook by remember { mutableStateOf<Book?>(null) }
    var selectedState by remember { mutableStateOf<String?>(null) }
    val onLongClickBook: (Book) -> Unit = { book ->
        selectedBook = book
        selectedState = book.state
        coroutineScope.launch {
            sheetState.show()
        }
    }

    Column(modifier) {
        ReadingBooksSection(
            books = Books(readingBooks),
            isSearching = query.isNotBlank(),
            onBookClick = onBookClick,
            onLongClick = onLongClickBook,
            modifier = Modifier
                .height(300.dp)
                .fillMaxWidth(),
        )
        BooksSection(
            title = stringResource(Res.string.pending),
            books = Books(pendingBooks),
            onShowAll = {
                onShowAll(BookState.PENDING)
            }.takeIf { pendingBooks.size > Constants.BOOKS_TO_SHOW },
            onBookClick = onBookClick,
            isSwitchingEnabled = query.isBlank(),
            onSwitchToLeft = onSwitchToLeft,
            onSwitchToRight = onSwitchToRight,
            onLongClickBook = onLongClickBook,
        )
        BooksSection(
            title = stringResource(Res.string.read),
            books = Books(readBooks),
            onShowAll = {
                onShowAll(BookState.READ)
            }.takeIf { readBooks.size > Constants.BOOKS_TO_SHOW },
            onBookClick = onBookClick,
            showDivider = sagas.sagas.isNotEmpty(),
            onLongClickBook = onLongClickBook,
        )
        SagasSection(
            sagas = sagas,
            onSagaClick = onSagaClick,
            onBookClick = onBookClick,
            onCreateSagaClick = onCreateSagaClick,
        )
    }

    if (sheetState.isVisible) {
        ModalBottomSheet(
            onDismissRequest = {},
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            selectedBook?.let { book ->
                BottomSheetContent(
                    title = book.title ?: "",
                    bookState = selectedState,
                    onStateClick = { newState ->
                        selectedState = newState
                    },
                    onDone = {
                        if (selectedState != book.state) {
                            val modifiedBook = book.copy(state = selectedState)
                            onBookStateChange(modifiedBook)
                        }
                        coroutineScope.launch {
                            sheetState.hide()
                            selectedState = null
                            selectedBook = null
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ReadingBooksSection(
    books: Books,
    isSearching: Boolean,
    onBookClick: (String) -> Unit,
    onLongClick: (Book) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (books.books.isNotEmpty() || !isSearching) {
        Column(modifier) {
            if (books.books.isNotEmpty()) {
                ReadingBooksContentSection(
                    books = books,
                    onBookClick = onBookClick,
                    onLongClick = onLongClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                )
            } else {
                Image(
                    painter = painterResource(Res.drawable.image_user_reading),
                    contentDescription = stringResource(Res.string.not_reading_anything_yet),
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.5f)
                        .weight(1f)
                        .align(Alignment.CenterHorizontally),
                )
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.tertiary,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ReadingBooksContentSection(
    books: Books,
    onBookClick: (String) -> Unit,
    onLongClick: (Book) -> Unit,
    modifier: Modifier = Modifier,
) {
    val screenWidthDp = getScreenWidth()
    LazyRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(books.books) { book ->
            ReadingBookItem(
                book = book,
                onBookClick = onBookClick,
                onLongClick = onLongClick,
                modifier = Modifier.width(screenWidthDp.dp - 48.dp),
            )
        }
    }
}

@Composable
private fun BottomSheetContent(
    title: String,
    bookState: String?,
    onStateClick: (String) -> Unit,
    onDone: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.tertiary,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            for (state in STATES) {
                CustomFilterChip(
                    title = state.name,
                    selected = state.id == bookState,
                    onClick = { onStateClick(state.id) },
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.tertiary,
                    ),
                    selectedIcon = rememberVectorPainter(Icons.Default.Done)
                        .withDescription(null)
                        .takeIf { state.id == bookState },
                )
            }
        }
        MainActionButton(
            text = stringResource(Res.string.accept),
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SagasSection(
    sagas: SagasUi,
    onSagaClick: (String) -> Unit,
    onBookClick: (String) -> Unit,
    onCreateSagaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visibleSagasLimit by rememberSaveable { mutableIntStateOf(Constants.BOOKS_TO_SHOW) }
    val sagasToShow = sagas.sagas.take(visibleSagasLimit)
    val hasMore = sagas.sagas.size > visibleSagasLimit

    Column(modifier) {
        SagasSectionHeader(
            sagasCount = sagas.sagas.size,
            onCreateSagaClick = onCreateSagaClick,
        )
        if (sagasToShow.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(sagasToShow, key = { it.id }) { saga ->
                    SagaCardItem(
                        saga = saga,
                        onSagaClick = { onSagaClick(saga.id) },
                        onBookClick = onBookClick,
                        onAddBookClick = { onSagaClick(saga.id) },
                        modifier = Modifier
                            .fillParentMaxWidth(0.8f)
                            .height(450.dp),
                    )
                }
                if (hasMore) {
                    item {
                        ShowMoreItems(
                            onClick = {
                                visibleSagasLimit += Constants.BOOKS_TO_SHOW
                            },
                            modifier = Modifier.height(450.dp),
                        )
                    }
                }
            }
        } else {
            EmptyStateCard(
                subtitle = stringResource(Res.string.empty_sagas_description),
                modifier = Modifier
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                    }.padding(vertical = 24.dp),
                action = StateCardData.Action(
                    title = stringResource(Res.string.create_saga_action),
                    onClick = onCreateSagaClick,
                ),
            )
        }
    }
}

@Composable
private fun SagasSectionHeader(
    sagasCount: Int,
    onCreateSagaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.title_sagas),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Badge(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.secondary,
        ) {
            Text(
                text = sagasCount.toString(),
                style = MaterialTheme.typography.labelSmallEmphasized,
                modifier = Modifier.padding(4.dp),
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        SecondaryButton(
            text = stringResource(Res.string.new_saga),
            onClick = onCreateSagaClick,
            startPainter = rememberVectorPainter(Icons.Default.Add).withDescription(null),
        )
    }
}

@Composable
private fun SagaCardItem(
    saga: SagaUi,
    onSagaClick: () -> Unit,
    onBookClick: (String) -> Unit,
    onAddBookClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CustomCard(
        modifier = modifier
            .clickable { onSagaClick() },
        contentModifier = Modifier.fillMaxHeight(),
    ) {
        Text(
            text = saga.name,
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        if (saga.author.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = saga.author,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(16.dp))
        SagaCardContent(
            books = saga.books,
            onBookClick = onBookClick,
            onAddBookClick = onAddBookClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SagaCardContent(
    books: Books,
    onBookClick: (String) -> Unit,
    onAddBookClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val booksCount = books.books.size
    val readBooksCount = books.books.count {
        (it.state == BookState.READ) || (!it.isReading() && !it.isPending())
    }
    val progress = if (booksCount > 0) {
        readBooksCount.toFloat() / booksCount.toFloat()
    } else {
        0f
    }
    val progressPercent = (progress * 100).toInt()

    if (books.books.isNotEmpty()) {
        LazyRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(books.books, key = { it.id }) { book ->
                VerticalBookItem(
                    book = book,
                    isSwitchLeftIconEnabled = false,
                    isSwitchRightIconEnabled = false,
                    onClick = { onBookClick(book.id) },
                    onSwitchToLeft = {},
                    onSwitchToRight = {},
                    onLongClick = {},
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(
                Res.string.saga_progress_format,
                readBooksCount,
                booksCount,
                progressPercent,
            ),
            style = MaterialTheme.typography.labelMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
            trackColor = if (booksCount == readBooksCount) {
                MaterialTheme.colorScheme.success
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    } else {
        EmptySagaContent(onAddBookClick, modifier)
    }
}

@Composable
private fun EmptySagaContent(onAddBookClick: () -> Unit, modifier: Modifier = Modifier) {
    SecondaryCustomCard(
        modifier = modifier.fillMaxWidth(),
        contentModifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = rememberVectorPainter(Icons.Default.Book),
            contentDescription = stringResource(Res.string.new_saga),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.empty_saga_title),
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.empty_saga_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.tertiary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        SecondaryButton(
            text = stringResource(Res.string.add_book),
            onClick = onAddBookClick,
            startPainter = rememberVectorPainter(Icons.Default.Add)
                .withDescription(null),
        )
    }
}

@CustomPreviewLightDarkLong
@Composable
fun LibraryScreenPreview(
    @PreviewParameter(LibraryScreenPreviewParameterProvider::class) state: LibraryUiState,
) {
    ReaderCollectionTheme {
        LibraryScreen(
            state = state,
            onSortClick = {},
            onSearch = {},
            onBookClick = {},
            onShowAll = {},
            onSwitchToLeft = {},
            onSwitchToRight = {},
            onBookStateChange = {},
            onAddBook = {},
            onSagaClick = {},
            onCreateSagaClick = {},
            modifier = Modifier.background(MaterialTheme.colorScheme.background),
        )
    }
}

private class LibraryScreenPreviewParameterProvider : PreviewParameterProvider<LibraryUiState> {

    private val seed = Books(
        listOf(
            Book("1").copy(
                title = "Reading book",
                authors = listOf("Author"),
                rating = 5.0,
                state = BookState.READING,
            ),
            Book("2").copy(
                title = "Reading book with large title",
                authors = listOf("Author"),
                rating = 5.0,
                state = BookState.READING,
            ),
            Book("3").copy(
                title = "Pending book",
                state = BookState.PENDING,
            ),
            Book("4").copy(
                title = "Pending book with large title",
                authors = listOf("Author"),
                state = BookState.PENDING,
            ),
            Book("5").copy(
                title = "Read book with large title",
                state = BookState.READ,
            ),
            Book("6").copy(
                title = "Read book",
                state = BookState.READ,
            ),
        ),
    )

    override val values: Sequence<LibraryUiState>
        get() = sequenceOf(
            LibraryUiState.Success(
                books = seed,
                sagas = SagasUi(
                    sagas = listOf(
                        SagaUi(
                            id = "1",
                            name = "Saga 1",
                            author = "Author of saga 1",
                            books = seed,
                        ),
                        SagaUi(
                            id = "2",
                            name = "Saga 2",
                            author = "Author of saga 2",
                            books = Books(),
                        ),
                    ),
                ),
                isLoading = false,
                query = "",
            ),
            LibraryUiState.Success(
                books = seed,
                sagas = SagasUi(
                    sagas = listOf(
                        SagaUi(
                            id = "1",
                            name = "Saga 1",
                            author = "Author of saga 1",
                            books = Books(seed.books.map { it.copy(state = BookState.PENDING) }),
                        ),
                        SagaUi(
                            id = "2",
                            name = "Saga 2",
                            author = "Author of saga 2",
                            books = seed,
                        ),
                    ),
                ),
                isLoading = false,
                query = "",
            ),
            LibraryUiState.Success(
                books = seed,
                sagas = SagasUi(
                    sagas = listOf(
                        SagaUi(
                            id = "1",
                            name = "Saga 1",
                            author = "Author of saga 1",
                            books = Books(seed.books.map { it.copy(state = BookState.READ) }),
                        ),
                        SagaUi(
                            id = "2",
                            name = "Saga 2",
                            author = "Author of saga 2",
                            books = seed,
                        ),
                    ),
                ),
                isLoading = false,
                query = "",
            ),
            LibraryUiState.Success(
                books = Books(
                    listOf(
                        Book("1").copy(
                            title = "Pending book",
                            authors = listOf("Author"),
                            rating = 5.0,
                            state = BookState.PENDING,
                        ),
                        Book("2").copy(
                            title = "Read book",
                            state = BookState.READ,
                        ),
                    ),
                ),
                sagas = SagasUi(),
                isLoading = false,
                query = "text",
            ),
            LibraryUiState.Success(
                books = Books(
                    listOf(
                        Book("1").copy(
                            title = "Reading book",
                            authors = listOf("Author"),
                            rating = 5.0,
                            state = BookState.READING,
                        ),
                        Book("2").copy(
                            title = "Read book",
                            state = BookState.READ,
                        ),
                    ),
                ),
                sagas = SagasUi(),
                isLoading = false,
                query = "text",
            ),
            LibraryUiState.Success(
                books = Books(
                    listOf(
                        Book("1").copy(
                            title = "Reading book",
                            authors = listOf("Author"),
                            rating = 5.0,
                            state = BookState.READING,
                        ),
                        Book("2").copy(
                            title = "Pending book",
                            state = BookState.PENDING,
                        ),
                    ),
                ),
                sagas = SagasUi(),
                isLoading = false,
                query = "text",
            ),
            LibraryUiState.Empty(query = "", isLoading = false),
            LibraryUiState.Empty(query = "text", isLoading = true),
        )
}