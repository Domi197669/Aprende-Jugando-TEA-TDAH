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
import com.aprendejugando.app.ui.applySystemInsets
import com.aprendejugando.app.ui.dp
import com.aprendejugando.app.ui.isTablet
import com.aprendejugando.app.ui.screenWidthDp

class RoutinesActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val lang = SettingsManager.lang
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            if (lang == "en") "🛁 Routines" else "🛁 Rutinas"
        ))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val columns = when {
            screenWidthDp >= 1000 -> 4
            screenWidthDp >= 600 -> 3
            else -> 2
        }
        val cardHeight = if (isTablet) 140 else 116

        val grid = GridLayout(this).apply {
            columnCount = columns
            setPadding(dp(8), dp(4), dp(8), dp(16))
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
                },
                cardHeight
            ))
        }

        scroll.addView(grid, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(scroll)
        setContentView(root)
    }

    private fun makeCard(
        emoji: String,
        title: String,
        color: Int,
        intent: Intent,
        cardHeightDp: Int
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
                setMargins(dp(6), dp(6), dp(6), dp(6))
            }
            addView(LinearLayout(this@RoutinesActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(6), dp(8), dp(6))
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                addView(TextView(this@RoutinesActivity).apply {
                    text = emoji
                    textSize = if (cardHeightDp >= 130) 44f else 36f
                    gravity = Gravity.CENTER
                })
                addView(TextView(this@RoutinesActivity).apply {
                    text = title
                    textSize = if (cardHeightDp >= 130) 17f else 15f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    maxLines = 2
                })
            })
            setOnClickListener {
                SoundFx.playClick()
                startActivity(intent)
            }
        }
    }
}
