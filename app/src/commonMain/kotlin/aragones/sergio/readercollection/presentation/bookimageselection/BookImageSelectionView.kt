/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 17/9/2026
 */

package aragones.sergio.readercollection.presentation.bookimageselection

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import aragones.sergio.readercollection.presentation.components.LaunchedEffectOnce
import aragones.sergio.readercollection.presentation.theme.ReaderCollectionApp
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BookImageSelectionView(
    onBack: () -> Unit,
    onSaveCover: (String) -> Unit,
    viewModel: BookImageSelectionViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    ReaderCollectionApp {
        BookImageSelectionScreen(
            state = state,
            onBack = onBack,
            onManualUrlChange = viewModel::setManualUrlInput,
            onSearch = viewModel::searchImages,
            onShowMore = viewModel::showMoreResults,
            onSelectImage = viewModel::selectImageUrl,
            onSaveCover = onSaveCover,
        )
    }

    LaunchedEffectOnce {
        viewModel.onCreate()
    }
}
