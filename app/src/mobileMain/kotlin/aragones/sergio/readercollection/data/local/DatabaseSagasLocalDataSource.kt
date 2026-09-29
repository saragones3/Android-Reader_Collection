/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/9/2026
 */

package aragones.sergio.readercollection.data.local

import aragones.sergio.readercollection.domain.model.Saga
import com.aragones.sergio.SagasLocalDataSource as RoomSagasLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DatabaseSagasLocalDataSource(
    private val sagasLocalDataSource: RoomSagasLocalDataSource,
) : SagasLocalDataSource {

    //region Public methods
    override fun getAllSagas(): Flow<List<Saga>> = sagasLocalDataSource.getAllSagas().map { sagas ->
        sagas.map { it.toDomain() }
    }

    override fun getSaga(id: String): Flow<Saga?> = sagasLocalDataSource.getSaga(id).map {
        it?.toDomain()
    }

    override suspend fun insertSagas(sagas: List<Saga>) = sagasLocalDataSource.insertSagas(
        sagas.map { it.toLocalData() },
    )

    override suspend fun updateSagas(sagas: List<Saga>) = sagasLocalDataSource.updateSagas(
        sagas.map { it.toLocalData() },
    )

    override suspend fun deleteSagas(sagas: List<Saga>) = sagasLocalDataSource.deleteSagas(
        sagas.map { it.toLocalData() },
    )
    //endregion
}
