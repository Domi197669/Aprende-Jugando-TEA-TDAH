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

        root.addView(Ui.titleBar(this,
            "${cat.icon.emoji} ${if (lang == "en") cat.en else cat.es}"
        ))

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val grid = GridLayout(this).apply {
            columnCount = 3
            setPadding(16, 8, 16, 16)
        }

        for (item in items) {
            grid.addView(makeCard(item.picto.emoji, item.picto.label(lang), item.picto))
        }

        scroll.addView(grid)
        root.addView(scroll)
        setContentView(root)
    }

    private fun makeCard(emoji: String, label: String, picto: com.aprendejugando.app.core.Picto): FrameLayout {
        return FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(Color.parseColor("#FFFFFF"))
                setStroke(3, Color.parseColor("#00BCD4"))
            }
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0; height = 160
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(8, 8, 8, 8)
            }

            addView(LinearLayout(this@VocabCategoryActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                addView(TextView(this@VocabCategoryActivity).apply {
                    text = emoji; textSize = 52f; gravity = Gravity.CENTER
                })
                addView(TextView(this@VocabCategoryActivity).apply {
                    text = label; textSize = 16f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.parseColor("#263238"))
                    gravity = Gravity.CENTER
                    setPadding(0, 4, 0, 0)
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
