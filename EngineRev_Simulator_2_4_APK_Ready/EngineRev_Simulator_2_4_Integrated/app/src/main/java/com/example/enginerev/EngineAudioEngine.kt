package com.example.enginerev

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.max

/**
 * Original procedural engine-style synthesizer.
 * All sound is generated in real time; no third-party game recordings are included.
 */
class EngineAudioEngine(context: Context) {
    private val vehicleSounds = VehicleSoundBank(context.applicationContext)
    private val sampleRate = 48_000
    @Volatile private var rpm = 0f
    @Volatile private var throttle = 0f
    @Volatile private var cylinders = 4
    @Volatile private var intake = 1f
    @Volatile private var engine = 1f
    @Volatile private var exhaust = 1f
    @Volatile private var master = 1f
    @Volatile private var running = false
    @Volatile private var alive = true
    @Volatile private var useVehicleLoop = false
    @Volatile private var activeEngineKey = "small_car"
    private var phase = 0.0
    private var lowPhase = 0.0
    private val track: AudioTrack
    private val warningTone = ToneGenerator(AudioManager.STREAM_MUSIC, 58)
    private val worker: Thread

    init {
        val minBuffer = AudioTrack.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(max(minBuffer, 8192))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        track.play()
        worker = Thread {
            val buffer = ShortArray(512)
            while (alive) {
                val currentRpm = rpm.coerceAtLeast(0f)
                val firingHz = (currentRpm / 60.0 * cylinders / 2.0).coerceAtLeast(1.0)
                val load = if (running) (0.06 + throttle * 0.94) else 0.0
                for (i in buffer.indices) {
                    phase += 2.0 * PI * firingHz / sampleRate
                    lowPhase += 2.0 * PI * (firingHz * .5) / sampleRate
                    if (phase > 2.0 * PI) phase -= 2.0 * PI
                    if (lowPhase > 2.0 * PI) lowPhase -= 2.0 * PI

                    val combustion = sin(phase) * .52 +
                        sin(phase * 2.0 + .22) * .24 +
                        sin(phase * 3.0 + .51) * .14 +
                        sin(phase * 5.0 + .9) * .07
                    val intakeTone = sin(phase * .50 + .8) * .48 +
                        sin(phase * 1.5 + .2) * .22 +
                        sin(phase * 2.5) * .12
                    val exhaustTone = sin(lowPhase) * .45 +
                        sin(phase * 1.9 + .4) * .25 +
                        sin(phase * 4.1) * .16
                    val mixed = combustion * engine + intakeTone * intake * .48 + exhaustTone * exhaust * .58
                    val gain = if (useVehicleLoop) 0.0 else (load * master * .30).coerceIn(0.0, .85)
                    val sample = (mixed * gain * 32767.0).toInt().coerceIn(-32767, 32767)
                    buffer[i] = sample.toShort()
                }
                try {
                    track.write(buffer, 0, buffer.size)
                } catch (_: IllegalStateException) {
                    // AudioTrack may be shutting down; release() will stop the worker.
                } catch (_: Exception) {
                }
            }
        }.apply {
            name = "EngineRev-Audio"
            isDaemon = true
            start()
        }
    }

    fun update(
        rpm: Float,
        throttle: Float,
        cylinders: Int,
        intake: Float,
        engine: Float,
        exhaust: Float,
        master: Float,
        running: Boolean,
        engineKey: String = "small_car"
    ) {
        this.rpm = rpm
        this.throttle = throttle.coerceIn(0f, 1f)
        this.cylinders = cylinders.coerceAtLeast(2)
        this.intake = intake.coerceIn(0f, 1.6f)
        this.engine = engine.coerceIn(0f, 1.6f)
        this.exhaust = exhaust.coerceIn(0f, 1.6f)
        this.master = master.coerceIn(0f, 1.6f)
        this.running = running
        activeEngineKey = engineKey
        vehicleSounds.updateEngine(engineKey, rpm, running)
        useVehicleLoop = running && vehicleSounds.hasEngineLoops(engineKey)
    }

    fun playVehicleEvent(event: String) = vehicleSounds.playEvent(event)
    fun playVehicleSample(sampleKey: String) = vehicleSounds.playSample(sampleKey)
    fun toggleVehicleAmbience(sampleKey: String) = vehicleSounds.toggleAmbience(sampleKey)
    val vehicleAudioReady: Boolean get() = vehicleSounds.isReady
    val vehicleAudioError: String? get() = vehicleSounds.downloadError
    fun retryVehicleAudioDownload() = vehicleSounds.retryDownload()

    fun playOverheatWarning() {
        try { warningTone.startTone(ToneGenerator.TONE_PROP_BEEP, 160) } catch (_: Exception) { }
    }

    fun release() {
        vehicleSounds.release()
        alive = false
        try { worker.join(350) } catch (_: InterruptedException) { }
        try { warningTone.release() } catch (_: Exception) { }
        try {
            track.pause()
            track.flush()
            track.release()
        } catch (_: Exception) {
        }
    }
}
