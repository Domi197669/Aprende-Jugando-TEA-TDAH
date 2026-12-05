package com.aprendejugando.app.ui.games

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import com.aprendejugando.app.core.Picto
import com.aprendejugando.app.core.SettingsManager
import com.aprendejugando.app.core.SoundFx
import com.aprendejugando.app.core.TtsManager
import com.aprendejugando.app.core.VocabData
import com.aprendejugando.app.ui.BaseActivity
import com.aprendejugando.app.ui.Ui
import com.aprendejugando.app.ui.applySystemInsets
import com.aprendejugando.app.ui.dp
import com.aprendejugando.app.ui.screenHeightDp
import com.aprendejugando.app.ui.screenWidthDp
import java.util.Locale

class CountGameActivity : BaseActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var acceptingAnswer = true
    private lateinit var itemCountView: LinearLayout
    private lateinit var numberLayout: GridLayout
    private lateinit var promptText: TextView
    private lateinit var scoreText: TextView
    private var score = 0
    private var round = 0
    private var totalRounds = 0
    private val maxNumber get() = if (SettingsManager.level == 1) 5 else 9
    private var correctAnswer = 0
    private var currentPicto: Picto = Picto.APPLE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🔢 Count" else "🔢 Contar"
        ))

        scoreText = TextView(this).apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(2))
        }
        root.addView(scoreText)

        promptText = TextView(this).apply {
            text = if (SettingsManager.lang == "en") "How many?" else "¿Cuántos hay?"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#009688"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(4))
        }
        root.addView(promptText)

        itemCountView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(4), dp(12), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        root.addView(itemCountView)

        val numberWrap = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(8))
        }
        numberLayout = GridLayout(this).apply {
            columnCount = 5
            setPadding(0, 0, 0, 0)
        }
        numberWrap.addView(numberLayout)
        root.addView(numberWrap)

        setContentView(root)
        totalRounds = if (SettingsManager.level == 1) 6 else 10
        startRound()
    }

    private fun startRound() {
        if (round >= totalRounds) { onWin(); return }
        acceptingAnswer = true

        correctAnswer = (1..maxNumber).random()
        currentPicto = VocabData.randomCountItems(1).firstOrNull() ?: Picto.APPLE

        itemCountView.removeAllViews()
        val maxPerRow = if (screenWidthDp < 600) 5 else 7
        val rows = (1..correctAnswer).chunked(maxPerRow)
        val baseEmojiSize = (screenHeightDp * 0.11f).coerceIn(24f, 44f)
        val emojiSize = if (rows.size > 1) (baseEmojiSize * 0.85f).coerceAtLeast(24f) else baseEmojiSize
        for (row in rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            for (i in row) {
                rowLayout.addView(TextView(this).apply {
                    text = currentPicto.emoji
                    textSize = emojiSize
                    setPadding(dp(2), dp(1), dp(2), dp(1))
                })
            }
            itemCountView.addView(rowLayout)
        }

        numberLayout.removeAllViews()
        val widthBased = (screenWidthDp - 96) / 5
        val heightBased = (screenHeightDp * 0.17f).toInt()
        val numberSizeDp = minOf(widthBased, heightBased).coerceIn(36, 88)
        val numberSize = dp(numberSizeDp)
        val numberTextSize = (numberSizeDp * 0.38f).coerceIn(20f, 32f)
        for (n in 1..maxNumber) {
            val btn = Button(this).apply {
                text = "$n"
                textSize = numberTextSize
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                isAllCaps = false
                minWidth = 0
                minHeight = 0
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#4CAF50"))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = numberSize
                    height = numberSize
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                setOnClickListener { onAnswer(n) }
            }
            numberLayout.addView(btn)
        }

        val lang = SettingsManager.lang
        promptText.text = countPrompt(currentPicto, lang)
        TtsManager.speak(promptText.text.toString(), lang)
        scoreText.text = if (lang == "en") "Round: ${round + 1} / $totalRounds  |  ✅ $score"
        else "Ronda: ${round + 1} / $totalRounds  |  ✅ $score"
    }

    /**
     * Frase correcta según el género y el plural del objeto contado.
     * Evita casos como "¿Cuántos manzanas hay?".
     */
    private fun countPrompt(picto: Picto, lang: String): String {
        if (lang == "en") {
            val plural = when (picto) {
                Picto.FISH -> "fish"
                Picto.BUTTERFLY -> "butterflies"
                else -> picto.en.lowercase(Locale.ROOT) + "s"
            }
            return "How many $plural?"
        }

        val (plural, feminine) = when (picto) {
            Picto.APPLE -> "manzanas" to true
            Picto.BANANA -> "plátanos" to false
            Picto.BALL -> "pelotas" to true
            Picto.FISH -> "peces" to false
            Picto.STAR -> "estrellas" to true
            Picto.FLOWER -> "flores" to true
            Picto.BIRD -> "pájaros" to false
            Picto.BUTTERFLY -> "mariposas" to true
            Picto.FROG -> "ranas" to true
            Picto.EGG -> "huevos" to false
            else -> picto.es.lowercase(Locale.ROOT) + "s" to false
        }
        return if (feminine) "¿Cuántas $plural hay?" else "¿Cuántos $plural hay?"
    }

    private fun onAnswer(chosen: Int) {
        if (!acceptingAnswer) return
        acceptingAnswer = false

        val lang = SettingsManager.lang
        round++
        val correct = chosen == correctAnswer

        if (correct) {
            score++
            SoundFx.playCorrect()
        } else {
            SoundFx.playWrong()
        }

        val englishVerb = if (correctAnswer == 1) "There is" else "There are"
        val feedback = when {
            lang == "en" && correct -> "Very good! $englishVerb $correctAnswer."
            lang == "en" -> "Almost! $englishVerb $correctAnswer."
            correct -> "¡Muy bien! Hay $correctAnswer."
            else -> "Casi. Hay $correctAnswer."
        }
        TtsManager.speak(feedback, lang)

        // Deja terminar la frase antes de lanzar la siguiente ronda.
        handler.postDelayed({ startRound() }, if (correct) 1100L else 1500L)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun onWin() {
        SoundFx.playWin()
        val stars = when {
            score >= totalRounds - 1 -> 5; score >= totalRounds - 2 -> 4
            score >= totalRounds - 3 -> 3; score >= totalRounds - 5 -> 2; else -> 1
        }
        SettingsManager.setStars(this, "count", stars)
        val lang = SettingsManager.lang
        TtsManager.speak(if (lang == "en") "You win!" else "¡Has ganado!", lang)

        android.app.AlertDialog.Builder(this)
            .setTitle(if (lang == "en") "🎉 You win! $stars ⭐" else "🎉 ¡Has ganado! $stars ⭐")
            .setMessage(if (lang == "en") "Correct: $score / $totalRounds"
            else "Correctas: $score / $totalRounds")
            .setPositiveButton(if (lang == "en") "Play again" else "Jugar otra vez") { _, _ ->
                score = 0; round = 0; startRound()
            }
            .setNegativeButton(if (lang == "en") "Back" else "Volver") { _, _ -> finish() }
            .setCancelable(false).show()
    }
}
