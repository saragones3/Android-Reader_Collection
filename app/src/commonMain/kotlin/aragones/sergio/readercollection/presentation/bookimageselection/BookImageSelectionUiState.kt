/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 17/9/2026
 */

package aragones.sergio.readercollection.presentation.bookimageselection

data class BookImageSelectionUiState(
    val selectedImageUrl: String? = null,
    val manualUrlInput: String? = null,
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<String> = emptyList(),
    val visibleResultsCount: Int = 4,
)
