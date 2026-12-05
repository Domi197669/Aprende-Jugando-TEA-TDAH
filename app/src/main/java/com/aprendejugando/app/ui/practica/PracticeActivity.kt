package com.aprendejugando.app.ui.practica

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
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "🔊 Listen & Learn" else "🔊 Escucha y Aprende"
        ))

        // Category filter bar (scrollable horizontally so it never overflows)
        categoryBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(2), dp(8), dp(2))
        }
        val categoryScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        categoryScroll.addView(categoryBar)
        root.addView(categoryScroll)

        buildCategoryBar()

        val columns = adaptiveColumns(
            minItemWidthDp = 100,
            horizontalPaddingDp = 16,
            maxColumns = 8
        )
        val cardHeight = if (isTablet) 124 else 104

        grid = GridLayout(this).apply {
            columnCount = columns
            setPadding(dp(8), dp(4), dp(8), dp(12))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        scroll.addView(grid, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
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
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                isAllCaps = false
                val selected = currentCategory == key
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(18).toFloat()
                    setColor(if (selected) Color.parseColor("#009688") else Color.parseColor("#90A4AE"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)
                ).apply { setMargins(dp(3), 0, dp(3), 0) }
                setPadding(dp(14), 0, dp(14), 0)
                minWidth = 0
                minHeight = 0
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

        val cardHeight = if (isTablet) 124 else 104

        for (item in items) {
            val card = FrameLayout(this).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(16).toFloat()
                    setColor(Color.WHITE)
                    setStroke(dp(2), Color.parseColor("#00BCD4"))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(cardHeight)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }

                addView(LinearLayout(this@PracticeActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(2), dp(4), dp(2), dp(4))
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                    )
                    addView(TextView(this@PracticeActivity).apply {
                        text = item.picto.emoji
                        textSize = if (cardHeight >= 120) 38f else 32f
                        gravity = Gravity.CENTER
                    })
                    addView(TextView(this@PracticeActivity).apply {
                        text = item.picto.label(lang)
                        textSize = if (cardHeight >= 120) 13f else 11f
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(Color.parseColor("#263238"))
                        gravity = Gravity.CENTER
                        maxLines = 1
                    })
                })

                setOnClickListener {
                    SoundFx.playClick()
                    TtsManager.speakPicto(item.picto, lang)

                    // Visual feedback
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(16).toFloat()
                        setColor(Color.parseColor("#E0F2F1"))
                        setStroke(dp(3), Color.parseColor("#009688"))
                    }
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        background = GradientDrawable().apply {
                            shape = GradientDrawable.RECTANGLE
                            cornerRadius = dp(16).toFloat()
                            setColor(Color.WHITE)
                            setStroke(dp(2), Color.parseColor("#00BCD4"))
                        }
                    }, 300)
                }
            }
            grid.addView(card)
        }
    }
}
