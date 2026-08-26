package com.aprendejugando.app.ui.practica

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import com.aprendejugando.app.core.Picto
import com.aprendejugando.app.core.SettingsManager
import com.aprendejugando.app.core.SoundFx
import com.aprendejugando.app.core.TtsManager
import com.aprendejugando.app.core.VocabCategory
import com.aprendejugando.app.core.VocabData
import com.aprendejugando.app.ui.BaseActivity
import com.aprendejugando.app.ui.Ui

class PracticeActivity : BaseActivity() {

    private lateinit var grid: GridLayout
    private lateinit var categoryBar: LinearLayout
    private var currentCategory = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🔊 Listen & Learn" else "🔊 Escucha y Aprende"
        ))

        // Category filter bar
        categoryBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(12, 4, 12, 4)
        }
        root.addView(categoryBar)

        buildCategoryBar()

        grid = GridLayout(this).apply {
            columnCount = 4
            setPadding(16, 8, 16, 16)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        scroll.addView(grid)
        root.addView(scroll)

        setContentView(root)
        showItems("all")
    }

    private fun buildCategoryBar() {
        categoryBar.removeAllViews()
        val lang = SettingsManager.lang
        val allLabel = if (lang == "en") "All" else "Todos"

        val items = mutableListOf<Pair<String, String>>()
        items.add("all" to allLabel)
        for (cat in VocabCategory.entries) {
            items.add(cat.name.lowercase() to "${cat.icon.emoji} ${if (lang == "en") cat.en else cat.es}")
        }

        for ((key, label) in items) {
            categoryBar.addView(Button(this).apply {
                text = label
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                isAllCaps = false
                val selected = currentCategory == key
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 24f
                    setColor(if (selected) Color.parseColor("#009688") else Color.parseColor("#90A4AE"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, 70
                ).apply { setMargins(4, 0, 4, 0) }
                setPadding(16, 0, 16, 0)
                setOnClickListener {
                    currentCategory = key
                    SoundFx.playClick()
                    buildCategoryBar()
                    showItems(key)
                }
            })
        }
    }

    private fun showItems(category: String) {
        val lang = SettingsManager.lang
        grid.removeAllViews()

        val items = if (category == "all") {
            VocabCategory.entries.flatMap { VocabData.forCategory(it.name.lowercase()) }
        } else {
            VocabData.forCategory(category)
        }

        for (item in items) {
            val card = FrameLayout(this).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 20f
                    setColor(Color.WHITE)
                    setStroke(2, Color.parseColor("#00BCD4"))
                }
                val size = (resources.displayMetrics.widthPixels - 100) / 4
                layoutParams = GridLayout.LayoutParams().apply {
                    width = size; height = size
                    setMargins(6, 6, 6, 6)
                }

                addView(LinearLayout(this@PracticeActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                    )
                    addView(TextView(this@PracticeActivity).apply {
                        text = item.picto.emoji; textSize = 44f; gravity = Gravity.CENTER
                    })
                    addView(TextView(this@PracticeActivity).apply {
                        text = item.picto.label(lang); textSize = 13f
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(Color.parseColor("#263238"))
                        gravity = Gravity.CENTER
                    })
                })

                setOnClickListener {
                    SoundFx.playClick()
                    TtsManager.speakPicto(item.picto, lang)

                    // Visual feedback
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 20f
                        setColor(Color.parseColor("#E0F2F1"))
                        setStroke(3, Color.parseColor("#009688"))
                    }
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        background = GradientDrawable().apply {
                            shape = GradientDrawable.RECTANGLE
                            cornerRadius = 20f
                            setColor(Color.WHITE)
                            setStroke(2, Color.parseColor("#00BCD4"))
                        }
                    }, 300)
                }
            }
            grid.addView(card)
        }
    }
}
