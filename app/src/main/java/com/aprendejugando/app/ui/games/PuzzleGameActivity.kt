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
    private var tileTextSize = 32f

    private val refButtons = mutableListOf<Button>()
    private val puzzleButtons = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🧩 Puzzle" else "🧩 Puzle"
        ))

        scoreText = TextView(this).apply {
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(2))
            maxLines = 2
        }
        root.addView(scoreText)

        instructionText = TextView(this).apply {
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#FF9800"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(6))
            maxLines = 2
        }
        root.addView(instructionText)

        // En vertical apilamos la referencia y el puzle para aprovechar todo el ancho.
        val portrait = screenHeightDp >= screenWidthDp
        val body = LinearLayout(this).apply {
            orientation = if (portrait) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        // Left/top: reference image
        val leftColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(6), 0, dp(6), dp(4))
            layoutParams = if (portrait) {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.45f)
            } else {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.42f)
            }
        }
        leftColumn.addView(TextView(this).apply {
            text = if (SettingsManager.lang == "en") "👆 This is how it should look:"
            else "👆 Así debe quedar:"
            textSize = 14f
            setTextColor(Color.parseColor("#546E7A"))
            gravity = Gravity.CENTER
            setPadding(0, dp(2), 0, dp(4))
            maxLines = 2
        })
        referenceGrid = GridLayout(this).apply {
            columnCount = gridSize
            setPadding(0, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER_HORIZONTAL }
        }
        leftColumn.addView(referenceGrid)
        body.addView(leftColumn)

        // Right/bottom: interactive puzzle
        val rightColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(6), 0, dp(6), dp(4))
            layoutParams = if (portrait) {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.55f)
            } else {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.58f)
            }
        }
        rightColumn.addView(TextView(this).apply {
            text = if (SettingsManager.lang == "en") "🔄 Tap two pieces to swap them:"
            else "🔄 Toca dos piezas para intercambiarlas:"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#009688"))
            gravity = Gravity.CENTER
            setPadding(0, dp(2), 0, dp(4))
            maxLines = 2
        })
        puzzleGrid = GridLayout(this).apply {
            columnCount = gridSize
            setPadding(0, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER_HORIZONTAL }
        }
        rightColumn.addView(puzzleGrid)
        body.addView(rightColumn)

        root.addView(body)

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
        val portrait = screenHeightDp >= screenWidthDp
        val bodyWidthDp = (screenWidthDp - 20).coerceAtLeast(200)

        val tileDp = if (portrait) {
            // Cada bloque ocupa ~45 % del alto disponible; usamos el más ajustado.
            val referenceHeightDp = ((screenHeightDp - 170) * 0.45f).coerceAtLeast(130f)
            val byWidth = ((bodyWidthDp - 16f) / gridSize - 4f).toInt()
            val byHeight = ((referenceHeightDp - 34f) / gridSize - 4f).toInt()
            minOf(byWidth, byHeight).coerceIn(34, 120)
        } else {
            val bodyHeightDp = (screenHeightDp - 150).coerceAtLeast(140)
            val leftWidthDp = bodyWidthDp * 0.42f
            val rightWidthDp = bodyWidthDp * 0.58f
            val byWidth = ((minOf(leftWidthDp, rightWidthDp) - 12f) / gridSize - 4f).toInt()
            val byHeight = ((bodyHeightDp - 56f) / gridSize - 4f).toInt()
            minOf(byWidth, byHeight).coerceIn(34, 120)
        }

        tileSize = dp(tileDp)
        tileTextSize = (tileDp * 0.42f).coerceIn(20f, 52f)
    }

    private fun buildReferenceGrid() {
        referenceGrid.removeAllViews()
        refButtons.clear()
        for (i in reference.indices) {
            val btn = Button(this).apply {
                text = reference[i].emoji
                textSize = tileTextSize
                gravity = Gravity.CENTER
                isAllCaps = false
                minWidth = 0
                minHeight = 0
                setPadding(0, 0, 0, 0)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(12).toFloat()
                    setColor(Color.parseColor("#E0E0E0"))
                    setStroke(dp(2), Color.parseColor("#BDBDBD"))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = tileSize
                    height = tileSize
                    setMargins(dp(2), dp(2), dp(2), dp(2))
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
                textSize = tileTextSize
                gravity = Gravity.CENTER
                isAllCaps = false
                minWidth = 0
                minHeight = 0
                setPadding(0, 0, 0, 0)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(12).toFloat()
                    setColor(Color.parseColor("#B3E5FC"))
                    setStroke(dp(2), Color.parseColor("#0288D1"))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = tileSize
                    height = tileSize
                    setMargins(dp(2), dp(2), dp(2), dp(2))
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
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(12).toFloat()
                setColor(Color.parseColor("#FFE082"))
                setStroke(dp(3), Color.parseColor("#FF9800"))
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
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(12).toFloat()
            setColor(if (isCorrect) Color.parseColor("#C8E6C9") else Color.parseColor("#B3E5FC"))
            setStroke(dp(2), if (isCorrect) Color.parseColor("#4CAF50") else Color.parseColor("#0288D1"))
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
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(12).toFloat()
                setColor(if (isCorrect) Color.parseColor("#C8E6C9") else Color.parseColor("#B3E5FC"))
                setStroke(dp(2), if (isCorrect) Color.parseColor("#4CAF50") else Color.parseColor("#0288D1"))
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
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(12).toFloat()
                setColor(Color.parseColor("#C8E6C9"))
                setStroke(dp(2), Color.parseColor("#4CAF50"))
            }
        }

        TtsManager.speak(
            if (lang == "en") "Perfect! All the pieces are in place!"
            else "¡Perfecto! ¡Todas las piezas están en su sitio!",
            lang
        )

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
