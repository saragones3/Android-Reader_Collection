/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 4/11/2026
 */

@file:Suppress("ktlint:standard:max-line-length", "UnusedFlow")

package aragones.sergio.readercollection.data.remote

import aragones.sergio.readercollection.data.remote.model.SagaResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class SagasRemoteDataSourceTest {

    private val firebaseProvider: FirebaseProvider = mockk()
    private val dataSource = SagasRemoteDataSource(firebaseProvider)

    @Test
    fun `GIVEN success response WHEN getSagas THEN return list of sagas`() = runTest {
        val uuid = "user123"
        val firebaseSagas = listOf(
            "saga1" to mapOf<String, Any?>("name" to "Saga One"),
            "saga2" to mapOf<String, Any?>("name" to "Saga Two"),
        )
        val expectedSagas = listOf(
            SagaResponse("saga1", "Saga One"),
            SagaResponse("saga2", "Saga Two"),
        )
        every { firebaseProvider.getSagas(uuid) } returns flowOf(firebaseSagas)

        val result = dataSource.getSagas(uuid)

        assertTrue(result.isSuccess)
        assertEquals(expectedSagas, result.getOrNull())
        verify { firebaseProvider.getSagas(uuid) }
        confirmVerified(firebaseProvider)
    }

    @Test
    fun `GIVEN empty response WHEN getSagas THEN return empty list`() = runTest {
        val uuid = "user123"
        every { firebaseProvider.getSagas(uuid) } returns flowOf(emptyList())

        val result = dataSource.getSagas(uuid)

        assertTrue(result.isSuccess)
        assertEquals(emptyList(), result.getOrNull())
        verify { firebaseProvider.getSagas(uuid) }
        confirmVerified(firebaseProvider)
    }

    @Test
    fun `GIVEN response with invalid or empty maps WHEN getSagas THEN return filtered list of sagas`() =
        runTest {
            val uuid = "user123"
            val firebaseSagas = listOf(
                "saga1" to mapOf<String, Any?>("name" to "Saga One"),
                "saga2" to emptyMap(),
            )
            val expectedSagas = listOf(
                SagaResponse("saga1", "Saga One"),
            )
            every { firebaseProvider.getSagas(uuid) } returns flowOf(firebaseSagas)

            val result = dataSource.getSagas(uuid)

            assertTrue(result.isSuccess)
            assertEquals(expectedSagas, result.getOrNull())
            verify { firebaseProvider.getSagas(uuid) }
            confirmVerified(firebaseProvider)
        }

    @Test
    fun `GIVEN error from firebaseProvider WHEN getSagas THEN return failure result`() = runTest {
        val uuid = "user123"
        val exception = Exception("Firebase error")
        every { firebaseProvider.getSagas(uuid) } returns flow { throw exception }

        val result = dataSource.getSagas(uuid)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        verify { firebaseProvider.getSagas(uuid) }
        confirmVerified(firebaseProvider)
    }

    @Test
    fun `GIVEN success response WHEN syncSagas THEN return success result`() = runTest {
        val uuid = "user123"
        val sagasToSave = listOf(SagaResponse("1", "Saga 1"))
        val sagasToRemove = listOf(SagaResponse("2", "Saga 2"))
        coEvery { firebaseProvider.syncSagas(uuid, sagasToSave, sagasToRemove) } returns Unit

        val result = dataSource.syncSagas(uuid, sagasToSave, sagasToRemove)

        assertTrue(result.isSuccess)
        assertEquals(Unit, result.getOrNull())
        coVerify { firebaseProvider.syncSagas(uuid, sagasToSave, sagasToRemove) }
        confirmVerified(firebaseProvider)
    }

    @Test
    fun `GIVEN error from firebaseProvider WHEN syncSagas THEN return failure result`() = runTest {
        val uuid = "user123"
        val sagasToSave = listOf(SagaResponse("1", "Saga 1"))
        val sagasToRemove = listOf(SagaResponse("2", "Saga 2"))
        val exception = Exception("Sync error")
        coEvery { firebaseProvider.syncSagas(uuid, sagasToSave, sagasToRemove) } throws exception

        val result = dataSource.syncSagas(uuid, sagasToSave, sagasToRemove)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        coVerify { firebaseProvider.syncSagas(uuid, sagasToSave, sagasToRemove) }
        confirmVerified(firebaseProvider)
    }
}
