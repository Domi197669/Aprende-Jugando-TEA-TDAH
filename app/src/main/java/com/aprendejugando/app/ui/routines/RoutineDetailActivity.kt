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

class RoutineDetailActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val routineId = intent.getStringExtra("routine_id") ?: "bathroom"
        val routine = VocabData.routines.firstOrNull { it.id == routineId } ?: VocabData.routines[0]
        val lang = SettingsManager.lang

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }

        root.addView(Ui.titleBar(this,
            "${routine.picto.emoji} ${routine.title(lang)}"
        ))

        val prompt = TextView(this).apply {
            text = if (lang == "en") "Follow these steps:" else "Sigue estos pasos:"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#009688"))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 8)
        }
        root.addView(prompt)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val stepsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 8, 32, 32)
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
                    cornerRadius = 24f
                    setColor(Color.WHITE)
                    setStroke(3, Color.parseColor("#00BCD4"))
                }
                setPadding(24, 16, 24, 16)
                val lp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 12) }
                layoutParams = lp
                isClickable = true
                isFocusable = true

                // Step number
                addView(TextView(this@RoutineDetailActivity).apply {
                    text = "$stepNum"
                    textSize = 28f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.parseColor("#009688"))
                    setPadding(0, 0, 16, 0)
                    gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(60, ViewGroup.LayoutParams.WRAP_CONTENT)
                })

                // Emoji
                addView(TextView(this@RoutineDetailActivity).apply {
                    text = step.picto.emoji
                    textSize = 56f
                    gravity = Gravity.CENTER
                    setPadding(8, 0, 16, 0)
                })

                // Text
                addView(TextView(this@RoutineDetailActivity).apply {
                    text = stepText
                    textSize = 22f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.parseColor("#263238"))
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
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
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            isAllCaps = false
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 32f
                setColor(Color.parseColor("#009688"))
            }
            setPadding(32, 16, 32, 16)
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 16, 0, 0) }
            layoutParams = lp
            setOnClickListener {
                SoundFx.playClick()
                speakAllSteps(routine, lang)
            }
        })

        scroll.addView(stepsLayout)
        root.addView(scroll)
        setContentView(root)
    }

    private fun speakAllSteps(routine: com.aprendejugando.app.core.Routine, lang: String) {
        val prefix = if (lang == "en") "Step" else "Paso"
        var delay = 0L
        for ((idx, step) in routine.steps.withIndex()) {
            val text = "$prefix ${idx + 1}: ${step.picto.label(lang)}"
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                TtsManager.speak(text, lang)
            }, delay)
            delay += 2000
        }
    }
}
