package com.aprendejugando.app.core

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale

/**
 * Motor de voz compartido.
 *
 * Elige la mejor voz femenina instalada en el dispositivo (sin conexión) y
 * ajusta el tono y la velocidad para que suene cálida, clara y natural, como
 * una chica hablando despacio a un niño.
 */
object TtsManager : TextToSpeech.OnInitListener {

    private const val PITCH = 1.08f        // ligeramente más agudo: voz femenina
    private const val SPEECH_RATE = 0.90f  // algo más lento: claro y pausado

    private var tts: TextToSpeech? = null

    @Volatile
    private var ready = false
    private var currentLang: String? = null

    private val femaleHints = listOf(
        "female", "femen", "mujer", "woman", "girl", "chica", "niña", "nina",
        "lucia", "lucía", "maria", "maría", "carmen", "sofia", "sofía", "isabel",
        "paula", "marta", "elena", "ana", "laura", "sara", "monica", "mónica",
        "esperanza", "penelope", "penélope", "helena", "vega", "estrella",
        "sabina", "dalia", "ximena", "camila", "valentina", "emma", "olivia",
        "sophia", "isabella", "mia", "charlotte", "amelia", "evelyn", "abigail",
        "emily", "elizabeth", "avery", "ella", "madison", "scarlett", "victoria",
        "aria", "grace", "chloe", "riley", "layla", "lillian", "nora", "zoey",
        "mila", "aubrey", "hannah", "lily", "addison", "eleanor", "natalie",
        "luna", "savannah", "brooklyn", "leah", "zoe", "stella", "hailey",
        "audrey", "claire", "skylar", "lucy", "paisley", "everly", "anna",
        "caroline", "kennedy", "ellie", "samantha", "maya", "willow", "kinsley",
        "naomi", "aaliyah", "sarah", "ariana", "allison", "gabriella", "alice",
        "madelyn", "cora", "ruby", "eva", "serenity", "autumn", "adeline",
        "emery", "gianna", "isla", "eliana", "quinn", "nevaeh", "ivy", "sadie",
        "piper", "lydia", "alexa", "josephine", "julia", "delilah", "arianna",
        "vivian", "kaylee", "sophie", "brielle", "madeline", "peyton", "rylee",
        "clara", "hadley", "melanie", "mackenzie", "reagan", "adalynn", "liliana",
        "jade", "katherine", "isabelle", "natalia", "raelynn", "athena", "arya",
        "leilani", "taylor", "faith", "rose", "kylie", "alexandra", "mary",
        "margaret", "lyla", "ashley", "amaya", "eliza", "brianna", "bailey",
        "andrea", "khloe", "jasmine", "melody", "iris", "norah", "annabelle",
        "valeria", "emiliana", "ivanna", "aniyah", "molly", "arielle", "lilly",
        "alina", "amelie", "reese", "ayla", "lauren", "eloise", "juliana"
    )

    private val maleHints = listOf(
        "male", "mascul", "hombre", "jorge", "diego", "carlos", "pablo",
        "miguel", "juan", "pedro", "luis", "andres", "andrés", "alejandro",
        "daniel", "david", "javier", "sergio", "raul", "raúl", "alberto",
        "fernando", "ricardo", "antonio", "manuel", "francisco", "jose", "josé",
        "enrique", "ramon", "ramón", "james", "john", "robert", "michael",
        "william", "richard", "joseph", "thomas", "charles", "christopher",
        "matthew", "anthony", "mark", "donald", "steven", "paul", "andrew",
        "joshua", "kenneth", "kevin", "brian", "george", "edward", "ronald",
        "timothy", "jason", "jeffrey", "ryan", "jacob", "gary", "nicholas",
        "eric", "jonathan", "stephen", "larry", "justin", "scott", "brandon",
        "benjamin", "samuel", "gregory", "alexander", "frank", "patrick",
        "raymond", "jack", "dennis", "jerry", "tyler", "aaron", "adam", "henry",
        "nathan", "douglas", "zachary", "peter", "kyle", "walter", "ethan",
        "jeremy", "harold", "keith", "christian", "roger", "noah", "gerald",
        "carl", "terry", "sean", "austin", "arthur", "lawrence", "jesse",
        "dylan", "bryan", "joe", "jordan", "billy", "bruce", "albert", "willie",
        "gabriel", "logan", "alan", "wayne", "roy", "ralph", "randy", "eugene",
        "vincent", "russell", "elijah", "louis", "bobby", "philip", "johnny"
    )

