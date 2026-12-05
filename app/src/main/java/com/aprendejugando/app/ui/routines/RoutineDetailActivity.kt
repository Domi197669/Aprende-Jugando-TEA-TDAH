package com.aprendejugando.app.ui.routines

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

class RoutineDetailActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val routineId = intent.getStringExtra("routine_id") ?: "bathroom"
        val routine = VocabData.routines.firstOrNull { it.id == routineId } ?: VocabData.routines[0]
        val lang = SettingsManager.lang
        val horizontalPadding = if (isTablet) 64 else 24

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            "${routine.picto.emoji} ${routine.title(lang)}"
        ))

        val prompt = TextView(this).apply {
            text = if (lang == "en") "Follow these steps:" else "Sigue estos pasos:"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#009688"))
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(4), dp(16), dp(8))
        }
        root.addView(prompt)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val stepsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(horizontalPadding), dp(4), dp(horizontalPadding), dp(24))
        }

        for ((idx, step) in routine.steps.withIndex()) {
            val stepNum = idx + 1
            val stepLabel = step.picto.label(lang)
            val stepText = if (lang == "en") "$stepNum. ${step.picto.en}"
            else "$stepNum. ${step.picto.es}"

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(18).toFloat()
                    setColor(Color.WHITE)
                    setStroke(dp(2), Color.parseColor("#00BCD4"))
                }
                setPadding(dp(16), dp(10), dp(16), dp(10))
                val lp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, dp(10)) }
                layoutParams = lp
                isClickable = true
                isFocusable = true

                // Step number
                addView(TextView(this@RoutineDetailActivity).apply {
                    text = "$stepNum"
                    textSize = 24f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.parseColor("#009688"))
                    setPadding(0, 0, dp(12), 0)
                    gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(
                        dp(40), ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                })

                // Emoji
                addView(TextView(this@RoutineDetailActivity).apply {
                    text = step.picto.emoji
                    textSize = if (isTablet) 52f else 44f
                    gravity = Gravity.CENTER
                    setPadding(dp(4), 0, dp(12), 0)
                })

                // Text
                addView(TextView(this@RoutineDetailActivity).apply {
                    text = stepText
                    textSize = if (isTablet) 22f else 19f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.parseColor("#263238"))
                    layoutParams = LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                })

                setOnClickListener {
                    SoundFx.playClick()
                    TtsManager.speak(stepLabel, lang)
                }
            }

            stepsLayout.addView(card)
        }

        // Speak all button
        stepsLayout.addView(Button(this).apply {
            text = if (lang == "en") "🔊 Read all steps" else "🔊 Leer todos los pasos"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            isAllCaps = false
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24).toFloat()
                setColor(Color.parseColor("#009688"))
            }
            setPadding(dp(24), dp(12), dp(24), dp(12))
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(12), 0, 0) }
            layoutParams = lp
            setOnClickListener {
                SoundFx.playClick()
                speakAllSteps(routine, lang)
            }
        })

        scroll.addView(stepsLayout, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(scroll)
        setContentView(root)
    }

    private fun speakAllSteps(routine: com.aprendejugando.app.core.Routine, lang: String) {
        val prefix = if (lang == "en") "Step" else "Paso"
        // Una sola frase: todas las instrucciones se escuchan seguidas y sin cortes.
        val text = routine.steps.mapIndexed { idx, step ->
            "$prefix ${idx + 1}: ${step.picto.label(lang)}."
        }.joinToString(" ")
        TtsManager.speak(text, lang)
    }
}
