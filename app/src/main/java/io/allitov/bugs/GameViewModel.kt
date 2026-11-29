package io.allitov.bugs

import androidx.lifecycle.ViewModel
import io.allitov.bugs.game.GameEngine
import io.allitov.bugs.model.GameStats

/**
 * Хранит состояние игрового раунда: очки, попадания, промахи, таймер и жуков.
 *
 * ViewModel живёт, пока жив раунд, и переживает поворот экрана: при пересоздании
 * [GameActivity] получает от Koin тот же экземпляр с тем же движком, поэтому
 * очки не сбрасываются.
 */
class GameViewModel(val engine: GameEngine) : ViewModel() {

    /** Итоги текущего раунда для экрана результатов. */
    val currentStats: GameStats
        get() = engine.toStats()
}