    fun init(ctx: Context) {
        // Se llama desde cada onResume: crea el motor una sola vez.
        if (tts != null) return
        tts = try {
            TextToSpeech(ctx.applicationContext, this)
        } catch (_: Throwable) {
            // Si el móvil no tiene motor de voz (o falla al crearlo) la app
            // debe seguir abriéndose sin sonido.
            ready = false
            null
        }
    }

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        currentLang = null
        if (!ready) {
            // Permite reintentar en el siguiente onResume si el motor falló.
            tts?.shutdown()
            tts = null
        }
    }

    fun speak(text: String, lang: String, queue: Boolean = false) {
        val engine = tts
        if (!ready || engine == null || !SettingsManager.soundOn) return

        val clean = normalize(text)
        if (clean.isEmpty()) return

        configure(engine, lang)

        val mode = if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
        engine.speak(clean, mode, null, "tts_${System.nanoTime()}")
    }

    fun speakPicto(picto: Picto, lang: String) {
        speak(picto.label(lang), lang)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
        currentLang = null
    }

    private fun configure(engine: TextToSpeech, lang: String) {
        if (currentLang == lang) return

        val candidates = if (lang == "en") {
            listOf(Locale.US, Locale.UK, Locale.ENGLISH)
        } else {
            listOf(
                Locale.forLanguageTag("es-ES"),
                Locale.forLanguageTag("es-MX"),
                Locale.forLanguageTag("es-US"),
                Locale.forLanguageTag("es")
            )
        }

        var chosen: Locale? = null
        for (candidate in candidates) {
            val result = try {
                engine.setLanguage(candidate)
            } catch (_: Exception) {
                TextToSpeech.LANG_NOT_SUPPORTED
            }
            if (result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                chosen = candidate
                break
            }
        }

        val locale = chosen ?: if (lang == "en") Locale.US else Locale.forLanguageTag("es-ES")
        chooseFemaleVoice(engine, locale)

        try {
            engine.setPitch(PITCH)
            engine.setSpeechRate(SPEECH_RATE)
        } catch (_: Exception) {
            // Algunos motores antiguos no permiten cambiar estos parámetros.
        }
        currentLang = lang
    }

    private fun chooseFemaleVoice(engine: TextToSpeech, locale: Locale) {
        val voices = try {
            engine.voices?.toList().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        if (voices.isEmpty()) return

        val sameLanguage = voices.filter {
            it.locale.language.equals(locale.language, ignoreCase = true)
        }
        if (sameLanguage.isEmpty()) return

        // Primero las voces instaladas: funcionan aunque no haya internet.
        val local = sameLanguage.filter { !it.isNetworkConnectionRequired }
        val pool = if (local.isNotEmpty()) local else sameLanguage

        val best = pool.maxByOrNull { scoreVoice(it, locale) } ?: return
        try {
            engine.voice = best
        } catch (_: Exception) {
            // Si el motor rechaza la voz, se queda con la voz por defecto.
        }
    }

    private fun scoreVoice(voice: Voice, locale: Locale): Int {
        val name = voice.name.lowercase(Locale.ROOT)
        var score = 0

        if (femaleHints.any { name.contains(it) }) score += 120
        if (maleHints.any { name.contains(it) }) score -= 140

        score += when (voice.quality) {
            Voice.QUALITY_VERY_HIGH -> 30
            Voice.QUALITY_HIGH -> 20
            Voice.QUALITY_NORMAL -> 10
            else -> 0
        }

        if (voice.locale.country.equals(locale.country, ignoreCase = true)) score += 15
        if (voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true) {
            score -= 200
        }

        return score
    }

    /** Cierra la frase para que la entonación siempre sea natural. */
    private fun normalize(text: String): String {
        val clean = text.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return clean
        val last = clean.last()
        return if (last in ".!?…") clean else "$clean."
    }
}
