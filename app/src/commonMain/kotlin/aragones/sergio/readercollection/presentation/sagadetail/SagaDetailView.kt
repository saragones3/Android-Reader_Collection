/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 5/11/2026
 */

package aragones.sergio.readercollection.presentation.sagadetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import aragones.sergio.readercollection.presentation.components.LaunchedEffectOnce
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionApp
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SagaDetailView(
    onBack: () -> Unit,
    onBookClick: (String) -> Unit,
    onAddBookClick: (String) -> Unit,
    viewModel: SagaDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    ReaderCollectionApp {
        SagaDetailScreen(
            state = state,
            onBack = onBack,
            onDelete = {},
            onEdit = viewModel::enableEdition,
            onCancelEdit = viewModel::cancelEdition,
            onSaveEdit = {},
            onNameChanged = viewModel::setSagaName,
            onBookClick = onBookClick,
            onSwapPositions = { _, _ -> },
            onRemoveBook = {},
            onAddBookClick = onAddBookClick,
        )
    }

    LaunchedEffectOnce {
        viewModel.onCreate()
    }
}
