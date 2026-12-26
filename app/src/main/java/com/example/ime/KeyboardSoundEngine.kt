package com.example.ime

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

enum class KeyboardSoundPack(
    val id: String,
    val label: String,
    val description: String,
) {
    SOFT_THOCK("soft_thock", "Soft Thock", "Warm muted mechanical keycap thock"),
    BUBBLE_POP("bubble_pop", "Bubble Pop", "Playful glassy raindrop pop"),
    LOFI_WOOD("lofi_wood", "Lo-Fi Wood", "Cozy musical woodblock tap"),
    CRISP_CLICK("crisp_click", "Crisp Click", "Clean subtle tactile switch"),
    TYPEWRITER("typewriter", "Typewriter", "Retro carriage tap & bell Enter"),
    SILENT("silent", "Silent", "No key press sounds"),
    ;

    companion object {
        fun fromId(id: String): KeyboardSoundPack =
            entries.firstOrNull { it.id == id } ?: SOFT_THOCK
    }
}

enum class KeySoundRole {
    REGULAR,
    SPACE,
    BACKSPACE,
    ENTER,
    MODIFIER,
}

/**
 * Zero-asset, ultra-low-latency synthesized keyboard sound engine.
 * Pre-renders short, warm 16-bit PCM WAV samples into cacheDir once and plays them
 * polyphonically via SoundPool for crisp, non-fatiguing typing audio.
 */
class KeyboardSoundEngine(private val context: Context) {

    private val sampleRate = 22050
    private var soundPool: SoundPool? = null
    private val loadedIds = mutableMapOf<Pair<KeyboardSoundPack, KeySoundRole>, Int>()
    private var activePack: KeyboardSoundPack? = null
    private var released = false
    private var noteStep = 0

