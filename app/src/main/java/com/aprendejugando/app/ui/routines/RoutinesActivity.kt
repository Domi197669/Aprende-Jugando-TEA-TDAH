package com.aprendejugando.app.ui.routines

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
import com.aprendejugando.app.core.VocabData
import com.aprendejugando.app.ui.BaseActivity
import com.aprendejugando.app.ui.Ui

class RoutinesActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val lang = SettingsManager.lang
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }

        root.addView(Ui.titleBar(this,
            if (lang == "en") "🛁 Routines" else "🛁 Rutinas"
        ))

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val grid = GridLayout(this).apply {
            columnCount = 2
            setPadding(24, 16, 24, 24)
        }

        val colors = listOf(
            Color.parseColor("#4CAF50"), Color.parseColor("#2196F3"),
            Color.parseColor("#FF9800"), Color.parseColor("#9C27B0"),
            Color.parseColor("#E91E63"), Color.parseColor("#00BCD4"),
            Color.parseColor("#8BC34A"), Color.parseColor("#FF5722")
        )

        for ((idx, routine) in VocabData.routines.withIndex()) {
            grid.addView(makeCard(
                routine.picto.emoji,
                routine.title(lang),
                colors[idx % colors.size],
                Intent(this, RoutineDetailActivity::class.java).apply {
                    putExtra("routine_id", routine.id)
                }
            ))
        }

        scroll.addView(grid)
        root.addView(scroll)
        setContentView(root)
    }

    private fun makeCard(emoji: String, title: String, color: Int, intent: Intent): FrameLayout {
        return FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 32f
                setColor(color)
            }
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0; height = 160
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(10, 10, 10, 10)
            }
            addView(LinearLayout(this@RoutinesActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                addView(TextView(this@RoutinesActivity).apply {
                    text = emoji; textSize = 48f; gravity = Gravity.CENTER
                })
                addView(TextView(this@RoutinesActivity).apply {
                    text = title; textSize = 18f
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
}
