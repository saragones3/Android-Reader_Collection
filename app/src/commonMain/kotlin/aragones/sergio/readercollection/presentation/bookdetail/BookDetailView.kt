/*
 * Copyright (c) 2025 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 17/2/2025
 */

package aragones.sergio.readercollection.presentation.bookdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import aragones.sergio.readercollection.presentation.components.ConfirmationAlertDialog
import aragones.sergio.readercollection.presentation.components.InformationAlertDialog
import aragones.sergio.readercollection.presentation.components.LaunchedEffectOnce
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionApp
import aragones.sergio.readercollection.presentation.theme.Tide
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.book_remove_confirmation

@Composable
fun BookDetailView(
    onBack: () -> Unit,
    onGoToImageSelection: (String) -> Unit,
    imageUrlFlow: StateFlow<String?>,
    onClearImageUrl: () -> Unit,
    viewModel: BookDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val confirmationMessageId by viewModel.confirmationDialogMessageId.collectAsState()
    val infoDialogMessageId by viewModel.infoDialogMessageId.collectAsState()
    val error by viewModel.bookDetailError.collectAsState()
    val newImageUrl by imageUrlFlow.collectAsState()

    ReaderCollectionApp(statusBarColor = Tide) {
        BookDetailScreen(
            state = state,
            onBack = onBack,
            onEdit = {
                viewModel.enableEdition()
            },
            onRemove = {
                viewModel.showConfirmationDialog(Res.string.book_remove_confirmation)
            },
            onCancel = {
                viewModel.disableEdition()
            },
            onSave = {
                if (state.isAlreadySaved) {
                    viewModel.setBook(it)
                } else {
                    viewModel.createBook(it)
                }
            },
            onChangeData = viewModel::changeData,
            onGoToImageSelection = onGoToImageSelection,
        )

        ConfirmationAlertDialog(
            textId = confirmationMessageId,
            onCancel = {
                viewModel.closeDialogs()
            },
            onAccept = {
                viewModel.closeDialogs()
                viewModel.deleteBook()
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
        } else if (infoDialogMessageId != null) {
            stringResource(requireNotNull(infoDialogMessageId))
        } else {
            ""
        }
        InformationAlertDialog(show = text.isNotEmpty(), text = text) {
            viewModel.closeDialogs()
            if (error != null) onBack()
        }
    }

    LaunchedEffectOnce {
        viewModel.onCreate()
    }

    LaunchedEffect(newImageUrl) {
        newImageUrl?.let {
            viewModel.setBookImage(it)
            onClearImageUrl()
        }
    }
}