package com.example.data.audio

import android.content.Context
import com.example.BuildConfig
import com.example.data.models.AppLanguage
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

// ---------------------------------------------------------------------------
// Identity of one generated narration audio (performance plan, F1B).
//
// The generated-audio cache only ever keeps the public, unchanging formulas of
// the Rosary and the Divine Mercy chaplet ([NarrationFormula]). An identity
// names one half of one formula, said by one Piper speaker with one exact
// synthesis setup. Its key is the SHA-256 of a versioned, length-prefixed
// description, so two different setups can never share a file.
//
// Android voices are never cached: an identity can only be built from a
// [PiperSpeaker].
// ---------------------------------------------------------------------------

/** Which half of a prayer said as leader and response. */
internal enum class NarrationRole(val code: String) { LEADER("V"), RESPONSE("R") }

/**
 * The public formulas whose audio may be kept between sessions, with stable ids.
 * The exact text of each half comes from the guides themselves (see
 * `NarrationFormulaCatalog`), never from a copy.
 */
internal enum class NarrationFormula(val id: String) {
    OUR_FATHER("common.our_father"),
    HAIL_MARY("common.hail_mary"),
    GLORY_BE("common.glory_be"),
    MERCY_ETERNAL_FATHER("mercy.eternal_father"),
    MERCY_SORROWFUL_PASSION("mercy.sorrowful_passion"),
    MERCY_HOLY_GOD("mercy.holy_god"),
}

/**
 * What the speech process does with an installed pack, read once from its verified
 * configuration. [noiseScale], [noiseScaleW], [lengthScale] and [espeakVoice] are the
 * values [PiperNativeSynthesis] passes to Sherpa (it reads them with
 * [PiperModelDefinition.read] from the same file); [sampleRate] is what the WAV must carry.
 */
internal data class PiperSynthesisProfile(
    val espeakVoice: String,
    val noiseScale: Float,
    val noiseScaleW: Float,
    val lengthScale: Float,
    val sampleRate: Int
) {
    companion object {
        /** Synthesis constants of [PiperNativeSynthesis]; a test checks them against its source. */
        const val SILENCE_SCALE = 0.65f
        /** Phonemizer binary and data version extracted by [PiperPhonemes]; also checked against source. */
        const val PHONEMIZER = "catholic_phonemize/espeak-ng-data/piper-phonemizer-1.6.1"
        /**
         * Engine and the app's preparation of the model for it: Sherpa version (build.gradle.kts),
         * VITS through Sherpa's JNI, tokens with private-use aliases and appended metadata
         * ([PiperModelDefinition.prepareSherpaFiles]). Raise the last number if that preparation changes.
         */
        const val ENGINE = "sherpa-onnx-2.0.3/vits/prepared-1"

        private val loaded = ConcurrentHashMap<PiperVoicePack, PiperSynthesisProfile>()

        /**
         * The profile of an installed [pack] from its directory, or null when it is not installed
         * or its configuration is not the pinned one. Reads one 5-7 KB file, once per pack and
         * process; the 60-110 MB model is never hashed here (its hash was checked when installed,
         * as the verification marker records).
         */
        fun load(pack: PiperVoicePack, directory: File, expectedConfigSha256: String = pack.configSha256): PiperSynthesisProfile? {
            loaded[pack]?.let { return it }
            return runCatching {
                if (!File(directory, pack.verificationMarker).isFile) return null
                val config = File(directory, if (pack.supertonic) "tts.json" else "model.json")
                val bytes = config.readBytes()
                if (sha256(bytes) != expectedConfigSha256) return null
                if (pack.supertonic) {
                    // No eSpeak or VITS scales. The model uses Unicode directly.
                    return@runCatching PiperSynthesisProfile(pack.language.code, 0f, 0f, 1f, 44_100)
                }
                val definition = PiperModelDefinition.read(pack, config)
                val sampleRate = JSONObject(String(bytes, Charsets.UTF_8)).getJSONObject("audio").getInt("sample_rate")
                PiperSynthesisProfile(
                    definition.voice, definition.noiseScale, definition.noiseScaleW, definition.lengthScale, sampleRate
                )
            }.getOrNull()?.also { loaded[pack] = it }
        }

        /** Forgets what was read, after an install, removal or repair. */
        fun forget() = loaded.clear()

        internal fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { Integer.toHexString(it.toInt() and 0xff).padStart(2, '0') }
    }
}

/**
 * One half of one public formula, said by one Piper speaker. Holds the exact text
 * (punctuation, accents, spaces and line breaks untouched) so the cache can verify it
 * against the source before keeping anything. [toString] never shows the text or key.
 */
