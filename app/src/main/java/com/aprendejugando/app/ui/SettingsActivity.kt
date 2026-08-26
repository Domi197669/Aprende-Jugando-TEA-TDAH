package com.aprendejugando.app.ui

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.aprendejugando.app.core.SettingsManager

class SettingsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "Settings" else "Ajustes"
        ))

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 24, 48, 24)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        content.addView(makeSectionLabel(
            if (SettingsManager.lang == "en") "🗣 Language" else "🗣 Idioma"
        ))
        val langRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
        }
        langRow.addView(langButton("🇪🇸 Español", SettingsManager.lang == "es") {
            SettingsManager.setLang(this@SettingsActivity, "es"); recreate()
        })
        langRow.addView(langButton("🇬🇧 English", SettingsManager.lang == "en") {
            SettingsManager.setLang(this@SettingsActivity, "en"); recreate()
        })
        content.addView(langRow)
        content.addView(makeSpacer())

        content.addView(makeSectionLabel(
            if (SettingsManager.lang == "en") "📐 Level" else "📐 Nivel"
        ))
        val lvlRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
        }
        lvlRow.addView(langButton(
            if (SettingsManager.lang == "en") "1️⃣ Level 1 (3-6)" else "1️⃣ Nivel 1 (3-6)",
            SettingsManager.level == 1
        ) { SettingsManager.setLevel(this@SettingsActivity, 1); recreate() })
        lvlRow.addView(langButton(
            if (SettingsManager.lang == "en") "2️⃣ Level 2 (6-10)" else "2️⃣ Nivel 2 (6-10)",
            SettingsManager.level == 2
        ) { SettingsManager.setLevel(this@SettingsActivity, 2); recreate() })
        content.addView(lvlRow)
        content.addView(makeSpacer())

        content.addView(makeSectionLabel(
            if (SettingsManager.lang == "en") "🔊 Sound" else "🔊 Sonido"
        ))
        val soundRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
        }
        soundRow.addView(langButton(
            if (SettingsManager.lang == "en") "🔊 On" else "🔊 Activado",
            SettingsManager.soundOn
        ) { SettingsManager.setSound(this@SettingsActivity, true); recreate() })
        soundRow.addView(langButton(
            if (SettingsManager.lang == "en") "🔇 Off" else "🔇 Desactivado",
            !SettingsManager.soundOn
        ) { SettingsManager.setSound(this@SettingsActivity, false); recreate() })
        content.addView(soundRow)
        content.addView(makeSpacer())

        content.addView(TextView(this).apply {
            text = "⭐ " + (if (SettingsManager.lang == "en") "Earn stars by playing games!"
            else "¡Gana estrellas jugando!")
            textSize = 18f; setTextColor(Color.parseColor("#FF9800")); gravity = Gravity.CENTER
        })

        root.addView(content)
        setContentView(root)
    }

    private fun makeSectionLabel(text: String): TextView {
        return TextView(this).apply {
            this.text = text; textSize = 22f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            setPadding(0, 16, 0, 12); gravity = Gravity.CENTER
        }
    }

    private fun makeSpacer(): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 24
            )
        }
    }

    private fun langButton(text: String, selected: Boolean, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text; textSize = 18f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE); isAllCaps = false
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE; cornerRadius = 32f
                setColor(if (selected) Color.parseColor("#009688") else Color.parseColor("#90A4AE"))
            }
            layoutParams = LinearLayout.LayoutParams(0, 120, 1f).apply {
                setMargins(12, 0, 12, 0)
            }
            setOnClickListener { onClick() }
        }
    }
}
