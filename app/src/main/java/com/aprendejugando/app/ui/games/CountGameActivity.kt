package com.aprendejugando.app.ui.games

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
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

class CountGameActivity : BaseActivity() {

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

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🔢 Count" else "🔢 Contar"
        ))

        scoreText = TextView(this).apply {
            textSize = 22f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 8)
        }
        root.addView(scoreText)

        promptText = TextView(this).apply {
            text = if (SettingsManager.lang == "en") "How many?" else "¿Cuántos hay?"
            textSize = 24f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#009688"))
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 16)
        }
        root.addView(promptText)

        itemCountView = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(24, 16, 24, 16)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        root.addView(itemCountView)

        numberLayout = GridLayout(this).apply {
            columnCount = 5; setPadding(48, 8, 48, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        root.addView(numberLayout)

        setContentView(root)
        totalRounds = if (SettingsManager.level == 1) 6 else 10
        startRound()
    }

    private fun startRound() {
        if (round >= totalRounds) { onWin(); return }

        correctAnswer = (1..maxNumber).random()
        currentPicto = VocabData.randomCountItems(1).firstOrNull() ?: Picto.APPLE

        itemCountView.removeAllViews()
        for (i in 1..correctAnswer) {
            itemCountView.addView(TextView(this).apply {
                text = currentPicto.emoji; textSize = 48f; setPadding(8, 8, 8, 8)
            })
        }

        numberLayout.removeAllViews()
        for (n in 1..maxNumber) {
            val btn = Button(this).apply {
                text = "$n"; textSize = 28f; typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE); isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL; setColor(Color.parseColor("#4CAF50"))
                }
                val size = (resources.displayMetrics.widthPixels - 120) / 5
                layoutParams = GridLayout.LayoutParams().apply {
                    width = size; height = size; setMargins(6, 6, 6, 6)
                }
                setOnClickListener { onAnswer(n) }
            }
            numberLayout.addView(btn)
        }

        val lang = SettingsManager.lang
        promptText.text = if (lang == "en") "How many ${currentPicto.en}?"
        else "¿Cuántos ${currentPicto.es} hay?"
        TtsManager.speak(promptText.text.toString(), lang)
        scoreText.text = if (lang == "en") "Round: ${round + 1} / $totalRounds  |  ✅ $score"
        else "Ronda: ${round + 1} / $totalRounds  |  ✅ $score"
    }

    private fun onAnswer(chosen: Int) {
        val lang = SettingsManager.lang
        round++
        if (chosen == correctAnswer) {
            score++; SoundFx.playCorrect()
            TtsManager.speak(if (lang == "en") "Yes! $correctAnswer!" else "¡Sí! ¡$correctAnswer!", lang)
        } else {
            SoundFx.playWrong()
            TtsManager.speak(if (lang == "en") "Not quite. $correctAnswer!" else "No es $chosen. ¡Son $correctAnswer!", lang)
        }
        startRound()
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
