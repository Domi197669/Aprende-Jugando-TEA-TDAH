package com.aprendejugando.app.ui.games

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import com.aprendejugando.app.core.SettingsManager
import com.aprendejugando.app.core.SoundFx
import com.aprendejugando.app.ui.BaseActivity
import com.aprendejugando.app.ui.Ui

class GamesActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val lang = SettingsManager.lang

        data class GameInfo(
            val emoji: String,
            val es: String,
            val en: String,
            val color: Int,
            val cls: Class<*>,
            val key: String
        )

        val games = listOf(
            GameInfo("🧠", "Memoria", "Memory", Color.parseColor("#9C27B0"), MemoryGameActivity::class.java, "memory"),
            GameInfo("🔗", "Emparejar", "Match", Color.parseColor("#2196F3"), MatchGameActivity::class.java, "match"),
            GameInfo("🔢", "Contar", "Count", Color.parseColor("#4CAF50"), CountGameActivity::class.java, "count"),
            GameInfo("😊", "Emociones", "Emotions", Color.parseColor("#E91E63"), EmotionsGameActivity::class.java, "emotions"),
            GameInfo("🔁", "Secuencias", "Sequences", Color.parseColor("#FF9800"), SequenceGameActivity::class.java, "sequence"),
            GameInfo("🧩", "Puzle", "Puzzle", Color.parseColor("#00BCD4"), PuzzleGameActivity::class.java, "puzzle")
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }

        root.addView(Ui.titleBar(this,
            if (lang == "en") "🎮 Games" else "🎮 Juegos"
        ))

        val grid = GridLayout(this).apply {
            columnCount = 3
            rowCount = 2
            setPadding(24, 16, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        for (g in games) {
            val stars = SettingsManager.getStars(this, g.key)
            grid.addView(makeGameCard(g.emoji,
                if (lang == "en") g.en else g.es,
                g.color, stars,
                Intent(this, g.cls)
            ))
        }

        root.addView(grid)
        setContentView(root)
    }

    private fun makeGameCard(emoji: String, label: String, color: Int, stars: Int, intent: Intent): FrameLayout {
        return FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 32f
                setColor(color)
            }
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = 200
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(10, 10, 10, 10)
            }

            addView(LinearLayout(this@GamesActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                addView(TextView(this@GamesActivity).apply {
                    text = emoji
                    textSize = 52f
                    gravity = Gravity.CENTER
                })
                addView(TextView(this@GamesActivity).apply {
                    text = label
                    textSize = 20f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                })
                if (stars > 0) {
                    addView(TextView(this@GamesActivity).apply {
                        text = Ui.starsRow(stars)
                        textSize = 16f
                        gravity = Gravity.CENTER
                        setPadding(0, 4, 0, 0)
                    })
                }
            })

            setOnClickListener {
                SoundFx.playClick()
                startActivity(intent)
            }
        }
    }
}
