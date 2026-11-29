package io.allitov.bugs.di

import io.allitov.bugs.data.GoldRateRepository
import io.allitov.bugs.data.GoldRateStore
import io.allitov.bugs.data.PlayerSession
import io.allitov.bugs.model.GameSettingsStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/** Данные: кеш курса, сессия игрока, настройки игры и репозиторий курса золота. */
val dataModule = module {

    single { GoldRateStore(androidContext()) }

    single { PlayerSession(androidContext()) }

    single { GameSettingsStore() }

    /** Репозиторий получает API и кеш из соседних определений. */
    single { GoldRateRepository(api = get(), store = get()) }
}
