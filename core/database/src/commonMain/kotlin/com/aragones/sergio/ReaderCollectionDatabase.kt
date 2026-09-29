/*
 * Copyright (c) 2024 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/3/2024
 */

package com.aragones.sergio

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import com.aragones.sergio.converters.ListConverter
import com.aragones.sergio.model.Book
import com.aragones.sergio.model.Saga

@Database(
    entities = [
        Book::class,
        Saga::class,
    ],
    version = 6,
    autoMigrations = [
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
    ],
)
@TypeConverters(
    ListConverter::class,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class ReaderCollectionDatabase : RoomDatabase() {

    //region Public properties
    abstract fun bookDao(): BookDao
    abstract fun sagaDao(): SagaDao
    //endregion
}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<ReaderCollectionDatabase> {
    override fun initialize(): ReaderCollectionDatabase
}