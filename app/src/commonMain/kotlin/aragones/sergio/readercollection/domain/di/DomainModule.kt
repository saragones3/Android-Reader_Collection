/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 2/1/2026
 */

package aragones.sergio.readercollection.domain.di

import aragones.sergio.readercollection.data.BooksRepositoryImpl
import aragones.sergio.readercollection.data.SagasRepositoryImpl
import aragones.sergio.readercollection.data.UserRepositoryImpl
import aragones.sergio.readercollection.data.local.di.storageModule
import aragones.sergio.readercollection.data.remote.di.networkModule
import aragones.sergio.readercollection.domain.BooksRepository
import aragones.sergio.readercollection.domain.SagasRepository
import aragones.sergio.readercollection.domain.UserRepository
import org.koin.core.qualifier.named
import org.koin.dsl.module

val domainModule = module {
    includes(
        coroutineDispatcherModule,
        networkModule,
        storageModule,
    )
    factory<BooksRepository> {
        BooksRepositoryImpl(
            booksLocalDataSource = get(),
            booksRemoteDataSource = get(),
            imageSearchRemoteDataSource = get(),
            sagasLocalDataSource = get(),
            ioDispatcher = get(named(DispatchersName.IO)),
        )
    }
    factory<SagasRepository> {
        SagasRepositoryImpl(
            booksLocalDataSource = get(),
            sagasLocalDataSource = get(),
            sagasRemoteDataSource = get(),
            ioDispatcher = get(named(DispatchersName.IO)),
        )
    }
    factory<UserRepository> {
        UserRepositoryImpl(
            userLocalDataSource = get(),
            userRemoteDataSource = get(),
            ioDispatcher = get(named(DispatchersName.IO)),
        )
    }
}