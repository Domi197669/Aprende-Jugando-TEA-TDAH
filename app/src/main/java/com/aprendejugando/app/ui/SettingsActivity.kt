package com.aprendejugando.app.ui

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.aprendejugando.app.core.SettingsManager
import com.aprendejugando.app.ui.applySystemInsets
import com.aprendejugando.app.ui.dp
import com.aprendejugando.app.ui.isTablet
import com.aprendejugando.app.ui.screenWidthDp

class SettingsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF7E6"))
        }
        applySystemInsets(root)

        root.addView(Ui.titleBar(this,
            if (SettingsManager.lang == "en") "Settings" else "Ajustes"
        ))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val horizontalPadding = when {
            screenWidthDp >= 900 -> 96
            isTablet -> 64
            else -> 16
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(horizontalPadding), dp(8), dp(horizontalPadding), dp(24))
        }

        content.addView(makeSectionLabel(
            if (SettingsManager.lang == "en") "🗣 Language" else "🗣 Idioma"
        ))
        // En cualquier teléfono (vertical u horizontal) los recuadros van a ancho completo.
        val stacked = !isTablet
        val langRow = LinearLayout(this).apply {
            orientation = if (stacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        langRow.addView(langButton("🇪🇸 Español", SettingsManager.lang == "es", stacked) {
            SettingsManager.setLang(this@SettingsActivity, "es"); recreate()
        })
        langRow.addView(langButton("🇬🇧 English", SettingsManager.lang == "en", stacked) {
            SettingsManager.setLang(this@SettingsActivity, "en"); recreate()
        })
        content.addView(langRow)
        content.addView(makeSpacer())

        content.addView(makeSectionLabel(
            if (SettingsManager.lang == "en") "📐 Level" else "📐 Nivel"
        ))
        val lvlRow = LinearLayout(this).apply {
            orientation = if (stacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        lvlRow.addView(langButton(
            if (SettingsManager.lang == "en") "1️⃣ Level 1 (3-6)" else "1️⃣ Nivel 1 (3-6)",
            SettingsManager.level == 1, stacked
        ) { SettingsManager.setLevel(this@SettingsActivity, 1); recreate() })
        lvlRow.addView(langButton(
            if (SettingsManager.lang == "en") "2️⃣ Level 2 (6-10)" else "2️⃣ Nivel 2 (6-10)",
            SettingsManager.level == 2, stacked
        ) { SettingsManager.setLevel(this@SettingsActivity, 2); recreate() })
        content.addView(lvlRow)
        content.addView(makeSpacer())

        content.addView(makeSectionLabel(
            if (SettingsManager.lang == "en") "🔊 Sound" else "🔊 Sonido"
        ))
        val soundRow = LinearLayout(this).apply {
            orientation = if (stacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        soundRow.addView(langButton(
            if (SettingsManager.lang == "en") "🔊 On" else "🔊 Activado",
            SettingsManager.soundOn, stacked
        ) { SettingsManager.setSound(this@SettingsActivity, true); recreate() })
        soundRow.addView(langButton(
            if (SettingsManager.lang == "en") "🔇 Off" else "🔇 Desactivado",
            !SettingsManager.soundOn, stacked
        ) { SettingsManager.setSound(this@SettingsActivity, false); recreate() })
        content.addView(soundRow)
        content.addView(makeSpacer())

        content.addView(TextView(this).apply {
            text = "⭐ " + (if (SettingsManager.lang == "en") "Earn stars by playing games!"
            else "¡Gana estrellas jugando!")
            textSize = 17f
            setTextColor(Color.parseColor("#FF9800"))
            gravity = Gravity.CENTER
        })

        scroll.addView(content, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(scroll)
        setContentView(root)
    }

    private fun makeSectionLabel(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = if (isTablet) 21f else 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#263238"))
            setPadding(0, dp(10), 0, dp(8))
            gravity = Gravity.CENTER
        }
    }

    private fun makeSpacer(): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(8)
            )
        }
    }

    private fun langButton(
        text: String,
        selected: Boolean,
        stacked: Boolean,
        onClick: () -> Unit
    ): Button {
        val fontScale = resources.configuration.fontScale.coerceIn(1f, 1.6f)
        val buttonHeight = (if (stacked) 54 else 60) * fontScale
        val height = dp(buttonHeight.toInt())

        return Button(this).apply {
            this.text = text
            textSize = if (isTablet) 17f else 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            isAllCaps = false
            gravity = Gravity.CENTER
            setSingleLine(false)
            maxLines = 2
            ellipsize = null
            includeFontPadding = false
            setLineSpacing(0f, 1f)
            // Reduce icono + letra automáticamente si no caben en el recuadro.
            setAutoSizeTextTypeUniformWithConfiguration(
                10, 18, 1, TypedValue.COMPLEX_UNIT_SP
            )
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24).toFloat()
                setColor(if (selected) Color.parseColor("#009688") else Color.parseColor("#90A4AE"))
            }
            layoutParams = if (stacked) {
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, height
                ).apply { setMargins(0, dp(4), 0, dp(4)) }
            } else {
                LinearLayout.LayoutParams(0, height, 1f).apply {
                    setMargins(dp(5), 0, dp(5), 0)
                }
            }
            setPadding(dp(10), dp(2), dp(10), dp(2))
            minWidth = 0
            minHeight = 0
            setOnClickListener { onClick() }
        }
    }
}
