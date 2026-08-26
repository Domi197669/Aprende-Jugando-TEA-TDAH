package com.aprendejugando.app.ui

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.aprendejugando.app.core.Picto
import com.aprendejugando.app.core.SettingsManager
import com.aprendejugando.app.core.SoundFx
import com.aprendejugando.app.core.TtsManager

object Ui {
    fun titleBar(activity: Activity, title: String, onBack: (() -> Unit)? = null): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(24, 16, 24, 16)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )

            addView(ImageButton(activity).apply {
                setImageResource(android.R.drawable.ic_menu_revert)
                setBackgroundColor(Color.TRANSPARENT)
                setPadding(16, 16, 16, 16)
                layoutParams = LinearLayout.LayoutParams(80, 80)
                setOnClickListener {
                    SoundFx.playClick()
                    if (onBack != null) onBack() else activity.finish()
                }
            })

            addView(TextView(activity).apply {
                text = title; textSize = 28f; typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor("#263238")); setPadding(16, 0, 0, 0)
            })
        }
    }

    fun starsRow(count: Int): String {
        return "⭐".repeat(count) + "☆".repeat(5 - count)
    }
}

open class BaseActivity : Activity() {
    override fun onResume() {
        super.onResume()
        TtsManager.init(this)
    }
}
