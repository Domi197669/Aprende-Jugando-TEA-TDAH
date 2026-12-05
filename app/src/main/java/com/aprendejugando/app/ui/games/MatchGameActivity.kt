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

class MatchGameActivity : BaseActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var acceptingAnswer = true
    private lateinit var pictoView: TextView
    private lateinit var optionsLayout: GridLayout
    private lateinit var scoreText: TextView
    private var score = 0
    private var round = 0
    private var totalRounds = 0
    private val optionsCount get() = if (SettingsManager.level == 1) 3 else 4
    private var currentPicto: Picto? = null
    private var allPictos: List<Picto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🔗 Match" else "🔗 Emparejar"
        ))

        scoreText = TextView(this).apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(2))
        }
        root.addView(scoreText)

        // Picto display
        val emojiSize = when {
            screenHeightDp < 380 -> 64f
            screenHeightDp < 420 -> 76f
            screenHeightDp < 600 -> 100f
            else -> 130f
        }
        pictoView = TextView(this).apply {
            textSize = emojiSize
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        root.addView(pictoView)

        // Prompt
        val promptText = TextView(this).apply {
            text = if (SettingsManager.lang == "en") "Tap the correct word!" else "¡Toca la palabra correcta!"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#546E7A"))
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(2), dp(12), dp(6))
        }
        root.addView(promptText)

        // Options
        optionsLayout = GridLayout(this).apply {
            columnCount = optionsCount
            setPadding(dp(10), 0, dp(10), dp(10))
        }
        root.addView(optionsLayout)

        setContentView(root)
        allPictos = (VocabData.forCategory("emotions") + VocabData.forCategory("animals") +
                VocabData.forCategory("food") + VocabData.forCategory("objects")).map { it.picto }.distinct()
        totalRounds = if (SettingsManager.level == 1) 6 else 10
        startRound()
    }

    private fun startRound() {
        if (round >= totalRounds) { onWin(); return }
        acceptingAnswer = true

        currentPicto = allPictos.shuffled().first()
        val lang = SettingsManager.lang
        pictoView.text = currentPicto!!.emoji
        TtsManager.speakPicto(currentPicto!!, lang)

        optionsLayout.removeAllViews()
        val distractors = allPictos.filter { it != currentPicto }.shuffled().take(optionsCount - 1)
        val opts = (distractors + currentPicto!!).shuffled()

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
                text = opt.label(lang)
                textSize = if (singleRow) 18f else 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                isAllCaps = false
                minWidth = 0
                minHeight = 0
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(22).toFloat()
                    setColor(Color.parseColor("#2196F3"))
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
        if (correct) {
            score++
            SoundFx.playCorrect()
            TtsManager.speak(chosen.label(lang), lang)
        } else {
            SoundFx.playWrong()
            TtsManager.speak(currentPicto!!.label(lang), lang)
        }
        round++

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
            score >= totalRounds - 1 -> 5
            score >= totalRounds - 2 -> 4
            score >= totalRounds - 3 -> 3
            score >= totalRounds - 5 -> 2
            else -> 1
        }
        SettingsManager.setStars(this, "match", stars)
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
            .setCancelable(false)
            .show()
    }
}
