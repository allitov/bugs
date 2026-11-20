package io.allitov.bugs.di

import io.allitov.bugs.GameViewModel
import io.allitov.bugs.game.GameEngine
import io.allitov.bugs.model.GameSettingsStore
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Зависимости приложения: движок игры и ViewModel игрового экрана. */
val appModule = module {

    /** Логика раунда: создаётся заново для каждого раунда. */
    factory { GameEngine(GameSettingsStore.current) }

    /** Хранит состояние раунда и переживает поворот экрана. */
    viewModel { GameViewModel(engine = get()) }
}
