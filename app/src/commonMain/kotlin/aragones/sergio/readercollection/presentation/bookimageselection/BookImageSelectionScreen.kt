/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 17/9/2026
 */

package aragones.sergio.readercollection.presentation.bookimageselection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import aragones.sergio.readercollection.isAndroid
import aragones.sergio.readercollection.isiOS
import aragones.sergio.readercollection.presentation.components.CustomPreviewLightDarkLong
import aragones.sergio.readercollection.presentation.components.CustomToolbar
import aragones.sergio.readercollection.presentation.components.ImageWithLoading
import aragones.sergio.readercollection.presentation.components.MainActionButton
import aragones.sergio.readercollection.presentation.components.SearchBar
import aragones.sergio.readercollection.presentation.components.SecondaryOutlinedButton
import aragones.sergio.readercollection.presentation.components.SecondaryTextButton
import aragones.sergio.readercollection.presentation.components.withDescription
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionTheme
import aragones.sergio.readercollection.presentation.theme.labelSmallEmphasized
import aragones.sergio.readercollection.presentation.theme.titleMediumEmphasized
import com.aragones.sergio.util.extensions.isNotBlank
import org.jetbrains.compose.resources.stringResource
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.add_title
import reader_collection.app.generated.resources.add_valid_url
import reader_collection.app.generated.resources.available_covers
import reader_collection.app.generated.resources.change_cover
import reader_collection.app.generated.resources.cover_url_placeholder
import reader_collection.app.generated.resources.ic_default_book_cover_blue
import reader_collection.app.generated.resources.or_else
import reader_collection.app.generated.resources.paste
import reader_collection.app.generated.resources.save_cover
import reader_collection.app.generated.resources.search_and_select_cover
import reader_collection.app.generated.resources.show_more

@Composable
fun BookImageSelectionScreen(
    state: BookImageSelectionUiState,
    onBack: () -> Unit,
    onManualUrlChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onShowMore: () -> Unit,
    onSelectImage: (String?) -> Unit,
    onSaveCover: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        CustomToolbar(
            title = stringResource(Res.string.change_cover),
            onBack = onBack,
        )
        BookImageSelecionContent(
            state = state,
            onSearch = onSearch,
            onShowMore = onShowMore,
            onSelectImage = onSelectImage,
            onManualUrlChange = onManualUrlChange,
            modifier = Modifier.weight(1f).padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(8.dp))
        MainActionButton(
            text = stringResource(Res.string.save_cover),
            onClick = {
                state.selectedImageUrl?.let { onSaveCover(it) }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            enabled = state.selectedImageUrl != null,
        )
    }
}

@Composable
private fun BookImageSelecionContent(
    state: BookImageSelectionUiState,
    onSearch: (String) -> Unit,
    onShowMore: () -> Unit,
    onSelectImage: (String?) -> Unit,
    onManualUrlChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            ManualContent(
                url = state.manualUrlInput ?: "",
                isSelected = state.selectedImageUrl == state.manualUrlInput,
                onManualUrlChange = onManualUrlChange,
            )
        }
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                    text = stringResource(Res.string.or_else).uppercase(),
                    style = MaterialTheme.typography.labelSmallEmphasized,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
        }

        item(span = { GridItemSpan(2) }) {
            SearchContent(
                searchQuery = state.searchQuery,
                onSearch = onSearch,
            )
        }
        if (!state.isSearching) {
            item(span = { GridItemSpan(2) }) {
                Text(
                    text = stringResource(Res.string.available_covers, state.searchResults.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        SearchResults(
            isSearching = state.isSearching,
            searchResults = state.searchResults,
            visibleResultsCount = state.visibleResultsCount,
            selectedImageUrl = state.selectedImageUrl,
            onSelectImage = onSelectImage,
            onShowMore = onShowMore,
        )
    }
}

@Composable
private fun ManualContent(
    url: String,
    isSelected: Boolean,
    onManualUrlChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboardManager = LocalClipboardManager.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.add_valid_url),
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = url,
            onValueChange = onManualUrlChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = stringResource(Res.string.cover_url_placeholder),
                    color = MaterialTheme.colorScheme.tertiary,
                )
            },
            trailingIcon = {
                if (isAndroid() || isiOS()) {
                    SecondaryTextButton(
                        text = stringResource(Res.string.paste),
                        onClick = {
                            clipboardManager.getText()?.let { onManualUrlChange(it.text) }
                        },
                        painter = rememberVectorPainter(Icons.Default.ContentPaste)
                            .withDescription(null),
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.tertiary,
            ),
            shape = MaterialTheme.shapes.medium,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        )
        if (url.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            SelectableContent(
                isSelected = isSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
            ) {
                ImageWithLoading(
                    imageUrl = url,
                    placeholder = Res.drawable.ic_default_book_cover_blue,
                    modifier = Modifier.fillMaxSize(),
                    imagePadding = 48.dp,
                )
            }
        }
    }
}

