/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 5/11/2026
 */

package aragones.sergio.readercollection.presentation.sagadetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import aragones.sergio.readercollection.presentation.components.ConfirmationAlertDialog
import aragones.sergio.readercollection.presentation.components.CustomCard
import aragones.sergio.readercollection.presentation.components.InformationAlertDialog
import aragones.sergio.readercollection.presentation.components.LaunchedEffectOnce
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionApp
import aragones.sergio.readercollection.presentation.theme.labelSmallEmphasized
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import reader_collection.app.generated.resources.Res
import reader_collection.app.generated.resources.book_saga_remove_confirmation
import reader_collection.app.generated.resources.books_will_not_be_deleted_alert
import reader_collection.app.generated.resources.delete_saga_name
import reader_collection.app.generated.resources.saga_remove_confirmation

@Composable
fun SagaDetailView(
    onBack: () -> Unit,
    onBookClick: (String) -> Unit,
    onAddBookClick: (String) -> Unit,
    viewModel: SagaDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val confirmationMessageId by viewModel.confirmationDialogMessageId.collectAsState()
    val error by viewModel.sagaDetailError.collectAsState()
    val isSagaDeleted by viewModel.isSagaDeleted.collectAsState()

    ReaderCollectionApp {
        SagaDetailScreen(
            state = state,
            onBack = onBack,
            onDelete = {
                viewModel.showConfirmationDialog(Res.string.saga_remove_confirmation, "")
            },
            onEdit = viewModel::enableEdition,
            onCancelEdit = viewModel::cancelEdition,
            onSaveEdit = viewModel::saveSaga,
            onNameChanged = viewModel::setSagaName,
            onBookClick = onBookClick,
            onSwapPositions = viewModel::onSwapPositions,
            onRemoveBook = { bookId ->
                viewModel.showConfirmationDialog(Res.string.book_saga_remove_confirmation, bookId)
            },
            onAddBookClick = onAddBookClick,
        )

        ConfirmationAlertDialog(
            textId = confirmationMessageId?.first,
            onCancel = {
                viewModel.closeDialogs()
            },
            onAccept = {
                when (confirmationMessageId?.first) {
                    Res.string.saga_remove_confirmation -> {
                        viewModel.deleteSaga()
                    }
                    Res.string.book_saga_remove_confirmation -> {
                        confirmationMessageId?.second?.let { viewModel.removeBookFromSaga(it) }
                    }
                    null -> {
                        /*no-op*/
                    }
                }
                viewModel.closeDialogs()
            },
            title = stringResource(Res.string.delete_saga_name, state.saga.name)
                .takeIf { confirmationMessageId?.first == Res.string.saga_remove_confirmation },
            bottomContent = {
                if (state.saga.books.books
                        .isNotEmpty() &&
                    confirmationMessageId?.first == Res.string.saga_remove_confirmation
                ) {
                    CustomCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                painter = rememberVectorPainter(Icons.Default.Bookmark),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(Res.string.books_will_not_be_deleted_alert),
                                style = MaterialTheme.typography.labelSmallEmphasized,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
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

    LaunchedEffect(isSagaDeleted) {
        if (isSagaDeleted) {
            onBack()
        }
    }

    LaunchedEffectOnce {
        viewModel.onCreate()
    }
}
