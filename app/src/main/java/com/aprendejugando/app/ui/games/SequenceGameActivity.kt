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

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🔁 Sequences" else "🔁 Secuencias"
        ))

        scoreText = TextView(this).apply {
            textSize = 22f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 8)
        }
        root.addView(scoreText)

        promptText = TextView(this).apply {
            text = if (SettingsManager.lang == "en") "Watch the sequence!" else "¡Mira la secuencia!"
            textSize = 22f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#FF9800"))
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 12)
        }
        root.addView(promptText)

        sequenceView = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(24, 16, 24, 16)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        root.addView(sequenceView)

        optionsLayout = GridLayout(this).apply {
            columnCount = 5; setPadding(48, 8, 48, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        root.addView(optionsLayout)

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
        for (i in sequence) {
            sequenceView.addView(TextView(this).apply {
                text = "⬜"; textSize = 48f; gravity = Gravity.CENTER; setPadding(8, 8, 8, 8)
            })
        }

        optionsLayout.removeAllViews()
        val colorArray = colors
        for (i in colorArray.indices) {
            val colorVal = colorArray[i]
            val btn = Button(this).apply {
                text = colorNames[i]; textSize = 36f; isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL; setColor(colorVal)
                }
                val size = (resources.displayMetrics.widthPixels - 120) / 5
                layoutParams = GridLayout.LayoutParams().apply {
                    width = size; height = size; setMargins(6, 6, 6, 6)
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
                TtsManager.speak(if (lang == "en") "Great!" else "¡Genial!", lang)
                round++
                handler.postDelayed({ startRound() }, 800)
            }
        } else {
            SoundFx.playWrong()
            views[playerIndex].text = "❌"
            val lang = SettingsManager.lang
            TtsManager.speak(if (lang == "en") "Try again!" else "¡Inténtalo de nuevo!", lang)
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
