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
import com.aprendejugando.app.ui.games.GamesActivity
import com.aprendejugando.app.ui.practica.PracticeActivity
import com.aprendejugando.app.ui.routines.RoutinesActivity
import com.aprendejugando.app.ui.vocab.VocabActivity

class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SettingsManager.init(this)
        TtsManager.init(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
            gravity = Gravity.CENTER_HORIZONTAL
        }

        root.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 8)
            addView(TextView(this@MainActivity).apply {
                text = "😊"; textSize = 48f; setPadding(0, 0, 16, 0)
            })
            addView(TextView(this@MainActivity).apply {
                text = if (SettingsManager.lang == "en") "Learn Playing" else "Aprende Jugando"
                textSize = 36f; typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor("#009688"))
            })
        })

        root.addView(TextView(this).apply {
            text = if (SettingsManager.lang == "en") "Games and routines for your little one 🌟"
            else "Juegos y rutinas para tu pequeño 🌟"
            textSize = 18f; setTextColor(Color.parseColor("#546E7A"))
            setPadding(0, 0, 0, 24); gravity = Gravity.CENTER
        })

        val grid = GridLayout(this).apply {
            columnCount = 2; rowCount = 2; setPadding(24, 0, 24, 16)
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
            val idx = i
            grid.addView(makeCard(emojis[idx], labels[idx], colors[idx], intents[idx]))
        }

        root.addView(grid)

        root.addView(LinearLayout(this).apply {
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 24)
            addView(Button(this@MainActivity).apply {
                text = if (SettingsManager.lang == "en") "⚙️ Settings" else "⚙️ Ajustes"
                textSize = 18f; typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor("#009688"))
                isAllCaps = false
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE; cornerRadius = 32f
                    setColor(Color.parseColor("#E0F2F1"))
                    setStroke(2, Color.parseColor("#009688"))
                }
                setPadding(32, 16, 32, 16)
                setOnClickListener {
                    SoundFx.playClick()
                    startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
                }
            })
        })

        setContentView(root)
    }

    private fun makeCard(emoji: String, label: String, color: Int, intent: Intent): FrameLayout {
        return FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE; cornerRadius = 32f; setColor(color)
            }
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0; height = 220
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(12, 12, 12, 12)
            }

            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER
                )
                addView(TextView(this@MainActivity).apply {
                    text = emoji; textSize = 64f; gravity = Gravity.CENTER
                })
                addView(TextView(this@MainActivity).apply {
                    text = label; textSize = 22f
                    typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                })
            })
            setOnClickListener {
                SoundFx.playClick()
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        recreate()
    }
}