internal class NarrationAudioIdentity private constructor(
    val formula: NarrationFormula,
    val role: NarrationRole,
    val language: AppLanguage,
    val text: String,
    val speaker: PiperSpeaker,
    /** The speed handed to Piper (the narration speed preference, 0.5 to 2). */
    val speed: Float,
    val profile: PiperSynthesisProfile,
    /**
     * The installed build of the app ([NarrationAppBuild.stamp]). Any update or reinstall changes
     * it, and with it every key, because the phonemizer binary (`libcatholic_phonemize.so`), the
     * phoneme mapping of [PiperModelDefinition] and the synthesis code all ship inside the app:
     * an update never serves audio made by an older build.
     */
    val build: String,
    /** Always 0 today. Reserved for several natural takes of the same half (see the F1B report). */
    val take: Int
) {
    /** The canonical description that is hashed. Fixed field order, every value length-prefixed. */
    internal val canonical: ByteArray = buildString {
        append(SCHEMA).append('\n')
        fun field(name: String, value: String) {
            append(name).append('=').append(value.toByteArray(Charsets.UTF_8).size).append(':').append(value).append('\n')
        }
        fun floatField(name: String, value: Float) = field(name, Integer.toHexString(java.lang.Float.floatToIntBits(value)).padStart(8, '0'))
        field("formula", formula.id)
        field("role", role.code)
        field("language", language.code)
        field("variant", speaker.pack.model.substringBefore('-'))
        field("text", text)
        field("pack", speaker.pack.name)
        field("model", speaker.pack.model)
        field("modelSha256", speaker.pack.modelSha256)
        field("configSha256", speaker.pack.configSha256)
        field("speaker", speaker.id.toString())
        floatField("speed", speed)
        field("espeakVoice", profile.espeakVoice)
        floatField("noiseScale", profile.noiseScale)
        floatField("noiseScaleW", profile.noiseScaleW)
        floatField("lengthScale", profile.lengthScale)
        floatField("silenceScale", PiperSynthesisProfile.SILENCE_SCALE)
        field("sampleRate", profile.sampleRate.toString())
        if (speaker.pack.supertonic) {
            field("phonemizer", "unicode")
            field("engine", "sherpa-onnx-2.0.3/supertonic-3/int8/${Supertonic.STEPS}")
        } else {
            field("phonemizer", PiperSynthesisProfile.PHONEMIZER)
            field("engine", PiperSynthesisProfile.ENGINE)
        }
        field("format", FORMAT)
        field("build", build)
        field("take", take.toString())
    }.toByteArray(Charsets.UTF_8)

    /** 64 lowercase hex characters. Never logged or sent anywhere. */
    val key: String = PiperSynthesisProfile.sha256(canonical)

    /** The pack as written in file names, so a removed pack's audio can be found. */
    internal val packTag: String get() = speaker.pack.name.lowercase()

    override fun equals(other: Any?) = other is NarrationAudioIdentity && other.key == key
    override fun hashCode() = key.hashCode()
    override fun toString() = "NarrationAudioIdentity(${formula.id}/${role.code})"

    companion object {
        /** Version of this description. Raise it to retire every stored file at once. */
        const val SCHEMA = "c1.narration.audio/1"
        /** What is stored: Piper's own mono PCM16 WAV, byte for byte, never re-encoded. */
        const val FORMAT = "wav/pcm16/mono/44-byte-header/1"

        fun piper(
            formula: NarrationFormula,
            role: NarrationRole,
            language: AppLanguage,
            text: String,
            speaker: PiperSpeaker,
            speed: Float,
            profile: PiperSynthesisProfile,
            build: String,
            take: Int = 0
        ): NarrationAudioIdentity {
            require(text.isNotBlank() && text.length <= PiperTtsService.MAX_TEXT)
            require(speed.isFinite() && speed in 0.5f..2f)
            require(speaker.pack.language == language)
            require(build.isNotBlank())
            require(take >= 0)
            return NarrationAudioIdentity(formula, role, language, text, speaker, speed, profile, build, take)
        }
    }
}

/**
 * What identifies the installed build of the app for the generated-audio cache: version code and
 * name, build type and the time the package was last installed or updated, which changes with
 * every update and reinstall even when the version stays the same (a development build). Read once
 * per process.
 */
internal object NarrationAppBuild {
    @Volatile private var cached: String? = null

    fun stamp(context: Context): String = cached ?: compute(context.applicationContext ?: context).also { cached = it }

    private fun compute(context: Context): String {
        val installed = runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
        }.getOrDefault(0L)
        return "${BuildConfig.VERSION_CODE}/${BuildConfig.VERSION_NAME}/${BuildConfig.BUILD_TYPE}/$installed"
    }
}
