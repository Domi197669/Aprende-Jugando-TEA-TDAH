package com.aprendejugando.app.ui.vocab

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
import com.aprendejugando.app.core.VocabCategory
import com.aprendejugando.app.ui.BaseActivity
import com.aprendejugando.app.ui.Ui

class VocabActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val lang = SettingsManager.lang
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }

        root.addView(Ui.titleBar(this,
            if (lang == "en") "📖 Vocabulary" else "📖 Vocabulario"
        ))

        val grid = GridLayout(this).apply {
            columnCount = 3
            setPadding(24, 16, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        for (cat in VocabCategory.entries) {
            val stars = SettingsManager.getStars(this, "vocab_${cat.name}")
            grid.addView(makeCard(
                cat.icon.emoji,
                if (lang == "en") cat.en else cat.es,
                stars,
                Intent(this, VocabCategoryActivity::class.java).apply {
                    putExtra("category", cat.name)
                }
            ))
        }

        root.addView(grid)
        setContentView(root)
    }

    private fun makeCard(emoji: String, label: String, stars: Int, intent: Intent): FrameLayout {
        val colors = listOf(
            Color.parseColor("#2196F3"), Color.parseColor("#FF9800"),
            Color.parseColor("#4CAF50"), Color.parseColor("#9C27B0"),
            Color.parseColor("#E91E63"), Color.parseColor("#00BCD4"),
            Color.parseColor("#FF5722")
        )
        val color = colors[VocabCategory.entries.indexOf(
            VocabCategory.entries.find { (if (SettingsManager.lang == "en") it.en else it.es) == label }
        ).coerceIn(0, colors.size - 1)]

        return FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 32f
                setColor(color)
            }
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0; height = 180
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(10, 10, 10, 10)
            }
            addView(LinearLayout(this@VocabActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                addView(TextView(this@VocabActivity).apply {
                    text = emoji; textSize = 48f; gravity = Gravity.CENTER
                })
                addView(TextView(this@VocabActivity).apply {
                    text = label; textSize = 18f
                    typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                })
                if (stars > 0) {
                    addView(TextView(this@VocabActivity).apply {
                        text = Ui.starsRow(stars); textSize = 14f; gravity = Gravity.CENTER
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
