/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 9/12/2026
 */

package aragones.sergio.readercollection.presentation.addbooktosaga

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import aragones.sergio.readercollection.presentation.components.InformationAlertDialog
import aragones.sergio.readercollection.presentation.components.LaunchedEffectOnce
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionApp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddBookToSagaView(onBack: () -> Unit, viewModel: AddBookToSagaViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    val error by viewModel.addBookError.collectAsState()
    val isBookAdded by viewModel.isBookAdded.collectAsState()

    ReaderCollectionApp {
        AddBookToSagaScreen(
            state = state,
            onBack = onBack,
            onSearch = viewModel::searchBooks,
            onSelectBook = viewModel::selectBook,
            onPositionChanged = viewModel::setPosition,
            onConfirm = viewModel::addBookToSaga,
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

    LaunchedEffect(isBookAdded) {
        if (isBookAdded) {
            onBack()
        }
    }

    LaunchedEffectOnce {
        viewModel.onCreate()
    }
}
