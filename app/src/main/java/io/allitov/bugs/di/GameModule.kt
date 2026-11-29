package io.allitov.bugs.di

import io.allitov.bugs.GameViewModel
import io.allitov.bugs.game.GameEngine
import io.allitov.bugs.model.GameSettingsStore
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Игра: логика раунда и ViewModel игрового экрана. */
val gameModule = module {

    /** Логика раунда: создаётся заново для каждого раунда с текущими настройками. */
    factory { GameEngine(get<GameSettingsStore>().current) }

    /** Хранит состояние раунда и переживает поворот экрана. */
    viewModel { GameViewModel(engine = get()) }
}
