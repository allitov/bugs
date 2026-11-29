package io.allitov.bugs.di

import io.allitov.bugs.data.AppDatabase
import io.allitov.bugs.data.PlayerDao
import io.allitov.bugs.data.ScoreDao
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/** База данных Room и DAO. */
val databaseModule = module {

    /** Единственный экземпляр базы данных. */
    single { AppDatabase.build(androidContext()) }

    single<PlayerDao> { get<AppDatabase>().playerDao() }

    single<ScoreDao> { get<AppDatabase>().scoreDao() }
}
