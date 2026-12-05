package com.aprendejugando.app.ui.vocab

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
import com.aprendejugando.app.core.VocabCategory
import com.aprendejugando.app.core.VocabData
import com.aprendejugando.app.ui.BaseActivity
import com.aprendejugando.app.ui.Ui
import com.aprendejugando.app.ui.adaptiveColumns
import com.aprendejugando.app.ui.applySystemInsets
import com.aprendejugando.app.ui.dp
import com.aprendejugando.app.ui.isTablet

class VocabCategoryActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val catName = intent.getStringExtra("category") ?: "ANIMALS"
        val cat = try { VocabCategory.valueOf(catName) } catch (_: Exception) { VocabCategory.ANIMALS }
        val lang = SettingsManager.lang
        val items = VocabData.forCategory(cat.name.lowercase())

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            "${cat.icon.emoji} ${if (lang == "en") cat.en else cat.es}"
        ))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val columns = adaptiveColumns(
            minItemWidthDp = 110,
            horizontalPaddingDp = 16,
            maxColumns = 6
        )
        val cardHeight = if (isTablet) 132 else 112

        val grid = GridLayout(this).apply {
            columnCount = columns
            setPadding(dp(8), dp(4), dp(8), dp(16))
        }

        for (item in items) {
            grid.addView(makeCard(
                item.picto.emoji,
                item.picto.label(lang),
                item.picto,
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
        label: String,
        picto: com.aprendejugando.app.core.Picto,
        cardHeightDp: Int
    ): FrameLayout {
        return FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(18).toFloat()
                setColor(Color.parseColor("#FFFFFF"))
                setStroke(dp(2), Color.parseColor("#00BCD4"))
            }
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(cardHeightDp)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(5), dp(5), dp(5), dp(5))
            }

            addView(LinearLayout(this@VocabCategoryActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(4), dp(4), dp(4))
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                addView(TextView(this@VocabCategoryActivity).apply {
                    text = emoji
                    textSize = if (cardHeightDp >= 130) 40f else 34f
                    gravity = Gravity.CENTER
                })
                addView(TextView(this@VocabCategoryActivity).apply {
                    text = label
                    textSize = if (cardHeightDp >= 130) 15f else 13f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.parseColor("#263238"))
                    gravity = Gravity.CENTER
                    maxLines = 1
                    setPadding(0, dp(2), 0, 0)
                })
            })

            setOnClickListener {
                SoundFx.playClick()
                val lang = SettingsManager.lang
                TtsManager.speak(picto.label(lang), lang)
            }
        }
    }
}
