package com.aprendejugando.app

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
import com.aprendejugando.app.core.TtsManager
import com.aprendejugando.app.ui.BaseActivity
import com.aprendejugando.app.ui.SettingsActivity
import com.aprendejugando.app.ui.applySystemInsets
import com.aprendejugando.app.ui.dp
import com.aprendejugando.app.ui.games.GamesActivity
import com.aprendejugando.app.ui.gridCardHeightDp
import com.aprendejugando.app.ui.practica.PracticeActivity
import com.aprendejugando.app.ui.routines.RoutinesActivity
import com.aprendejugando.app.ui.screenWidthDp
import com.aprendejugando.app.ui.vocab.VocabActivity

class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            SettingsManager.init(this)
        } catch (_: Throwable) {
            // Se usan los valores por defecto si las preferencias están dañadas.
        }
        try {
            TtsManager.init(this)
        } catch (_: Throwable) {
            // La voz es opcional: nunca debe cerrar la app al arrancar.
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(16), dp(8), dp(16), dp(16))
        }

        // Cabecera
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(4))
            addView(TextView(this@MainActivity).apply {
                text = "😊"
                textSize = if (screenWidthDp >= 720) 52f else 40f
                setPadding(0, 0, dp(12), 0)
            })
            addView(TextView(this@MainActivity).apply {
                text = if (SettingsManager.lang == "en") "Learn Playing" else "Aprende Jugando"
                textSize = if (screenWidthDp >= 900) 34f else if (screenWidthDp >= 600) 30f else 26f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor("#009688"))
                maxLines = 1
            })
        })

        content.addView(TextView(this).apply {
            text = if (SettingsManager.lang == "en") "Games and routines for your little one 🌟"
            else "Juegos y rutinas para tu pequeño 🌟"
            textSize = 16f
            setTextColor(Color.parseColor("#546E7A"))
            setPadding(0, 0, 0, dp(12))
            gravity = Gravity.CENTER
        })

        val columns = if (screenWidthDp >= 900) 4 else 2
        val spacing = 6
        val cardHeight = gridCardHeightDp(
            itemCount = 4,
            columns = columns,
            verticalSpaceDp = 150,
            spacingDp = spacing,
            minHeightDp = 104,
            maxHeightDp = 200
        )

        val grid = GridLayout(this).apply {
            columnCount = columns
            setPadding(0, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val labels = arrayOf(
            if (SettingsManager.lang == "en") "Games" else "Juegos",
            if (SettingsManager.lang == "en") "Vocabulary" else "Vocabulario",
            if (SettingsManager.lang == "en") "Routines" else "Rutinas",
            if (SettingsManager.lang == "en") "Listen" else "Escuchar"
        )
        val emojis = arrayOf("🎮", "📖", "🛁", "🔊")
        val colors = intArrayOf(
            Color.parseColor("#FF9800"), Color.parseColor("#2196F3"),
            Color.parseColor("#4CAF50"), Color.parseColor("#9C27B0")
        )
        val intents = arrayOf(
            Intent(this, GamesActivity::class.java),
            Intent(this, VocabActivity::class.java),
            Intent(this, RoutinesActivity::class.java),
            Intent(this, PracticeActivity::class.java)
        )

        for (i in 0..3) {
            grid.addView(makeCard(
                emojis[i], labels[i], colors[i], intents[i],
                cardHeight, spacing
            ))
        }

        content.addView(grid)

        content.addView(LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(8))
            addView(Button(this@MainActivity).apply {
                text = if (SettingsManager.lang == "en") "⚙️ Settings" else "⚙️ Ajustes"
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor("#009688"))
                isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(24).toFloat()
                    setColor(Color.parseColor("#E0F2F1"))
                    setStroke(dp(2), Color.parseColor("#009688"))
                }
                setPadding(dp(28), dp(12), dp(28), dp(12))
                setOnClickListener {
                    SoundFx.playClick()
                    startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
                }
            })
        })

        scroll.addView(content, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(scroll)

        setContentView(root)
    }

    private fun makeCard(
        emoji: String,
        label: String,
        color: Int,
        intent: Intent,
        cardHeightDp: Int,
        spacingDp: Int
    ): FrameLayout {
        return FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24).toFloat()
                setColor(color)
            }
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(cardHeightDp)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(spacingDp), dp(spacingDp), dp(spacingDp), dp(spacingDp))
            }

            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(8), dp(8), dp(8))
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                addView(TextView(this@MainActivity).apply {
                    text = emoji
                    textSize = if (cardHeightDp >= 160) 56f else 44f
                    gravity = Gravity.CENTER
                })
                addView(TextView(this@MainActivity).apply {
                    text = label
                    textSize = if (cardHeightDp >= 160) 22f else 18f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    maxLines = 1
                })
            })
            setOnClickListener {
                SoundFx.playClick()
                startActivity(intent)
            }
        }
    }
}
