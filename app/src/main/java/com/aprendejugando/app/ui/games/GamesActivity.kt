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
import com.aprendejugando.app.ui.applySystemInsets
import com.aprendejugando.app.ui.dp
import com.aprendejugando.app.ui.gridCardHeightDp
import com.aprendejugando.app.ui.screenWidthDp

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
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            if (lang == "en") "🎮 Games" else "🎮 Juegos"
        ))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(4), dp(8), dp(16))
        }

        val columns = when {
            screenWidthDp >= 1000 -> 6
            screenWidthDp >= 600 -> 3
            else -> 2
        }
        val spacing = 5
        val cardHeight = gridCardHeightDp(
            itemCount = games.size,
            columns = columns,
            verticalSpaceDp = 110,
            spacingDp = spacing,
            minHeightDp = 96,
            maxHeightDp = 190
        )

        val grid = GridLayout(this).apply {
            columnCount = columns
            setPadding(0, 0, 0, 0)
        }

        for (g in games) {
            val stars = SettingsManager.getStars(this, g.key)
            grid.addView(makeGameCard(
                g.emoji,
                if (lang == "en") g.en else g.es,
                g.color, stars,
                Intent(this, g.cls),
                cardHeight,
                spacing
            ))
        }

        content.addView(grid, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        scroll.addView(content, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(scroll)
        setContentView(root)
    }

    private fun makeGameCard(
        emoji: String,
        label: String,
        color: Int,
        stars: Int,
        intent: Intent,
        cardHeightDp: Int,
        spacingDp: Int
    ): FrameLayout {
        return FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(22).toFloat()
                setColor(color)
            }
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(cardHeightDp)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(spacingDp), dp(spacingDp), dp(spacingDp), dp(spacingDp))
            }

            addView(LinearLayout(this@GamesActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(6), dp(8), dp(6))
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                addView(TextView(this@GamesActivity).apply {
                    text = emoji
                    textSize = if (cardHeightDp >= 150) 48f else 38f
                    gravity = Gravity.CENTER
                })
                addView(TextView(this@GamesActivity).apply {
                    text = label
                    textSize = if (cardHeightDp >= 150) 19f else 16f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    maxLines = 1
                })
                if (stars > 0) {
                    addView(TextView(this@GamesActivity).apply {
                        text = Ui.starsRow(stars)
                        textSize = if (cardHeightDp >= 150) 15f else 12f
                        gravity = Gravity.CENTER
                        setPadding(0, dp(2), 0, 0)
                        maxLines = 1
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
