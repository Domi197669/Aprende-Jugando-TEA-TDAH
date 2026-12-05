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
import com.aprendejugando.app.ui.applySystemInsets
import com.aprendejugando.app.ui.dp
import com.aprendejugando.app.ui.gridCardHeightDp
import com.aprendejugando.app.ui.screenWidthDp

class VocabActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val lang = SettingsManager.lang
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            if (lang == "en") "📖 Vocabulary" else "📖 Vocabulario"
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
            screenWidthDp >= 1000 -> 7
            screenWidthDp >= 700 -> 4
            else -> 3
        }
        val spacing = 5
        val cardHeight = gridCardHeightDp(
            itemCount = VocabCategory.entries.size,
            columns = columns,
            verticalSpaceDp = 100,
            spacingDp = spacing,
            minHeightDp = 100,
            maxHeightDp = 190
        )

        val grid = GridLayout(this).apply {
            columnCount = columns
            setPadding(0, 0, 0, 0)
        }

        for ((idx, cat) in VocabCategory.entries.withIndex()) {
            val stars = SettingsManager.getStars(this, "vocab_${cat.name}")
            grid.addView(makeCard(
                idx,
                cat.icon.emoji,
                if (lang == "en") cat.en else cat.es,
                stars,
                Intent(this, VocabCategoryActivity::class.java).apply {
                    putExtra("category", cat.name)
                },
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

    private fun makeCard(
        colorIndex: Int,
        emoji: String,
        label: String,
        stars: Int,
        intent: Intent,
        cardHeightDp: Int,
        spacingDp: Int
    ): FrameLayout {
        val colors = listOf(
            Color.parseColor("#2196F3"), Color.parseColor("#FF9800"),
            Color.parseColor("#4CAF50"), Color.parseColor("#9C27B0"),
            Color.parseColor("#E91E63"), Color.parseColor("#00BCD4"),
            Color.parseColor("#FF5722")
        )
        val color = colors[colorIndex % colors.size]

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

            addView(LinearLayout(this@VocabActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), dp(6), dp(8), dp(6))
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                addView(TextView(this@VocabActivity).apply {
                    text = emoji
                    textSize = if (cardHeightDp >= 150) 44f else 36f
                    gravity = Gravity.CENTER
                })
                addView(TextView(this@VocabActivity).apply {
                    text = label
                    textSize = if (cardHeightDp >= 150) 18f else 15f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    maxLines = 1
                })
                if (stars > 0) {
                    addView(TextView(this@VocabActivity).apply {
                        text = Ui.starsRow(stars)
                        textSize = if (cardHeightDp >= 150) 14f else 11f
                        gravity = Gravity.CENTER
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
