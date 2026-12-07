package com.example.enginerev

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.ZipInputStream

/**
 * Runtime installer/player for the repository's AHTu20 40-sound sampler.
 *
 * Only the OGG alternatives are unpacked (never both OGG and WAV).
 * The sampler's README_LICENSE.txt is retained in app-private storage.
 * The engine's five RPM stages remain procedural: this 40-sound sampler
 * does not contain five RPM loop files for each of the 12 engine presets.
 */
class VehicleSoundBank(context: Context) {
    companion object {
        private const val PACK_URL =
            "https://raw.githubusercontent.com/sofbflt-cloud/Engin/main/Vehicles_Machines_Free_40_v1.zip"
        private const val PACK_VERSION = "ahtu20-40-sampler-v1"
    }

    private val appContext = context.applicationContext
    private val storageRoot = File(appContext.filesDir, "vehicle-sfx")
    private val marker = File(storageRoot, ".installed-$PACK_VERSION")

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(12)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        ).build()

    private val soundIds = ConcurrentHashMap<Int, String>()
    private val loaded = ConcurrentHashMap<String, Int>()
    private val pending = ConcurrentLinkedQueue<String>()
    private val downloading = AtomicBoolean(false)

    @Volatile var isReady: Boolean = false
        private set

    @Volatile var downloadError: String? = null
        private set

    @Volatile private var engineWasRunning = false
    @Volatile private var activeAmbienceStream = 0
    @Volatile private var activeAmbienceKey: String? = null
    @Volatile private var pendingAmbienceKey: String? = null

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            val key = soundIds[sampleId] ?: return@setOnLoadCompleteListener
            if (status == 0) {
                loaded[key] = sampleId
                if (pendingAmbienceKey == key) startAmbienceNow(key, sampleId)
                while (pending.remove(key)) playLoaded(sampleId)
            }
        }
        retryDownload()
    }

    fun retryDownload() {
        if (!downloading.compareAndSet(false, true)) return
        downloadError = null
        Thread({
            try {
                if (!marker.exists()) downloadAndExtract()
                val oggFiles = storageRoot.walkTopDown()
                    .filter { it.isFile && it.extension.equals("ogg", ignoreCase = true) }
                    .toList()
                if (oggFiles.isEmpty()) error("لم يتم العثور على ملفات OGG في حزمة الصوت.")
                oggFiles.forEach { file ->
                    val key = file.relativeTo(storageRoot).invariantSeparatorsPath
                        .removeSuffix(".ogg").lowercase(Locale.US)
                    val id = soundPool.load(file.absolutePath, 1)
                    soundIds[id] = key
                }
                isReady = true
            } catch (e: Exception) {
                downloadError = e.message ?: "فشل تحميل حزمة الأصوات."
                isReady = false
            } finally {
                downloading.set(false)
            }
        }, "VehicleSfxInstaller").apply { isDaemon = true; start() }
    }

    private fun downloadAndExtract() {
        storageRoot.mkdirs()
        val tempZip = File(appContext.cacheDir, "vehicle-sfx-download.zip")
        val connection = (URL(PACK_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 30_000
            readTimeout = 60_000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "EngineRev-Android/2.4")
        }
        try {
            connection.connect()
            if (connection.responseCode !in 200..299) {
                error("HTTP ${connection.responseCode} أثناء تنزيل حزمة الأصوات.")
            }
            BufferedInputStream(connection.inputStream).use { input ->
                FileOutputStream(tempZip).use { output -> input.copyTo(output) }
            }

            var oggCount = 0
            ZipInputStream(BufferedInputStream(tempZip.inputStream())).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    val normalized = entry.name.replace('\\', '/')
                    when {
                        normalized.endsWith("/README_LICENSE.txt", ignoreCase = true) -> {
                            val target = File(storageRoot, "README_LICENSE.txt")
                            target.outputStream().buffered().use { zip.copyTo(it) }
                        }
                        normalized.contains("/ogg/", ignoreCase = true) &&
                            normalized.endsWith(".ogg", ignoreCase = true) -> {
                            val relative = normalized.substringAfter("/ogg/")
                            val target = safeTarget(relative)
                            target.parentFile?.mkdirs()
                            BufferedOutputStream(FileOutputStream(target)).use { zip.copyTo(it) }
                            oggCount++
                        }
                    }
                    zip.closeEntry()
                }
            }
            if (oggCount != 40) {
                error("عدد أصوات OGG المستخرج $oggCount وليس 40؛ لم يتم اعتماد الحزمة.")
            }
            marker.writeText("version=$PACK_VERSION\noggFiles=$oggCount\n")
            tempZip.delete()
        } finally {
            connection.disconnect()
            if (tempZip.exists() && marker.exists()) tempZip.delete()
        }
    }

    private fun safeTarget(relativePath: String): File {
        val root = storageRoot.canonicalFile
        val target = File(root, relativePath).canonicalFile
        require(target.path.startsWith(root.path + File.separator)) {
            "مسار غير آمن داخل أرشيف الأصوات."
        }
        return target
    }

    private fun playLoaded(sampleId: Int, loop: Int = 0): Int =
        soundPool.play(sampleId, 1f, 1f, 2, loop, 1f)

    fun hasEngineLoops(engineKey: String): Boolean = false

    fun updateEngine(engineKey: String, rpm: Float, running: Boolean) {
        if (running && !engineWasRunning) playEvent("engine_start")
        if (!running && engineWasRunning) playEvent("engine_stop")
        engineWasRunning = running
    }

    fun playEvent(event: String) {
        val key = when (event.lowercase(Locale.US)) {
            "engine_stop" -> return // No engine-stop recording exists in this sampler.
            "engine_start" -> "cars/sedan_start_01"
            "engine_rev", "accelerate" -> "cars/sedan_accelerate_01"
            "brake" -> "cars/tire_screech_01"
            "air_brake" -> "trucks/air_brakes_01"
            "gear_shift" -> "cars/gear_shift_01"
            "horn" -> "cars/car_horn_01"
            "tire_screech" -> "cars/tire_screech_01"
            "race_countdown" -> "ui/race_countdown_01"
            "race_start" -> "ui/race_start_01"
            "checkpoint" -> "ui/checkpoint_01"
            "race_win" -> "ui/race_win_01"
            "train_horn" -> "trains/train_horn_01"
            "ship_horn" -> "water/ship_horn_01"
            "helicopter" -> "air/helicopter_pass_01"
            "drone" -> "air/drone_quad_01"
            "airliner" -> "air/airliner_flyover_01"
            "motorbike_start" -> "bikes/motorbike_start_01"
            "truck_pass" -> "trucks/truck_pass_01"
            else -> event.lowercase(Locale.US).removeSuffix(".ogg")
        }
        playSample(key)
    }

    fun playSample(sampleKey: String) {
        val key = sampleKey.trim().removePrefix("ogg/").removeSuffix(".ogg")
            .lowercase(Locale.US)
        val id = loaded[key]
        if (id != null) playLoaded(id) else if (isReady) {
            // SoundPool may still be finishing an individual decode.
            pending.add(key)
        } else {
            pending.add(key)
        }
    }

    fun toggleAmbience(sampleKey: String) {
        val key = sampleKey.trim().removePrefix("ogg/").removeSuffix(".ogg")
            .lowercase(Locale.US)
        if (activeAmbienceKey == key && activeAmbienceStream != 0) {
            soundPool.stop(activeAmbienceStream)
            activeAmbienceStream = 0
            activeAmbienceKey = null
            return
        }
        if (pendingAmbienceKey == key) {
            pendingAmbienceKey = null
            return
        }
        val id = loaded[key]
        if (id == null) {
            pendingAmbienceKey = key
            return
        }
        startAmbienceNow(key, id)
    }

    private fun startAmbienceNow(key: String, id: Int) {
        if (activeAmbienceStream != 0) soundPool.stop(activeAmbienceStream)
        activeAmbienceStream = soundPool.play(id, .48f, .48f, 1, -1, 1f)
        activeAmbienceKey = key
        pendingAmbienceKey = null
    }

    fun release() {
        try {
            if (activeAmbienceStream != 0) soundPool.stop(activeAmbienceStream)
            soundPool.release()
        } catch (_: Exception) { }
        loaded.clear()
        soundIds.clear()
        pending.clear()
        activeAmbienceStream = 0
        activeAmbienceKey = null
    }
}
