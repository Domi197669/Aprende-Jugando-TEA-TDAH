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

class EmotionsGameActivity : BaseActivity() {

    private lateinit var emotionDisplay: TextView
    private lateinit var optionsLayout: LinearLayout
    private lateinit var scoreText: TextView
    private var score = 0
    private var round = 0
    private var totalRounds = 0
    private var currentPicto: Picto = Picto.HAPPY
    private val emotions = VocabData.emotionPictos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }

        root.addView(com.aprendejugando.app.ui.Ui.titleBar(this,
            if (SettingsManager.lang == "en") "😊 Emotions" else "😊 Emociones"
        ))

        scoreText = TextView(this).apply {
            textSize = 22f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 8)
        }
        root.addView(scoreText)

        emotionDisplay = TextView(this).apply {
            textSize = 140f; gravity = Gravity.CENTER; setPadding(0, 24, 0, 16)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        root.addView(emotionDisplay)

        root.addView(TextView(this).apply {
            text = if (SettingsManager.lang == "en") "Which feeling is this?" else "¿Cuál emoción es esta?"
            textSize = 20f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#546E7A"))
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 12)
        })

        optionsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(24, 0, 24, 24)
        }
        root.addView(optionsLayout)

        setContentView(root)
        totalRounds = if (SettingsManager.level == 1) 5 else 8
        startRound()
    }

    private fun startRound() {
        if (round >= totalRounds) { onWin(); return }

        val pool = emotions.toMutableList()
        currentPicto = pool.random()
        val lang = SettingsManager.lang
        emotionDisplay.text = currentPicto.emoji
        TtsManager.speak(
            if (lang == "en") "How does this person feel?" else "¿Cómo se siente esta persona?", lang
        )

        optionsLayout.removeAllViews()
        val distractors = emotions.filter { it != currentPicto }.shuffled().take(
            if (SettingsManager.level == 1) 2 else 3
        )
        val opts = (distractors + currentPicto).shuffled()

        for (opt in opts) {
            val btn = Button(this).apply {
                text = "${opt.emoji} ${opt.label(lang)}"; textSize = 18f
                typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE; cornerRadius = 28f
                    setColor(Color.parseColor("#E91E63"))
                }
                layoutParams = LinearLayout.LayoutParams(0, 140, 1f).apply {
                    setMargins(6, 0, 6, 0)
                }
                setOnClickListener { onAnswer(opt) }
            }
            optionsLayout.addView(btn)
        }

        scoreText.text = if (lang == "en") "Round: ${round + 1} / $totalRounds  |  ✅ $score"
        else "Ronda: ${round + 1} / $totalRounds  |  ✅ $score"
    }

    private fun onAnswer(chosen: Picto) {
        val lang = SettingsManager.lang
        round++
        if (chosen == currentPicto) {
            score++; SoundFx.playCorrect()
            TtsManager.speak(chosen.label(lang), lang)
        } else {
            SoundFx.playWrong()
            TtsManager.speak(currentPicto.label(lang), lang)
        }
        startRound()
    }

    private fun onWin() {
        SoundFx.playWin()
        val stars = when {
            score >= totalRounds -> 5; score >= totalRounds - 1 -> 4
            score >= totalRounds - 2 -> 3; score >= totalRounds - 3 -> 2; else -> 1
        }
        SettingsManager.setStars(this, "emotions", stars)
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