    // Gentle pentatonic pitch offsets for Lo-Fi Wood musicality
    private val pentatonicRatios = floatArrayOf(1.0f, 1.06f, 1.12f, 1.19f, 1.26f, 1.12f, 1.0f, 0.94f)

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            soundPool = SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(attrs)
                .build()
        } catch (_: Throwable) {
            soundPool = null
        }
    }

    fun preparePack(pack: KeyboardSoundPack) {
        if (released || pack == KeyboardSoundPack.SILENT) {
            activePack = pack
            return
        }
        if (activePack == pack && loadedIds.containsKey(pack to KeySoundRole.REGULAR)) return
        activePack = pack
        val pool = soundPool ?: return
        try {
            val dir = File(context.cacheDir, "kbd_sounds_v2").apply { mkdirs() }
            KeySoundRole.entries.forEach { role ->
                val key = pack to role
                if (loadedIds.containsKey(key)) return@forEach
                val file = File(dir, "${pack.id}_${role.name.lowercase()}.wav")
                if (!file.exists() || file.length() < 100L) {
                    val pcm = synthesizePcm(pack, role)
                    writeWavFile(file, pcm)
                }
                val id = pool.load(file.absolutePath, 1)
                if (id != 0) {
                    loadedIds[key] = id
                }
            }
        } catch (_: Throwable) {
            // Audio errors must never crash the keyboard
        }
    }

    fun play(
        pack: KeyboardSoundPack,
        role: KeySoundRole = KeySoundRole.REGULAR,
        volume: Float = 0.4f,
    ) {
        if (released || pack == KeyboardSoundPack.SILENT || volume <= 0.01f) return
        val pool = soundPool ?: return
        val key = pack to role
        val soundId = loadedIds[key] ?: run {
            preparePack(pack)
            loadedIds[key]
        } ?: return

        val clampedVol = volume.coerceIn(0f, 1f)
        val rate = when {
            pack == KeyboardSoundPack.LOFI_WOOD && role == KeySoundRole.REGULAR -> {
                val r = pentatonicRatios[noteStep % pentatonicRatios.size]
                noteStep++
                r
            }
            role == KeySoundRole.REGULAR -> 0.96f + Random.nextFloat() * 0.08f
            role == KeySoundRole.SPACE -> 0.98f
            role == KeySoundRole.BACKSPACE -> 0.99f
            else -> 1.0f
        }
        val roleVolScale = when (role) {
            KeySoundRole.SPACE -> 0.95f
            KeySoundRole.BACKSPACE -> 0.8f
            KeySoundRole.ENTER -> 1.0f
            KeySoundRole.MODIFIER -> 0.72f
            KeySoundRole.REGULAR -> 0.88f
        }

        try {
            val finalVol = (clampedVol * roleVolScale).coerceIn(0f, 1f)
            pool.play(soundId, finalVol, finalVol, 1, 0, rate)
        } catch (_: Throwable) {
            // Ignore transient AudioTrack failures
        }
    }

    fun release() {
        released = true
        try {
            soundPool?.release()
        } catch (_: Throwable) {
        }
        soundPool = null
        loadedIds.clear()
    }

    internal fun synthesizePcm(pack: KeyboardSoundPack, role: KeySoundRole): ShortArray {
        val durationMs = when (pack) {
            KeyboardSoundPack.SOFT_THOCK -> when (role) {
                KeySoundRole.SPACE -> 55
                KeySoundRole.ENTER -> 68
                else -> 42
            }
            KeyboardSoundPack.BUBBLE_POP -> when (role) {
                KeySoundRole.ENTER -> 82
                else -> 52
            }
            KeyboardSoundPack.LOFI_WOOD -> when (role) {
                KeySoundRole.ENTER -> 95
                else -> 60
            }
            KeyboardSoundPack.CRISP_CLICK -> when (role) {
                KeySoundRole.SPACE -> 36
                else -> 28
            }
            KeyboardSoundPack.TYPEWRITER -> when (role) {
                KeySoundRole.ENTER -> 140
                else -> 50
            }
            KeyboardSoundPack.SILENT -> 1
        }

        val samples = ((sampleRate * durationMs) / 1000).coerceAtLeast(1)
        val out = ShortArray(samples)
        val rng = Random(pack.ordinal * 31 + role.ordinal * 7 + 42)
        var lpState = 0.0
        var lpState2 = 0.0

        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate.toDouble()
            val progress = i.toDouble() / samples.toDouble()
            val raw = when (pack) {
                KeyboardSoundPack.SOFT_THOCK -> {
                    val baseFreq = when (role) {
                        KeySoundRole.SPACE -> 145.0
                        KeySoundRole.BACKSPACE -> 195.0
                        KeySoundRole.ENTER -> 235.0
                        KeySoundRole.MODIFIER -> 180.0
                        KeySoundRole.REGULAR -> 215.0
                    }
                    val pitchSweep = baseFreq * (1.0 + 0.75 * exp(-t * 140.0))
                    val body = sin(2.0 * PI * pitchSweep * t) * exp(-t * 95.0)
                    val noise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 240.0)
                    // 2-pole gentle low-pass for warm creamy PBT thock
                    lpState += 0.20 * (noise - lpState)
                    lpState2 += 0.22 * (lpState - lpState2)
                    val click = lpState2 * 1.6
                    val attack = (i / 18.0).coerceAtMost(1.0)
                    (body * 0.65 + click * 0.45) * attack
                }

                KeyboardSoundPack.BUBBLE_POP -> {
                    val fStart = when (role) {
                        KeySoundRole.SPACE -> 260.0
                        KeySoundRole.BACKSPACE -> 520.0
                        KeySoundRole.ENTER -> 440.0
                        KeySoundRole.MODIFIER -> 340.0
                        KeySoundRole.REGULAR -> 380.0
                    }
                    val fEnd = if (role == KeySoundRole.BACKSPACE) 290.0 else fStart * 2.15
                    val freq = fStart + (fEnd - fStart) * (1.0 - exp(-t * 65.0))
                    val env = exp(-t * 78.0) * (i / 14.0).coerceAtMost(1.0)
                    val shimmer = if (role == KeySoundRole.ENTER) {
                        sin(2.0 * PI * 880.0 * t) * exp(-t * 50.0) * 0.28
                    } else 0.0
                    sin(2.0 * PI * freq * t) * env * 0.65 + shimmer
                }

                KeyboardSoundPack.LOFI_WOOD -> {
                    val freq = when (role) {
                        KeySoundRole.SPACE -> 220.0
                        KeySoundRole.BACKSPACE -> 280.0
                        KeySoundRole.ENTER -> 523.25
                        KeySoundRole.MODIFIER -> 329.63
                        KeySoundRole.REGULAR -> 392.0
                    }
                    val body = sin(2.0 * PI * freq * t) * exp(-t * 58.0)
                    val harmonic = sin(2.0 * PI * (freq * 2.756) * t) * exp(-t * 145.0) * 0.18
                    val softTap = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 320.0)
                    lpState += 0.18 * (softTap - lpState)
                    val attack = (i / 10.0).coerceAtMost(1.0)
                    (body * 0.6 + harmonic + lpState * 0.35) * attack
                }

                KeyboardSoundPack.CRISP_CLICK -> {
                    val freq = when (role) {
                        KeySoundRole.SPACE -> 680.0
                        KeySoundRole.BACKSPACE -> 920.0
                        KeySoundRole.ENTER -> 1180.0
                        KeySoundRole.MODIFIER -> 820.0
                        KeySoundRole.REGULAR -> 1040.0
                    }
                    val snap = sin(2.0 * PI * freq * t) * exp(-t * 280.0)
                    val sub = sin(2.0 * PI * (freq * 0.24) * t) * exp(-t * 140.0)
                    val noise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 420.0)
                    lpState += 0.35 * (noise - lpState)
                    val attack = (i / 6.0).coerceAtMost(1.0)
                    (snap * 0.32 + sub * 0.38 + lpState * 0.42) * attack
                }

                KeyboardSoundPack.TYPEWRITER -> {
                    if (role == KeySoundRole.ENTER) {
                        val bell = (sin(2.0 * PI * 1760.0 * t) * 0.55 +
                            sin(2.0 * PI * 3520.0 * t) * 0.22) * exp(-t * 28.0)
                        val clack = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 280.0) * 0.5
                        (bell * 0.55 + clack * 0.45) * (i / 8.0).coerceAtMost(1.0)
                    } else {
                        val thump = sin(2.0 * PI * (190.0 + 180.0 * exp(-t * 180.0)) * t) * exp(-t * 120.0)
                        val strike = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 210.0)
                        lpState += 0.48 * (strike - lpState)
                        val attack = (i / 6.0).coerceAtMost(1.0)
                        (thump * 0.45 + lpState * 0.65) * attack
                    }
                }

                KeyboardSoundPack.SILENT -> 0.0
            }

            // Smooth fade-out tail to eliminate end-of-sample pops/clicks
            val fadeOut = if (progress > 0.85) (1.0 - progress) / 0.15 else 1.0
            val softClipped = tanh(raw * 1.15) * fadeOut
            out[i] = (softClipped * 26000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun writeWavFile(file: File, pcm: ShortArray) {
        val dataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16) // PCM chunk size
            putShort(1) // AudioFormat PCM
            putShort(1) // Mono
            putInt(sampleRate)
            putInt(sampleRate * 2) // ByteRate
            putShort(2) // BlockAlign
            putShort(16) // BitsPerSample
            put("data".toByteArray())
            putInt(dataSize)
        }.array()

        val pcmBytes = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        pcm.forEach { pcmBytes.putShort(it) }

        FileOutputStream(file).use { fos ->
            fos.write(header)
            fos.write(pcmBytes.array())
        }
    }
}
