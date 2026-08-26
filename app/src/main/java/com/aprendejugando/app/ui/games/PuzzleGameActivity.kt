package com.aprendejugando.app.ui.games

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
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

    private lateinit var grid: GridLayout
    private lateinit var targetView: TextView
    private lateinit var scoreText: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var score = 0
    private var round = 0
    private var totalRounds = 0
    private val gridSize get() = if (SettingsManager.level == 1) 2 else 3
    private var currentPicto: Picto = Picto.APPLE
    private var tiles = mutableListOf<String>()
    private var emptyIndex = -1
    private var moves = 0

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
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 8)
        }
        root.addView(scoreText)

        targetView = TextView(this).apply {
            textSize = 80f; gravity = Gravity.CENTER; setPadding(0, 8, 0, 4)
        }
        root.addView(targetView)

        root.addView(TextView(this).apply {
            text = if (SettingsManager.lang == "en") "Slide to complete!" else "¡Desliza para completar!"
            textSize = 18f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#546E7A"))
            gravity = Gravity.CENTER; setPadding(0, 4, 0, 8)
        })

        grid = GridLayout(this).apply {
            columnCount = gridSize; setPadding(48, 0, 48, 16)
        }
        val scrollPuzzle = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
            isFillViewport = true
        }
        val frameCenter = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ).apply {
                gravity = Gravity.CENTER
            }
        }
        frameCenter.addView(grid)
        scrollPuzzle.addView(frameCenter)
        root.addView(scrollPuzzle)

        setContentView(root)
        totalRounds = if (SettingsManager.level == 1) 5 else 8
        startRound()
    }

    private fun startRound() {
        if (round >= totalRounds) { onWin(); return }

        val pool = VocabData.forCategory("objects").map { it.picto } +
                VocabData.forCategory("animals").map { it.picto } +
                VocabData.forCategory("food").map { it.picto }
        currentPicto = pool.random()
        targetView.text = currentPicto.emoji
        val lang = SettingsManager.lang
        TtsManager.speakPicto(currentPicto, lang)

        val n = gridSize * gridSize
        tiles.clear()
        for (i in 1 until n) tiles.add("$i")
        tiles.add("")

        emptyIndex = tiles.indexOf("")
        repeat(50 + round * 20) {
            val neighbors = getNeighbors(emptyIndex, gridSize)
            val swap = neighbors.random()
            tiles[emptyIndex] = tiles[swap].also { tiles[swap] = tiles[emptyIndex] }
            emptyIndex = swap
        }

        val solved = (1 until n).map { "$it" } + ""
        if (tiles == solved && n > 1) {
            val a = tiles.indexOfFirst { it.isNotEmpty() }
            val neighborsA = getNeighbors(a, gridSize)
            val b = neighborsA.firstOrNull { tiles[it].isNotEmpty() }
            if (b != null) {
                tiles[a] = tiles[b].also { tiles[b] = tiles[a] }
            }
        }

        emptyIndex = tiles.indexOf("")
        moves = 0
        buildGrid()
        updateScore()
    }

    private fun getNeighbors(idx: Int, cols: Int): List<Int> {
        val r = idx / cols; val c = idx % cols
        val result = mutableListOf<Int>()
        if (r > 0) result.add(idx - cols)
        if (r < cols - 1) result.add(idx + cols)
        if (c > 0) result.add(idx - 1)
        if (c < cols - 1) result.add(idx + 1)
        return result
    }

    private fun buildGrid() {
        grid.removeAllViews()
        val metrics = resources.displayMetrics
        val totalWidth = (metrics.widthPixels * 0.65f).toInt()
        val totalHeight = (metrics.heightPixels * 0.75f).toInt()
        val tileSizeW = totalWidth / gridSize
        val tileSizeH = totalHeight / gridSize
        val tileSize = minOf(tileSizeW, tileSizeH, 220)

        for (i in tiles.indices) {
            if (tiles[i].isEmpty()) {
                val emptyView = View(this)
                emptyView.setBackgroundColor(Color.parseColor("#E0E0E0"))
                emptyView.layoutParams = GridLayout.LayoutParams().apply {
                    width = tileSize; height = tileSize; setMargins(2, 2, 2, 2)
                }
                grid.addView(emptyView)
            } else {
                val btn = Button(this).apply {
                    text = tiles[i]; textSize = 32f; typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE); isAllCaps = false
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE; cornerRadius = 16f
                        setColor(Color.parseColor("#00BCD4"))
                    }
                    setOnClickListener { onTileClicked(i) }
                }
                btn.layoutParams = GridLayout.LayoutParams().apply {
                    width = tileSize; height = tileSize; setMargins(2, 2, 2, 2)
                }
                grid.addView(btn)
            }
        }
    }

    private fun onTileClicked(idx: Int) {
        if (idx !in getNeighbors(emptyIndex, gridSize)) return

        SoundFx.playClick()
        tiles[emptyIndex] = tiles[idx].also { tiles[idx] = tiles[emptyIndex] }
        emptyIndex = idx
        moves++
        buildGrid()
        updateScore()

        if (isSolved()) onSolved()
    }

    private fun isSolved(): Boolean {
        val n = gridSize * gridSize
        for (i in 0 until n - 1) {
            if (tiles[i] != "${i + 1}") return false
        }
        return tiles[n - 1] == ""
    }

    private fun updateScore() {
        val lang = SettingsManager.lang
        scoreText.text = if (lang == "en") "Round: ${round + 1} / $totalRounds  |  Moves: $moves"
        else "Ronda: ${round + 1} / $totalRounds  |  Movimientos: $moves"
    }

    private fun onSolved() {
        score++
        SoundFx.playCorrect()
        val lang = SettingsManager.lang
        TtsManager.speakPicto(currentPicto, lang)
        TtsManager.speak(if (lang == "en") "Perfect!" else "¡Perfecto!", lang)
        round++
        handler.postDelayed({ startRound() }, 1200)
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
