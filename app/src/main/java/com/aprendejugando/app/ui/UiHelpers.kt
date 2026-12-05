package com.aprendejugando.app.ui

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.text.TextUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.aprendejugando.app.core.SettingsManager
import com.aprendejugando.app.core.SoundFx
import com.aprendejugando.app.core.TtsManager

/**
 * Convierte dp a píxeles físicos. Todas las medidas de layout deben pasar por aquí
 * para que la interfaz se vea igual en pantallas de cualquier densidad.
 */
fun Context.dp(value: Number): Int =
    (value.toFloat() * resources.displayMetrics.density + 0.5f).toInt()

/** Ancho disponible en dp (excluye barras del sistema). */
val Context.screenWidthDp: Int
    get() = resources.configuration.screenWidthDp

/** Alto disponible en dp (excluye barras del sistema). */
val Context.screenHeightDp: Int
    get() = resources.configuration.screenHeightDp

val Context.isLandscape: Boolean
    get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

val Context.isTablet: Boolean
    get() = resources.configuration.smallestScreenWidthDp >= 600

/**
 * Calcula cuántas columnas caben cómodamente según el ancho de pantalla.
 * Evita que las tarjetas queden diminutas en móviles o gigantes en tablets.
 */
fun Context.adaptiveColumns(
    minItemWidthDp: Int,
    horizontalPaddingDp: Int = 0,
    maxColumns: Int = 6
): Int {
    val available = (screenWidthDp - horizontalPaddingDp).coerceAtLeast(minItemWidthDp)
    return (available / minItemWidthDp).coerceIn(1, maxColumns)
}

/**
 * Alto recomendado para una tarjeta de rejilla, repartiendo el alto disponible
 * entre las filas necesarias y limitándolo para que no se deforme.
 */
fun Context.gridCardHeightDp(
    itemCount: Int,
    columns: Int,
    verticalSpaceDp: Int,
    spacingDp: Int,
    minHeightDp: Int = 96,
    maxHeightDp: Int = 200
): Int {
    val rows = ((itemCount + columns - 1) / columns).coerceAtLeast(1)
    val available = (screenHeightDp - verticalSpaceDp).coerceAtLeast(rows * minHeightDp)
    val perRow = (available - spacingDp * 2 * rows) / rows
    return perRow.coerceIn(minHeightDp, maxHeightDp)
}

/**
 * Dibuja de borde a borde y aplica los márgenes de las barras del sistema,
 * el notch y las esquinas redondeadas de cada dispositivo.
 */
fun Activity.applySystemInsets(root: View) {
    // Nunca debe impedir que la pantalla se muestre: si algún móvil no admite
    // estos ajustes, se queda con los márgenes por defecto.
    try {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        window.statusBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.navigationBarColor = Color.TRANSPARENT
        }

        WindowInsetsControllerCompat(window, root).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        val baseLeft = root.paddingLeft
        val baseTop = root.paddingTop
        val baseRight = root.paddingRight
        val baseBottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(
                baseLeft + bars.left,
                baseTop + bars.top,
                baseRight + bars.right,
                baseBottom + bars.bottom
            )
            insets
        }
        ViewCompat.requestApplyInsets(root)
    } catch (_: Throwable) {
        // Sin márgenes del sistema: la app sigue funcionando.
    }
}

object Ui {
    fun titleBar(activity: Activity, title: String, onBack: (() -> Unit)? = null): LinearLayout {
        val padH = if (activity.screenWidthDp >= 600) 32 else 16
        val iconSize = activity.dp(48)
        val titleSizeSp = when {
            activity.screenWidthDp >= 900 -> 32f
            activity.screenWidthDp >= 600 -> 28f
            else -> 24f
        }

        return LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(activity.dp(padH), activity.dp(8), activity.dp(padH), activity.dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )

            addView(ImageButton(activity).apply {
                setImageResource(android.R.drawable.ic_menu_revert)
                setBackgroundColor(Color.TRANSPARENT)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = if (SettingsManager.lang == "en") "Back" else "Atrás"
                layoutParams = LinearLayout.LayoutParams(iconSize, iconSize)
                setOnClickListener {
                    SoundFx.playClick()
                    if (onBack != null) onBack() else activity.finish()
                }
            })

            addView(TextView(activity).apply {
                text = title
                setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSizeSp)
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.parseColor("#263238"))
                setPadding(activity.dp(12), 0, 0, 0)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                includeFontPadding = false
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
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
        try {
            TtsManager.init(this)
        } catch (_: Throwable) {
            // La voz es opcional: si falla, la pantalla debe seguir abierta.
        }
    }
}
