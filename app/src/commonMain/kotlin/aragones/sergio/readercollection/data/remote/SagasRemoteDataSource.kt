/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/9/2026
 */

package aragones.sergio.readercollection.data.remote

import aragones.sergio.readercollection.data.remote.model.SagaResponse
import kotlinx.coroutines.flow.first

class SagasRemoteDataSource(
    private val firebaseProvider: FirebaseProvider,
) {
    suspend fun getSagas(uuid: String): Result<List<SagaResponse>> = runCatching {
        firebaseProvider.getSagas(uuid).first().mapNotNull { it.second.toSaga(it.first) }
    }

    suspend fun syncSagas(
        uuid: String,
        sagasToSave: List<SagaResponse>,
        sagasToRemove: List<SagaResponse>,
    ): Result<Unit> = runCatching {
        firebaseProvider.syncSagas(uuid, sagasToSave, sagasToRemove)
    }
}
