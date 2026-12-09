/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 9/12/2026
 */

package aragones.sergio.readercollection.presentation

import androidx.lifecycle.SavedStateHandle
import aragones.sergio.readercollection.presentation.addbooktosaga.AddBookToSagaViewModel
import aragones.sergio.readercollection.presentation.utils.MainDispatcherRule
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AddBookToSagaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testSagaId = "sagaId"
    private val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
        this["sagaId"] = testSagaId
    }

    private val viewModel = AddBookToSagaViewModel(
        savedStateHandle,
    )
}
