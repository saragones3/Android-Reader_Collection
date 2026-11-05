/*
 * Copyright (c) 2025 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 12/1/2025
 */

package aragones.sergio.readercollection.presentation.library

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardType
import aragones.sergio.readercollection.presentation.components.InformationAlertDialog
import aragones.sergio.readercollection.presentation.components.LaunchedEffectOnce
import aragones.sergio.readercollection.presentation.components.SortingPickerAlertDialog
import aragones.sergio.readercollection.presentation.components.TextFieldAlertDialog
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionApp
import com.aragones.sergio.util.extensions.isNotBlank
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.new_saga

@Composable
fun LibraryView(
    onBookClick: (String) -> Unit,
    onShowAll: (String, String?, Boolean, String) -> Unit,
    onAddBook: () -> Unit,
    onSagaClick: (String) -> Unit,
    viewModel: LibraryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val sortingPickerState by viewModel.sortingPickerState.collectAsState()
    val error by viewModel.libraryError.collectAsState()
    val sagaNameDialogMessageId by viewModel.sagaNameDialogMessageId.collectAsState()

    ReaderCollectionApp(navigationBarColor = MaterialTheme.colorScheme.primary) {
        LibraryScreen(
            state = state,
            onSortClick = {
                viewModel.showSortingPickerState()
            },
            onSearch = {
                viewModel.searchBooks(it)
            },
            onBookClick = onBookClick,
            onShowAll = { bookState ->
                onShowAll(
                    bookState,
                    sortingPickerState.sortParam,
                    sortingPickerState.isSortDescending,
                    state.query,
                )
            },
            onSwitchToLeft = { fromIndex ->
                viewModel.switchBooksPriority(fromIndex, fromIndex - 1)
            },
            onSwitchToRight = { fromIndex ->
                viewModel.switchBooksPriority(fromIndex, fromIndex + 1)
            },
            onBookStateChange = viewModel::setBook,
            onAddBook = onAddBook,
            onSagaClick = onSagaClick,
            onCreateSagaClick = {
                viewModel.showSagaNameDialog(Res.string.new_saga)
            },
        )

        TextFieldAlertDialog(
            titleTextId = sagaNameDialogMessageId,
            type = KeyboardType.Text,
            onCancel = {
                viewModel.closeDialogs()
            },
            onAccept = { name ->
                viewModel.closeDialogs()
                if (name.isNotBlank()) viewModel.createSaga(name.trim())
            },
        )

        SortingPickerAlertDialog(
            state = sortingPickerState,
            onCancel = {
                viewModel.updatePickerState(
                    sortingPickerState.sortParam,
                    sortingPickerState.isSortDescending,
                )
            },
            onAccept = { newSortParam, newIsSortDescending ->
                viewModel.updatePickerState(newSortParam, newIsSortDescending)
            },
        )

        val text = if (error != null) {
            val errorText = StringBuilder()
            if (requireNotNull(error).error.isNotEmpty()) {
                errorText.append(requireNotNull(error).error)
            } else {
                errorText.append(stringResource(requireNotNull(error).errorKey))
            }
            errorText.toString()
        } else {
            ""
        }
        InformationAlertDialog(show = text.isNotEmpty(), text = text) {
            viewModel.closeDialogs()
        }
    }

    LaunchedEffectOnce {
        viewModel.fetchBooks()
    }
}