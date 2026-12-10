/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 9/12/2026
 */

package aragones.sergio.readercollection.presentation.addbooktosaga

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import aragones.sergio.readercollection.presentation.components.LaunchedEffectOnce
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionApp
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddBookToSagaView(onBack: () -> Unit, viewModel: AddBookToSagaViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()

    ReaderCollectionApp {
        AddBookToSagaScreen(
            state = state,
            onBack = onBack,
            onSearch = viewModel::searchBooks,
            onSelectBook = viewModel::selectBook,
            onPositionChanged = viewModel::setPosition,
            onConfirm = {},
        )
    }

    LaunchedEffectOnce {
        viewModel.onCreate()
    }
}
