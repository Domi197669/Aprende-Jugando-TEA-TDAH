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
import com.aprendejugando.app.core.SettingsManager
import com.aprendejugando.app.core.SoundFx
import com.aprendejugando.app.core.TtsManager
import com.aprendejugando.app.ui.BaseActivity
import com.aprendejugando.app.ui.Ui
import com.aprendejugando.app.ui.applySystemInsets
import com.aprendejugando.app.ui.dp
import com.aprendejugando.app.ui.screenHeightDp
import com.aprendejugando.app.ui.screenWidthDp

class SequenceGameActivity : BaseActivity() {

    private lateinit var sequenceView: LinearLayout
    private lateinit var optionsLayout: GridLayout
    private lateinit var promptText: TextView
    private lateinit var scoreText: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val colors: IntArray = intArrayOf(
        Color.parseColor("#F44336"), Color.parseColor("#2196F3"),
        Color.parseColor("#4CAF50"), Color.parseColor("#FF9800"),
        Color.parseColor("#9C27B0")
    )
    private val colorNames = arrayOf("🔴", "🔵", "🟢", "🟠", "🟣")
    private var sequence = mutableListOf<Int>()
    private var playerIndex = 0
    private var round = 0
    private var totalRounds = 0
    private var score = 0
    private var showingSequence = false
    private val seqLen get() = if (SettingsManager.level == 1) 3 else 5

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🔁 Sequences" else "🔁 Secuencias"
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
            text = if (SettingsManager.lang == "en") "Watch the sequence!" else "¡Mira la secuencia!"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#FF9800"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(4))
        }
        root.addView(promptText)

        sequenceView = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(2))
        }
        val sequenceScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        sequenceScroll.addView(sequenceView, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
            Gravity.CENTER
        ))
        root.addView(sequenceScroll)

        val optionsWrap = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(8))
        }
        optionsLayout = GridLayout(this).apply {
            columnCount = 5
            setPadding(0, 0, 0, 0)
        }
        optionsWrap.addView(optionsLayout)
        root.addView(optionsWrap)

        setContentView(root)
        totalRounds = if (SettingsManager.level == 1) 5 else 8
        startRound()
    }

    private fun startRound() {
        if (round >= totalRounds) { onWin(); return }

        val len = seqLen + round / 2
        sequence.clear()
        repeat(len) { sequence.add(colors.indices.random()) }
        playerIndex = 0

        sequenceView.removeAllViews()
        val sequenceTextSize = if (sequence.size > 5) 30f else 40f
        for (i in sequence) {
            sequenceView.addView(TextView(this).apply {
                text = "⬜"
                textSize = sequenceTextSize
                gravity = Gravity.CENTER
                setPadding(dp(6), dp(4), dp(6), dp(4))
            })
        }

        optionsLayout.removeAllViews()
        val widthBased = (screenWidthDp - 96) / 5
        val heightBased = (screenHeightDp * 0.18f).toInt()
        val optionSizeDp = minOf(widthBased, heightBased).coerceIn(36, 88)
        val optionSize = dp(optionSizeDp)
        val optionTextSize = (optionSizeDp * 0.36f).coerceIn(20f, 32f)
        for (i in colors.indices) {
            val colorVal = colors[i]
            val btn = Button(this).apply {
                text = colorNames[i]
                textSize = optionTextSize
                isAllCaps = false
                minWidth = 0
                minHeight = 0
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(colorVal)
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = optionSize
                    height = optionSize
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                setOnClickListener { onPlayerInput(i) }
                isEnabled = false
            }
            optionsLayout.addView(btn)
        }

        showSequence()
    }

    private fun showSequence() {
        showingSequence = true
        promptText.text = if (SettingsManager.lang == "en") "Watch!" else "¡Observa!"
        enableOptions(false)

        val views = mutableListOf<TextView>()
        for (i in 0 until sequenceView.childCount) {
            views.add(sequenceView.getChildAt(i) as TextView)
        }

        var delay = 0L
        for (i in sequence.indices) {
            val idx = i
            val v = views[i]
            handler.postDelayed({
                v.text = colorNames[sequence[idx]]
                SoundFx.playClick()
            }, delay)
            delay += 600
            handler.postDelayed({ v.text = "⬜" }, delay)
            delay += 200
        }
        handler.postDelayed({
            showingSequence = false
            promptText.text = if (SettingsManager.lang == "en") "Your turn!" else "¡Tu turno!"
            enableOptions(true)
        }, delay)
    }

    private fun enableOptions(enabled: Boolean) {
        for (i in 0 until optionsLayout.childCount) {
            optionsLayout.getChildAt(i).isEnabled = enabled
        }
    }

    private fun onPlayerInput(colorIdx: Int) {
        if (showingSequence) return

        val views = mutableListOf<TextView>()
        for (i in 0 until sequenceView.childCount) {
            views.add(sequenceView.getChildAt(i) as TextView)
        }

        if (colorIdx == sequence[playerIndex]) {
            views[playerIndex].text = colorNames[colorIdx]
            SoundFx.playClick()
            playerIndex++

            if (playerIndex >= sequence.size) {
                score++; SoundFx.playCorrect()
                val lang = SettingsManager.lang
                TtsManager.speak(if (lang == "en") "Great job!" else "¡Muy bien!", lang)
                round++
                handler.postDelayed({ startRound() }, 800)
            }
        } else {
            SoundFx.playWrong()
            views[playerIndex].text = "❌"
            val lang = SettingsManager.lang
            TtsManager.speak(if (lang == "en") "Almost! Try again!" else "Casi. ¡Inténtalo otra vez!", lang)
            round++
            handler.postDelayed({ startRound() }, 1000)
        }

        val lang = SettingsManager.lang
        scoreText.text = if (lang == "en") "Round: ${round + 1} / $totalRounds  |  ✅ $score"
        else "Ronda: ${round + 1} / $totalRounds  |  ✅ $score"
    }

    private fun onWin() {
        SoundFx.playWin()
        val stars = when {
            score >= totalRounds -> 5; score >= totalRounds - 1 -> 4
            score >= totalRounds - 2 -> 3; score >= totalRounds - 3 -> 2; else -> 1
        }
        SettingsManager.setStars(this, "sequence", stars)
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
