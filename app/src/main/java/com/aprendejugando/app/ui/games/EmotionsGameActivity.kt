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
import com.aprendejugando.app.ui.applySystemInsets
import com.aprendejugando.app.ui.dp
import com.aprendejugando.app.ui.screenHeightDp
import com.aprendejugando.app.ui.screenWidthDp

class EmotionsGameActivity : BaseActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var acceptingAnswer = true
    private lateinit var emotionDisplay: TextView
    private lateinit var optionsLayout: GridLayout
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
        applySystemInsets(root)

        root.addView(com.aprendejugando.app.ui.Ui.titleBar(this,
            if (SettingsManager.lang == "en") "😊 Emotions" else "😊 Emociones"
        ))

        scoreText = TextView(this).apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(2))
        }
        root.addView(scoreText)

        val emojiSize = when {
            screenHeightDp < 380 -> 68f
            screenHeightDp < 420 -> 84f
            screenHeightDp < 600 -> 110f
            else -> 140f
        }
        emotionDisplay = TextView(this).apply {
            textSize = emojiSize
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        root.addView(emotionDisplay)

        root.addView(TextView(this).apply {
            text = if (SettingsManager.lang == "en") "Which feeling is this?" else "¿Cuál emoción es esta?"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#546E7A"))
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(2), dp(12), dp(6))
        })

        optionsLayout = GridLayout(this).apply {
            columnCount = 3
            setPadding(dp(10), 0, dp(10), dp(10))
        }
        root.addView(optionsLayout)

        setContentView(root)
        totalRounds = if (SettingsManager.level == 1) 5 else 8
        startRound()
    }

    private fun startRound() {
        if (round >= totalRounds) { onWin(); return }
        acceptingAnswer = true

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

        val cols = when {
            screenWidthDp >= 900 -> opts.size
            opts.size <= 3 -> opts.size
            else -> 2
        }
        optionsLayout.columnCount = cols
        val singleRow = cols >= opts.size
        val buttonHeight = if (singleRow) {
            if (screenHeightDp < 420) dp(54) else dp(62)
        } else {
            if (screenHeightDp < 420) dp(48) else dp(54)
        }

        for (opt in opts) {
            val btn = Button(this).apply {
                text = "${opt.emoji} ${opt.label(lang)}"
                textSize = if (singleRow && screenWidthDp >= 600) 18f else 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                isAllCaps = false
                minWidth = 0
                minHeight = 0
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(22).toFloat()
                    setColor(Color.parseColor("#E91E63"))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = buttonHeight
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(5), dp(4), dp(5), dp(4))
                }
                setOnClickListener { onAnswer(opt) }
            }
            optionsLayout.addView(btn)
        }

        scoreText.text = if (lang == "en") "Round: ${round + 1} / $totalRounds  |  ✅ $score"
        else "Ronda: ${round + 1} / $totalRounds  |  ✅ $score"
    }

    private fun onAnswer(chosen: Picto) {
        if (!acceptingAnswer) return
        acceptingAnswer = false

        val lang = SettingsManager.lang
        val correct = chosen == currentPicto
        round++
        if (correct) {
            score++
            SoundFx.playCorrect()
            TtsManager.speak(chosen.label(lang), lang)
        } else {
            SoundFx.playWrong()
            TtsManager.speak(currentPicto.label(lang), lang)
        }

        // Deja que la voz termine la palabra antes de la siguiente ronda.
        handler.postDelayed({ startRound() }, if (correct) 1100L else 1500L)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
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
