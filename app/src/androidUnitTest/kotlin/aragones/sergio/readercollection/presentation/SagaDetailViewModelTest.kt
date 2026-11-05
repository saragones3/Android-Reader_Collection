/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 5/11/2026
 */

@file:Suppress("ktlint:standard:max-line-length")

package aragones.sergio.readercollection.presentation

import androidx.lifecycle.SavedStateHandle
import aragones.sergio.readercollection.data.SagasRepositoryImpl
import aragones.sergio.readercollection.data.local.BooksLocalDataSource
import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.remote.SagasRemoteDataSource
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.presentation.sagadetail.SagaDetailViewModel
import aragones.sergio.readercollection.presentation.utils.MainDispatcherRule
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SagaDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testSagaId = "sagaId"
    private val savedStateHandle: SavedStateHandle = SavedStateHandle().apply {
        this["sagaId"] = testSagaId
    }
    private val booksFlow = MutableSharedFlow<List<Book>>(replay = Int.MAX_VALUE)
    private val booksLocalDataSource: BooksLocalDataSource = mockk {
        every { retrieveRemoteConfigValues() } just Runs
        every { getBooksBySaga(testSagaId) } returns booksFlow
    }
    private val sagaFlow = MutableSharedFlow<Saga?>(replay = Int.MAX_VALUE)
    private val sagasLocalDataSource: SagasLocalDataSource = mockk {
        every { getSaga(testSagaId) } returns sagaFlow
    }
    private val sagasRemoteDataSource: SagasRemoteDataSource = mockk()
    private val viewModel = SagaDetailViewModel(
        state = savedStateHandle,
        sagasRepository = SagasRepositoryImpl(
            booksLocalDataSource,
            sagasLocalDataSource,
            sagasRemoteDataSource,
            mainDispatcherRule.testDispatcher,
        ),
    )
}