@Composable
private fun SearchContent(
    searchQuery: String,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.search_and_select_cover),
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SearchBar(
                text = searchQuery,
                onSearch = {
                    if (it.isNotBlank()) {
                        onSearch(it)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                inputHintText = stringResource(Res.string.add_title),
                requestFocusByDefault = false,
            )
        }
    }
}

private fun LazyGridScope.SearchResults(
    isSearching: Boolean,
    searchResults: List<String>,
    visibleResultsCount: Int,
    selectedImageUrl: String?,
    onSelectImage: (String?) -> Unit,
    onShowMore: () -> Unit,
) {
    if (isSearching) {
        item(span = { GridItemSpan(2) }) {
            Box(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
    } else {
        val visibleResults = searchResults.take(visibleResultsCount)
        items(visibleResults) { imageUrl ->
            val isSelected = selectedImageUrl == imageUrl
            SelectableContent(
                isSelected = isSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable {
                        onSelectImage(if (isSelected) null else imageUrl)
                    },
            ) {
                ImageWithLoading(
                    imageUrl = imageUrl,
                    placeholder = Res.drawable.ic_default_book_cover_blue,
                    modifier = Modifier.fillMaxSize(),
                    shape = MaterialTheme.shapes.medium,
                    imagePadding = 24.dp,
                )
            }
        }

        if (searchResults.size > visibleResultsCount) {
            item(span = { GridItemSpan(2) }) {
                SecondaryOutlinedButton(
                    text = stringResource(Res.string.show_more),
                    onClick = onShowMore,
                    painter = rememberVectorPainter(Icons.Default.AddCircleOutline)
                        .withDescription(null),
                )
            }
        }
    }
}

@Composable
private fun SelectableContent(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.run {
            if (isSelected) {
                border(
                    width = 3.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.medium,
                )
            } else {
                this
            }
        },
    ) {
        content()
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = MaterialTheme.shapes.extraSmall,
                    ),
            )
        }
    }
}

class BookImageSelectionScreenPreviewParameterProvider :
    PreviewParameterProvider<BookImageSelectionUiState> {

    override val values: Sequence<BookImageSelectionUiState> = sequenceOf(
        BookImageSelectionUiState(
            searchQuery = "Book title",
            searchResults = listOf(
                "https://covers.openlibrary.org/b/id/1-L.jpg",
                "https://covers.openlibrary.org/b/id/2-L.jpg",
                "https://covers.openlibrary.org/b/id/3-L.jpg",
                "https://covers.openlibrary.org/b/id/4-L.jpg",
                "https://covers.openlibrary.org/b/id/5-L.jpg",
            ),
            selectedImageUrl = "https://covers.openlibrary.org/b/id/2-L.jpg",
        ),
        BookImageSelectionUiState(
            manualUrlInput = "https://covers.openlibrary.org/b/id/imageId-L.jpg",
        ),
    )
}

@CustomPreviewLightDarkLong
@Composable
private fun BookImageSelectionScreenPreview(
    @PreviewParameter(BookImageSelectionScreenPreviewParameterProvider::class) state:
    BookImageSelectionUiState,
) {
    ReaderCollectionTheme {
        BookImageSelectionScreen(
            state = state,
            onBack = {},
            onManualUrlChange = {},
            onSearch = {},
            onShowMore = {},
            onSelectImage = {},
            onSaveCover = {},
        )
    }
}
