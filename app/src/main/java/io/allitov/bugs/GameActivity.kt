package io.allitov.bugs

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import io.allitov.bugs.data.GoldRateRepository
import io.allitov.bugs.data.GoldRateStore
import io.allitov.bugs.game.GameEngine
import io.allitov.bugs.view.GameFieldView
import io.allitov.bugs.widget.GoldRateWidgetProvider
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Экран раунда: игровое поле с бегающими жуками и индикаторы очков и времени.
 *
 * Состояние раунда (очки, жуки, таймер) живёт в [GameViewModel], которую Koin
 * выдаёт заново при каждом пересоздании активности, поэтому поворот экрана
 * не сбрасывает очки.
 */
class GameActivity : AppCompatActivity() {

    /** Состояние раунда; переживает поворот экрана. */
    private val gameViewModel: GameViewModel by viewModel()

    /** Источник курса золота ЦБ и его кеш — из Koin. */
    private val goldRateRepository: GoldRateRepository by inject()
    private val goldRateStore: GoldRateStore by inject()

    private lateinit var gameField: GameFieldView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        gameField = findViewById(R.id.gameField)
        // Представление рисует состояние движка, а не владеет им: движок общий
        // для всех пересозданий активности и переживает поворот экрана
        gameField.engine = gameViewModel.engine

        val scoreView = findViewById<TextView>(R.id.tvScore)
        val timeView = findViewById<TextView>(R.id.tvTimeLeft)
        val tiltBonusView = findViewById<TextView>(R.id.tvTiltBonus)

        // Начальные значения берём из движка: после поворота они не нулевые
        scoreView.text = getString(R.string.score_value, gameViewModel.engine.score)
        timeView.text = getString(R.string.time_left_value, gameViewModel.engine.timeLeftSeconds)

        gameField.onStateChanged = { score, timeLeft, _, _, tiltSecondsLeft ->
            scoreView.text = getString(R.string.score_value, score)
            timeView.text = getString(R.string.time_left_value, timeLeft)
            if (tiltSecondsLeft > 0) {
                tiltBonusView.text = getString(R.string.tilt_bonus_active, tiltSecondsLeft)
                tiltBonusView.visibility = View.VISIBLE
            } else {
                tiltBonusView.visibility = View.GONE
            }
        }
        gameField.onRoundFinished = {
            val intent = GameResultsActivity.createIntent(this, gameViewModel.currentStats)
            startActivity(intent)
            finish()
        }

        loadGoldRate()
    }

    /**
     * Загружает курс золота ЦБ через Retrofit и передаёт его игровому полю:
     * от курса зависит стоимость золотого таракана (раз в 20 секунд).
     * Заодно обновляет виджет на рабочем столе и, если курс получен из сети,
     * показывает игроку текущую цену золота.
     */
    private fun loadGoldRate() {
        val updatedAtBefore = goldRateStore.updatedAt()
        lifecycleScope.launch {
            val pricePerGram = goldRateRepository.loadGoldPricePerGram()
                ?: GameEngine.DEFAULT_GOLD_PRICE_PER_GRAM
            gameField.setGoldPricePerGram(pricePerGram)
            GoldRateWidgetProvider.refreshAll(applicationContext)
            if (goldRateStore.updatedAt() != updatedAtBefore) {
                showGoldRateToast(pricePerGram)
            }
        }
    }

    /** Подсказка игроку: курс золота ЦБ и стоимость золотого таракана в этом раунде. */
    private fun showGoldRateToast(pricePerGram: Double) {
        val priceText = NumberFormat.getIntegerInstance(Locale.getDefault())
            .format(pricePerGram.roundToInt())
        val points = GameEngine.goldBugPointsFor(pricePerGram)
        val message = getString(R.string.gold_rate_toast, priceText) + "\n" +
            resources.getQuantityString(R.plurals.gold_bug_points, points, points)
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onResume() {
        super.onResume()
        gameField.start()
    }

    override fun onPause() {
        gameField.pause()
        super.onPause()
    }
}
