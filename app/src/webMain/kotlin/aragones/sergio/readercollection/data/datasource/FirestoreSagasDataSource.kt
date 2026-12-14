/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 14/12/2026
 */

package aragones.sergio.readercollection.data.datasource

import aragones.sergio.readercollection.data.local.SagasLocalDataSource
import aragones.sergio.readercollection.data.local.SharedPreferencesHandler
import aragones.sergio.readercollection.data.remote.FirebaseProvider
import aragones.sergio.readercollection.data.remote.toSaga
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.domain.toDomain
import aragones.sergio.readercollection.domain.toRemoteData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class FirestoreSagasDataSource(
    private val firebaseProvider: FirebaseProvider,
    private val preferences: SharedPreferencesHandler,
) : SagasLocalDataSource {

    override fun getAllSagas(): Flow<List<Saga>> {
        val uuid = preferences.credentials.uuid
        return if (uuid.isNotEmpty()) {
            firebaseProvider.getSagas(uuid).map { sagas ->
                sagas.mapNotNull { (id, sagaMap) -> sagaMap.toSaga(id)?.toDomain() }
            }
        } else {
            flowOf(emptyList())
        }
    }

    override fun getSaga(id: String): Flow<Saga?> = getAllSagas().map { sagas ->
        sagas.firstOrNull { it.id == id }
    }

    override suspend fun insertSagas(sagas: List<Saga>) {
        try {
            val uuid = preferences.credentials.uuid
            if (uuid.isNotEmpty()) {
                firebaseProvider.syncSagas(uuid, sagas.map { it.toRemoteData() }, emptyList())
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun updateSagas(sagas: List<Saga>) {
        try {
            val uuid = preferences.credentials.uuid
            if (uuid.isNotEmpty()) {
                firebaseProvider.syncSagas(uuid, sagas.map { it.toRemoteData() }, emptyList())
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun deleteSagas(sagas: List<Saga>) {
        try {
            val uuid = preferences.credentials.uuid
            if (uuid.isNotEmpty()) {
                firebaseProvider.syncSagas(uuid, emptyList(), sagas.map { it.toRemoteData() })
            }
        } catch (e: Exception) {
            throw e
        }
    }
}
