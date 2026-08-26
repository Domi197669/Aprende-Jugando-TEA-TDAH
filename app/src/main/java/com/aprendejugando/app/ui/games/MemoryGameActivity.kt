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

class MemoryGameActivity : BaseActivity() {

    private lateinit var grid: GridLayout
    private lateinit var scoreText: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var cards = mutableListOf<Picto>()
    private var buttons = mutableListOf<Button>()
    private var revealed = mutableListOf<Boolean>()
    private var matched = mutableListOf<Boolean>()
    private var firstIndex = -1
    private var secondIndex = -1
    private var busy = false
    private var score = 0
    private var attempts = 0
    private val maxPairs get() = if (SettingsManager.level == 1) 4 else 6

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🧠 Memory" else "🧠 Memoria"
        ))

        scoreText = TextView(this).apply {
            textSize = 22f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 8)
        }
        root.addView(scoreText)

        grid = GridLayout(this).apply {
            columnCount = 4; setPadding(24, 8, 24, 8)
        }
        val scrollGrid = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        scrollGrid.addView(grid)
        root.addView(scrollGrid)

        root.addView(LinearLayout(this).apply {
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 24)
            addView(Button(this@MemoryGameActivity).apply {
                text = if (SettingsManager.lang == "en") "🔄 New game" else "🔄 Nuevo juego"
                textSize = 18f; typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE); isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE; cornerRadius = 32f
                    setColor(Color.parseColor("#009688"))
                }
                setPadding(32, 16, 32, 16)
                setOnClickListener { startGame() }
            })
        })

        setContentView(root)
        startGame()
    }

    private fun startGame() {
        val pool = (VocabData.emotionPictos + VocabData.randomCountItems(3)).toMutableList()
        val selected = pool.shuffled().take(maxPairs)

        cards.clear()
        cards.addAll(selected + selected)
        cards.shuffle()

        buttons.clear()
        revealed.clear()
        matched.clear()
        for (i in cards.indices) {
            revealed.add(false)
            matched.add(false)
        }
        firstIndex = -1; secondIndex = -1; busy = false; score = 0; attempts = 0

        grid.removeAllViews()
        val cols = grid.columnCount
        for (i in cards.indices) {
            val btn = Button(this).apply {
                text = "❓"; textSize = 36f; gravity = Gravity.CENTER; isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE; cornerRadius = 24f
                    setColor(Color.parseColor("#B3E5FC"))
                    setStroke(3, Color.parseColor("#0288D1"))
                }
                val size = minOf(
                    (resources.displayMetrics.widthPixels - 120) / cols,
                    (resources.displayMetrics.heightPixels - 250) / ((cards.size + cols - 1) / cols),
                    200
                )
                layoutParams = GridLayout.LayoutParams().apply {
                    width = size; height = size; setMargins(4, 4, 4, 4)
                }
                setOnClickListener { onCardClicked(i) }
            }
            buttons.add(btn)
            grid.addView(btn)
        }
        updateScore()
    }

    private fun onCardClicked(index: Int) {
        if (busy || revealed[index] || matched[index]) return

        SoundFx.playClick()
        TtsManager.speakPicto(cards[index], SettingsManager.lang)
        revealed[index] = true
        buttons[index].text = cards[index].emoji

        if (firstIndex == -1) {
            firstIndex = index
        } else {
            secondIndex = index; attempts++; busy = true

            if (cards[firstIndex] == cards[secondIndex]) {
                matched[firstIndex] = true; matched[secondIndex] = true; score++
                SoundFx.playCorrect()
                val lang = SettingsManager.lang
                TtsManager.speak(cards[firstIndex].label(lang), lang)

                for (idx in listOf(firstIndex, secondIndex)) {
                    buttons[idx].background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE; cornerRadius = 24f
                        setColor(Color.parseColor("#C8E6C9"))
                        setStroke(3, Color.parseColor("#4CAF50"))
                    }
                }
                firstIndex = -1; secondIndex = -1; busy = false
                updateScore()
                if (matched.all { it }) onWin()
            } else {
                val fi = firstIndex; val si = secondIndex
                handler.postDelayed({
                    revealed[fi] = false; revealed[si] = false
                    buttons[fi].text = "❓"; buttons[si].text = "❓"
                    firstIndex = -1; secondIndex = -1; busy = false
                    SoundFx.playWrong()
                }, 900)
            }
        }
    }

    private fun updateScore() {
        val lang = SettingsManager.lang
        val total = cards.size / 2
        scoreText.text = if (lang == "en")
            "Matches: $score / $total  |  Attempts: $attempts"
        else "Parejas: $score / $total  |  Intentos: $attempts"
    }

    private fun onWin() {
        SoundFx.playWin()
        val stars = when {
            attempts <= maxPairs + 2 -> 5; attempts <= maxPairs + 4 -> 4
            attempts <= maxPairs + 6 -> 3; attempts <= maxPairs + 9 -> 2; else -> 1
        }
        SettingsManager.setStars(this, "memory", stars)
        val lang = SettingsManager.lang
        TtsManager.speak(if (lang == "en") "You win! Well done!" else "¡Has ganado! ¡Muy bien!", lang)

        android.app.AlertDialog.Builder(this)
            .setTitle(if (lang == "en") "🎉 You win! $stars ⭐" else "🎉 ¡Has ganado! $stars ⭐")
            .setMessage(if (lang == "en") "Attempts: $attempts" else "Intentos: $attempts")
            .setPositiveButton(if (lang == "en") "Play again" else "Jugar otra vez") { _, _ -> startGame() }
            .setNegativeButton(if (lang == "en") "Back" else "Volver") { _, _ -> finish() }
            .setCancelable(false).show()
    }
}
