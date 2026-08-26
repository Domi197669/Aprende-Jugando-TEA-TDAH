package com.aprendejugando.app.core

import android.content.Context

object SettingsManager {
    private const val PREFS = "aprende_prefs"
    private const val KEY_LANG = "lang"
    private const val KEY_LEVEL = "level"
    private const val KEY_SOUND = "sound"
    private const val KEY_STARS_PREFIX = "stars_"

    var lang: String = "es"
        private set
    var level: Int = 1
        private set
    var soundOn: Boolean = true
        private set

    fun init(ctx: Context) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        lang = p.getString(KEY_LANG, "es")!!
        level = p.getInt(KEY_LEVEL, 1)
        soundOn = p.getBoolean(KEY_SOUND, true)
    }

    fun setLang(ctx: Context, v: String) {
        lang = v
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LANG, v).apply()
    }

    fun setLevel(ctx: Context, v: Int) {
        level = v
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_LEVEL, v).apply()
    }

    fun setSound(ctx: Context, v: Boolean) {
        soundOn = v
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_SOUND, v).apply()
    }

    fun getStars(ctx: Context, game: String): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_STARS_PREFIX + game, 0)

    fun setStars(ctx: Context, game: String, stars: Int) {
        val old = getStars(ctx, game)
        if (stars > old) {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putInt(KEY_STARS_PREFIX + game, stars).apply()
        }
    }

    fun label(text: String): String {
        return text
    }

    fun langLabel(lang: String): String = if (lang == "en") "English" else "Español"
    fun levelLabel(level: Int): String = if (level == 1) {
        if (lang == "en") "Level 1 (3-6 years)" else "Nivel 1 (3-6 años)"
    } else {
        if (lang == "en") "Level 2 (6-10 years)" else "Nivel 2 (6-10 años)"
    }
}
