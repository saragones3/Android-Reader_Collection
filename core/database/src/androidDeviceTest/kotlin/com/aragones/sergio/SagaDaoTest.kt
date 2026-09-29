/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 28/9/2026
 */

package com.aragones.sergio

import android.database.Cursor
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SmallTest
import com.aragones.sergio.model.Saga
import javax.inject.Named
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SmallTest
class SagaDaoTest {

    private lateinit var database: ReaderCollectionDatabase
    private lateinit var databaseHelper: SupportSQLiteOpenHelper
    private lateinit var sagaDao: SagaDao

    private val saga = Saga(
        id = "id",
        name = "name",
    )

    @BeforeTest
    fun setup() {
        database = Room
            .inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                ReaderCollectionDatabase::class.java,
            ).allowMainThreadQueries()
            .build()
        databaseHelper = database.openHelper

        sagaDao = database.sagaDao()
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Named(
        """
        GIVEN one saga
        WHEN insertSagas is invoked
        THEN one saga is inserted
    """,
    )
    @Test
    fun testInsertOneSaga() = runTest {
        sagaDao.insertSagas(listOf(saga))

        val fetchedSaga = getFromDatabase(listOf(saga.id))?.firstOrNull()
        assertEquals(saga, fetchedSaga)
    }

    @Named(
        """
        GIVEN multiple sagas
        WHEN insertSagas is invoked
        THEN multiple sagas are inserted
    """,
    )
    @Test
    fun testInsertMultipleSagas() = runTest {
        val saga1 = saga.copy(id = "1")
        val saga2 = saga.copy(id = "2")

        sagaDao.insertSagas(listOf(saga1, saga2))

        val sagas = getFromDatabase(listOf(saga1.id, saga2.id))
        assertEquals(listOf(saga1, saga2), sagas)
    }

    @Named(
        """
        GIVEN saga saved
        WHEN updateSagas is invoked
        THEN saga is updated
    """,
    )
    @Test
    fun testUpdateExistentSaga() = runTest {
        insertInDatabase(listOf(saga))

        val updatedSaga = saga.copy(name = "updated_name")
        sagaDao.updateSagas(listOf(updatedSaga))

        val fetchedSaga = getFromDatabase(listOf(updatedSaga.id))?.firstOrNull()
        assertEquals(updatedSaga, fetchedSaga)
    }

    @Named(
        """
        GIVEN no saga saved
        WHEN updateSagas is invoked
        THEN nothing
    """,
    )
    @Test
    fun testUpdateNonExistentSaga() = runTest {
        val updatedSaga = saga.copy(name = "updated_name")
        sagaDao.updateSagas(listOf(updatedSaga))

        val fetchedSaga = getFromDatabase(listOf(updatedSaga.id))?.firstOrNull()
        assertEquals(null, fetchedSaga)
    }

    @Named(
        """
        GIVEN saga saved
        WHEN deleteSagas is invoked
        THEN saga is deleted
    """,
    )
    @Test
    fun testDeleteExistentSaga() = runTest {
        insertInDatabase(listOf(saga))

        sagaDao.deleteSagas(listOf(saga))

        val fetchedSaga = getFromDatabase(listOf(saga.id))?.firstOrNull()
        assertEquals(null, fetchedSaga)
    }

    @Named(
        """
        GIVEN saga saved
        WHEN deleteSagas is invoked
        THEN nothing
    """,
    )
    @Test
    fun testDeleteNonExistentSaga() = runTest {
        sagaDao.deleteSagas(listOf(saga))

        val fetchedSaga = getFromDatabase(listOf(saga.id))?.firstOrNull()
        assertEquals(null, fetchedSaga)
    }

    @Named(
        """
        GIVEN multiple sagas saved
        WHEN getAllSagas is invoked
        THEN return multiple sagas
    """,
    )
    @Test
    fun testGetMultipleSagas() = runTest {
        val saga1 = saga.copy(id = "1")
        val saga2 = saga.copy(id = "2")
        insertInDatabase(listOf(saga1, saga2))

        val sagas = sagaDao.getAllSagas().first()

        assertEquals(listOf(saga1, saga2), sagas)
    }

    @Named(
        """
        GIVEN no sagas saved
        WHEN getAllSagas is invoked
        THEN return none
    """,
    )
    @Test
    fun testGetNoSagas() = runTest {
        val sagas = sagaDao.getAllSagas().first()

        assertEquals(listOf<Saga>(), sagas)
    }

    @Named(
        """
        GIVEN existent saga saved
        WHEN getSaga is invoked
        THEN return saga
    """,
    )
    @Test
    fun testGetSaga() = runTest {
        insertInDatabase(listOf(saga))

        val fetchedSaga = sagaDao.getSaga(saga.id).firstOrNull()

        assertEquals(saga, fetchedSaga)
    }

    @Named(
        """
        GIVEN no saga saved
        WHEN getSaga is invoked
        THEN return none
    """,
    )
    @Test
    fun testGetNoSaga() = runTest {
        insertInDatabase(listOf(saga))

        val fetchedSaga = sagaDao.getSaga("another_id").firstOrNull()

        assertEquals(null, fetchedSaga)
    }

    private fun insertInDatabase(sagas: List<Saga>) {
        sagas.forEach {
            databaseHelper.writableDatabase.execSQL(
                """
                INSERT INTO saga (id, name) 
                VALUES (?, ?)
                """.trimIndent(),
                it.toSql(),
            )
        }
    }

    private fun getFromDatabase(ids: List<String>): List<Saga>? {
        val placeholders = ids.joinToString(separator = ",") { "?" }
        val cursor = databaseHelper.readableDatabase.query(
            "SELECT * FROM saga WHERE id IN ($placeholders)",
            ids.toTypedArray(),
        )
        val sagas = mutableListOf<Saga>()
        cursor.use {
            while (it.moveToNext()) {
                sagas.add(fromSql(it))
            }
        }
        return sagas.ifEmpty { null }
    }

    private fun fromSql(cursor: Cursor): Saga = Saga(
        id = cursor.getString(0),
        name = cursor.getString(1),
    )

    private fun Saga.toSql(): Array<out Any?> = arrayOf<Any?>(
        id,
        name,
    )
}
