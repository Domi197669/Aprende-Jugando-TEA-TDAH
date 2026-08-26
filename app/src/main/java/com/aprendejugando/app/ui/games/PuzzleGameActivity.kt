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

class PuzzleGameActivity : BaseActivity() {

    private lateinit var referenceGrid: GridLayout
    private lateinit var puzzleGrid: GridLayout
    private lateinit var scoreText: TextView
    private lateinit var instructionText: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var score = 0
    private var round = 0
    private var totalRounds = 0
    private val gridSize get() = if (SettingsManager.level == 1) 2 else 3
    private val pieceCount get() = gridSize * gridSize

    private var reference = mutableListOf<Picto>()
    private var scrambled = mutableListOf<Picto>()
    private var selectedIdx = -1
    private var selectedBtn: Button? = null
    private var moves = 0
    private var tileSize = 0

    private val refButtons = mutableListOf<Button>()
    private val puzzleButtons = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🧩 Puzzle" else "🧩 Puzle"
        ))

        scoreText = TextView(this).apply {
            textSize = 22f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 4)
        }
        root.addView(scoreText)

        instructionText = TextView(this).apply {
            textSize = 20f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#FF9800"))
            gravity = Gravity.CENTER; setPadding(0, 4, 0, 8)
        }
        root.addView(instructionText)

        // Reference label
        val refLabel = TextView(this).apply {
            text = if (SettingsManager.lang == "en") "👆 This is how it should look:" else "👆 Así debe quedar:"
            textSize = 16f; setTextColor(Color.parseColor("#546E7A"))
            gravity = Gravity.CENTER; setPadding(0, 4, 0, 4)
        }
        root.addView(refLabel)

        // Reference grid (shows correct order)
        referenceGrid = GridLayout(this).apply {
            columnCount = gridSize
            setPadding(16, 4, 16, 8)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        root.addView(referenceGrid)

        // Scramble label
        val scrambleLabel = TextView(this).apply {
            text = if (SettingsManager.lang == "en") "🔄 Tap two pieces to swap them:" else "🔄 Toca dos piezas para intercambiarlas:"
            textSize = 16f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#009688"))
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 4)
        }
        root.addView(scrambleLabel)

        // Puzzle grid (scrambled, player interacts)
        puzzleGrid = GridLayout(this).apply {
            columnCount = gridSize
            setPadding(16, 4, 16, 8)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        root.addView(puzzleGrid)

        setContentView(root)
        totalRounds = if (SettingsManager.level == 1) 5 else 8
        startRound()
    }

    private fun startRound() {
        if (round >= totalRounds) { onWin(); return }

        val pool = (VocabData.forCategory("animals").map { it.picto } +
                VocabData.forCategory("food").map { it.picto } +
                VocabData.forCategory("objects").map { it.picto }).shuffled()

        val count = pieceCount
        reference = pool.take(count).toMutableList()
        scrambled = reference.toMutableList()
        scrambled.shuffle()

        while (scrambled == reference && count > 1) {
            scrambled.shuffle()
        }

        selectedIdx = -1
        selectedBtn = null
        moves = 0

        calculateTileSize()
        buildReferenceGrid()
        buildPuzzleGrid()
        updateScore()

        val lang = SettingsManager.lang
        instructionText.text = if (lang == "en") "Make the bottom match the top!" else "¡Haz que el de abajo sea igual al de arriba!"
    }

    private fun calculateTileSize() {
        val metrics = resources.displayMetrics
        val screenW = metrics.widthPixels
        val screenH = metrics.heightPixels
        val availW = (screenW * 0.80f).toInt() / gridSize
        val availH = (screenH * 0.32f).toInt() / gridSize
        tileSize = minOf(availW, availH, 180)
    }

    private fun buildReferenceGrid() {
        referenceGrid.removeAllViews()
        refButtons.clear()
        for (i in reference.indices) {
            val btn = Button(this).apply {
                text = reference[i].emoji
                textSize = (tileSize / 5).toFloat().coerceIn(28f, 60f)
                gravity = Gravity.CENTER; isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE; cornerRadius = 16f
                    setColor(Color.parseColor("#E0E0E0"))
                    setStroke(3, Color.parseColor("#BDBDBD"))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = tileSize; height = tileSize; setMargins(4, 4, 4, 4)
                }
            }
            refButtons.add(btn)
            referenceGrid.addView(btn)
        }
    }

    private fun buildPuzzleGrid() {
        puzzleGrid.removeAllViews()
        puzzleButtons.clear()
        for (i in scrambled.indices) {
            val btn = Button(this).apply {
                text = scrambled[i].emoji
                textSize = (tileSize / 5).toFloat().coerceIn(28f, 60f)
                gravity = Gravity.CENTER; isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE; cornerRadius = 16f
                    setColor(Color.parseColor("#B3E5FC"))
                    setStroke(3, Color.parseColor("#0288D1"))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = tileSize; height = tileSize; setMargins(4, 4, 4, 4)
                }
                setOnClickListener { onPieceClicked(i) }
            }
            puzzleButtons.add(btn)
            puzzleGrid.addView(btn)
        }
    }

    private fun onPieceClicked(idx: Int) {
        if (selectedIdx == -1) {
            // First selection - highlight
            selectedIdx = idx
            selectedBtn = puzzleButtons[idx]
            puzzleButtons[idx].background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE; cornerRadius = 16f
                setColor(Color.parseColor("#FFE082"))
                setStroke(4, Color.parseColor("#FF9800"))
            }
            SoundFx.playClick()

            val lang = SettingsManager.lang
            val name = scrambled[idx].label(lang)
            TtsManager.speak(name, lang)
        } else if (selectedIdx == idx) {
            // Deselect
            unselectPiece(idx)
            selectedIdx = -1
            selectedBtn = null
        } else {
            // Second selection - swap
            SoundFx.playClick()
            swapPieces(selectedIdx, idx)
            unselectPiece(selectedIdx)
            unselectPiece(idx)
            selectedIdx = -1
            selectedBtn = null
            moves++
            updateScore()
            refreshPuzzleGrid()

            if (isSolved()) onSolved()
        }
    }

    private fun unselectPiece(idx: Int) {
        val isCorrect = scrambled[idx] == reference[idx]
        puzzleButtons[idx].background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE; cornerRadius = 16f
            setColor(if (isCorrect) Color.parseColor("#C8E6C9") else Color.parseColor("#B3E5FC"))
            setStroke(3, if (isCorrect) Color.parseColor("#4CAF50") else Color.parseColor("#0288D1"))
        }
    }

    private fun swapPieces(a: Int, b: Int) {
        val temp = scrambled[a]
        scrambled[a] = scrambled[b]
        scrambled[b] = temp
    }

    private fun refreshPuzzleGrid() {
        for (i in scrambled.indices) {
            val isCorrect = scrambled[i] == reference[i]
            puzzleButtons[i].text = scrambled[i].emoji
            puzzleButtons[i].background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE; cornerRadius = 16f
                setColor(if (isCorrect) Color.parseColor("#C8E6C9") else Color.parseColor("#B3E5FC"))
                setStroke(3, if (isCorrect) Color.parseColor("#4CAF50") else Color.parseColor("#0288D1"))
            }
        }
    }

    private fun isSolved(): Boolean {
        for (i in reference.indices) {
            if (scrambled[i] != reference[i]) return false
        }
        return true
    }

    private fun updateScore() {
        val lang = SettingsManager.lang
        val correct = scrambled.zip(reference).count { (a, b) -> a == b }
        scoreText.text = if (lang == "en")
            "Round: ${round + 1} / $totalRounds  |  ✅ $correct / $pieceCount  |  Moves: $moves"
        else
            "Ronda: ${round + 1} / $totalRounds  |  ✅ $correct / $pieceCount  |  Movimientos: $moves"
    }

    private fun onSolved() {
        score++
        SoundFx.playCorrect()
        SoundFx.playStar()
        val lang = SettingsManager.lang

        for (btn in puzzleButtons) {
            btn.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE; cornerRadius = 16f
                setColor(Color.parseColor("#C8E6C9"))
                setStroke(3, Color.parseColor("#4CAF50"))
            }
        }

        for (picto in reference) {
            TtsManager.speak(picto.label(lang), lang)
        }

        TtsManager.speak(if (lang == "en") "Perfect! All pieces in place!" else "¡Perfecto! ¡Todas las piezas en su sitio!", lang)

        round++
        handler.postDelayed({ startRound() }, 2500)
    }

    private fun onWin() {
        SoundFx.playWin()
        val stars = when {
            score >= totalRounds -> 5; score >= totalRounds - 1 -> 4
            score >= totalRounds - 2 -> 3; score >= totalRounds - 3 -> 2; else -> 1
        }
        SettingsManager.setStars(this, "puzzle", stars)
        val lang = SettingsManager.lang
        TtsManager.speak(if (lang == "en") "You win!" else "¡Has ganado!", lang)

        android.app.AlertDialog.Builder(this)
            .setTitle(if (lang == "en") "🎉 You win! $stars ⭐" else "🎉 ¡Has ganado! $stars ⭐")
            .setMessage(if (lang == "en") "Puzzles solved: $score / $totalRounds"
            else "Puzles resueltos: $score / $totalRounds")
            .setPositiveButton(if (lang == "en") "Play again" else "Jugar otra vez") { _, _ ->
                score = 0; round = 0; startRound()
            }
            .setNegativeButton(if (lang == "en") "Back" else "Volver") { _, _ -> finish() }
            .setCancelable(false).show()
    }
}
