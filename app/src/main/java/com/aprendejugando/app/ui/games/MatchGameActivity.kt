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

class MatchGameActivity : BaseActivity() {

    private lateinit var pictoView: TextView
    private lateinit var optionsLayout: LinearLayout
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

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🔗 Match" else "🔗 Emparejar"
        ))

        scoreText = TextView(this).apply {
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 8)
        }
        root.addView(scoreText)

        // Picto display
        pictoView = TextView(this).apply {
            textSize = 120f
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 16)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        root.addView(pictoView)

        // Prompt
        val promptText = TextView(this).apply {
            text = if (SettingsManager.lang == "en") "Tap the correct word!" else "¡Toca la palabra correcta!"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#546E7A"))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 16)
        }
        root.addView(promptText)

        // Options
        optionsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(24, 0, 24, 24)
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

        currentPicto = allPictos.shuffled().first()
        val lang = SettingsManager.lang
        pictoView.text = currentPicto!!.emoji
        TtsManager.speakPicto(currentPicto!!, lang)

        optionsLayout.removeAllViews()
        val distractors = allPictos.filter { it != currentPicto }.shuffled().take(optionsCount - 1)
        val opts = (distractors + currentPicto!!).shuffled()

        for (opt in opts) {
            val btn = Button(this).apply {
                text = opt.label(lang)
                textSize = 20f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 28f
                    setColor(Color.parseColor("#2196F3"))
                }
                layoutParams = LinearLayout.LayoutParams(0, 130, 1f).apply {
                    setMargins(8, 0, 8, 0)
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
        if (chosen == currentPicto) {
            score++
            SoundFx.playCorrect()
            TtsManager.speak(chosen.label(lang), lang)
        } else {
            SoundFx.playWrong()
            TtsManager.speak(currentPicto!!.label(lang), lang)
        }
        round++
        startRound()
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
