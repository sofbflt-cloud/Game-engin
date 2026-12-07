package com.example.enginerev

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt
import kotlin.math.absoluteValue

private val Background = Color(0xFF101116)
private val Panel = Color(0xFF20232D)
private val PanelAlt = Color(0xFF292D38)
private val Orange = Color(0xFFFF9700)
private val OrangeLight = Color(0xFFFFB33E)
private val Muted = Color(0xFF9297A4)
private val Cyan = Color(0xFF57C7F2)
private val Green = Color(0xFF28C77A)

private enum class MainTab(val title: String, val glyph: String) {
    SHOP("SHOP", "▣"), TUNE("TUNE", "🔧"), RACE("RACE", "⚑"), DYNO("DYNO", "◴"),
    GARAGE("GARAGE", "▤"), ASSETS("ASSETS", "◈")
}
private enum class TuneTab(val title: String) { ENGINE("ENGINE"), EXHAUST("EXHAUST"), UPGRADES("UPGRADES"), SOUND("SOUND MIX") }

private data class EnginePreset(
    val name: String,
    val short: String,
    val cylinders: Int,
    val displacement: String,
    val hp: Int,
    val idle: Int,
    val redline: Int,
    val maxSpeed: Float,
    val category: String = "GLOBAL",
    val unlockCost: Int = 0,
    val turbo: Boolean = false,
    val powerKw: Int = (hp * 0.746f).roundToInt()
) {
    val fullName get() = "$name $displacement"
    val soundKey: String get() = when {
        name.contains("V8", ignoreCase = true) || name.contains("Muscle", ignoreCase = true) -> "v8_muscle"
        name.contains("Supercar", ignoreCase = true) -> "supercar"
        name.contains("Rally", ignoreCase = true) -> "rally_car"
        name.contains("Diesel", ignoreCase = true) || name.contains("Truck", ignoreCase = true) -> "diesel_truck"
        name.contains("V-Twin", ignoreCase = true) || name.contains("Chopper", ignoreCase = true) -> "v_twin_chopper"
        name.contains("Bike", ignoreCase = true) || name.contains("Motor", ignoreCase = true) -> "sports_bike"
        name.contains("Scooter", ignoreCase = true) -> "scooter"
        name.contains("Race", ignoreCase = true) -> "race_car"
        name.contains("Van", ignoreCase = true) -> "van"
        else -> "small_car"
    }
}
private data class CarPreset(val name: String, val engine: Int, val mass: Int, val price: Int, val description: String)
private data class Part(val id: String, val title: String, val description: String, val price: Int, val gain: Int, val icon: String)
private data class Exhaust(val title: String, val description: String, val price: Int, val tone: Float)

private val engines = listOf(
    // Starter and legacy engines
    EnginePreset("Inline-4 Economy", "I4", 4, "1.6L", 121, 850, 6500, 180f, "GLOBAL", 0, false, 90),
    EnginePreset("V8 Muscle", "V8", 8, "5.0L", 420, 800, 7200, 255f, "GLOBAL", 2800, false, 313),
    EnginePreset("V10 Sport", "V10", 10, "5.2L", 610, 900, 8500, 305f, "LEGENDS", 6200, false, 455),
    EnginePreset("V12 Supercar", "V12", 12, "6.5L", 720, 850, 9000, 330f, "LEGENDS", 12000, false, 537),
    EnginePreset("W16 Hyper", "W16", 16, "8.0L", 1001, 950, 9500, 410f, "WORLD", 25000, true, 746),
    EnginePreset("Flat-6 Boxer", "F6", 6, "3.8L", 480, 900, 7800, 285f, "WORLD", 8200, false, 358),
    // Additional catalog engines based on the supplied Garage reference
    EnginePreset("Kei Turbo I3", "I3T", 3, "660cc", 63, 950, 7200, 145f, "DESI", 1200, true, 47),
    EnginePreset("Stroker I4", "I4", 4, "2.4L", 168, 800, 6000, 205f, "GLOBAL", 2000, false, 125),
    EnginePreset("Inline-4 Sport Turbo", "I4T", 4, "2.0L", 295, 900, 7200, 260f, "GLOBAL", 2500, true, 220),
    EnginePreset("Inline-5 Turbo Rally", "I5T", 5, "2.5L", 375, 950, 7000, 275f, "WORLD", 4000, true, 280),
    EnginePreset("Inline-6 Smooth", "I6", 6, "3.0L", 335, 800, 7000, 280f, "LEGENDS", 4000, false, 250),
    EnginePreset("V-Twin Motorcycle", "VT", 2, "1.2L", 95, 1100, 7200, 190f, "GLOBAL", 1500, false, 71)
)
private val cars = listOf(
    CarPreset("City Hatch", 0, 1180, 0, "Lightweight daily driver"),
    CarPreset("American Coupe", 1, 1640, 2800, "Classic V8 street machine"),
    CarPreset("Track Special", 2, 1420, 6200, "High-revving performance car"),
    CarPreset("Italian Exotic", 3, 1510, 12000, "Naturally aspirated V12"),
    CarPreset("Hyper GT", 4, 1880, 25000, "Quad-turbo hypercar"),
    CarPreset("Rally Boxer", 5, 1360, 8200, "Responsive flat-six setup")
)
private val engineParts = listOf(
    Part("intake", "Intake", "More air, louder induction roar. Small gain everywhere.", 350, 3, "≋"),
    Part("headers", "Headers", "Free-flowing exhaust manifold: top-end power and sharper crackle.", 350, 3, "⌁"),
    Part("turbo", "Turbo", "Huge mid/top-end hit after spool-up. Bigger means more lag.", 550, 15, "◎"),
    Part("supercharger", "Supercharger", "Instant boost from idle and a distinctive gear whine.", 550, 12, "⚙"),
    Part("cams", "Camshafts", "Moves power higher up the rev range. Lumpier idle, less low-end.", 350, 3, "⌁"),
    Part("ecu", "ECU map", "Ignition and fuel remap. Higher stages also raise the rev limit.", 350, 4, "▦")
)
private val exhausts = listOf(
    Exhaust("Stock", "Factory exhaust. Quiet, deep, neighbour-friendly.", 0, .68f),
    Exhaust("Sport", "Freer flow, brighter note, a few pops on the overrun.", 900, 1.0f),
    Exhaust("Resonator Delete", "Drone and rasp — the mid-range gets aggressive.", 1500, 1.18f),
    Exhaust("Glasspack", "Old-school hot-rod crackle. Loud, raspy, burbly.", 2500, 1.32f),
    Exhaust("Racing", "Track-day system. Sharp, bright and crackly on lift-off.", 5000, 1.50f),
    Exhaust("Straight Pipe", "Maximum volume, no muffler. Competition use.", 8500, 1.60f)
)
private val universalUpgrades = listOf(
    Part("flywheel", "Lightweight Flywheel", "Engine revs up 25% faster and drops quicker on lift. Instant throttle feel.", 2500, 25, "◉"),
    Part("weight", "Weight Reduction", "-12% vehicle mass. Quicker 0–100 and sharper response in every gear.", 3000, 12, "⚒"),
    Part("overrev", "Over-Rev Kit", "+8% redline and limiter on every engine. More scream before the cut.", 6000, 8, "↗"),
    Part("gearbox", "Close-Ratio Gearbox", "Closer gear spacing keeps you in the power band. Better shift response.", 8000, 10, "Ⅲ"),
    Part("radiator", "Big Radiator", "Slows heat build-up during long high-RPM pulls.", 4000, 20, "❄")
)

class MainActivity : ComponentActivity() {
    private lateinit var engineAudio: EngineAudioEngine
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        engineAudio = EngineAudioEngine(this)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Orange, secondary = Cyan, background = Background,
                surface = Panel, onBackground = Color.White, onSurface = Color.White
            )) {
                EngineRevApp(this, engineAudio)
            }
        }
    }
    override fun onDestroy() {
        if (::engineAudio.isInitialized) engineAudio.release()
        super.onDestroy()
    }
}

@Composable
private fun EngineRevApp(context: Context, audio: EngineAudioEngine) {
    val hapticView = LocalView.current
    val prefs = remember { context.getSharedPreferences("engine_rev_save", Context.MODE_PRIVATE) }
    var currentTab by remember { mutableStateOf(MainTab.RACE) }
    var tuneTab by remember { mutableStateOf(TuneTab.ENGINE) }
    var selectedCar by remember { mutableIntStateOf(prefs.getInt("selected_car", 0).coerceIn(cars.indices)) }
    var selectedEngineIndex by remember { mutableIntStateOf(prefs.getInt("selected_engine", 0).coerceIn(engines.indices)) }
    var ownedEngines by remember {
        mutableStateOf(prefs.getStringSet("owned_engines", setOf("0"))?.mapNotNull { it.toIntOrNull() }?.toSet() ?: setOf(0))
    }
    var credits by remember { mutableIntStateOf(prefs.getInt("credits", 1448)) }
    var mileage by remember { mutableIntStateOf(prefs.getInt("mileage", 1448)) }
    var engineOn by remember { mutableStateOf(false) }
    var throttle by remember { mutableFloatStateOf(0f) }
    var brake by remember { mutableFloatStateOf(0f) }
    var rpm by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableFloatStateOf(0f) }
    var temperature by remember { mutableFloatStateOf(82f) }
    var boostPressure by remember { mutableFloatStateOf(-.4f) }
    var gear by remember { mutableIntStateOf(0) } // -1 reverse, 0 neutral, 1 drive
    var automatic by remember { mutableStateOf((prefs.getString("gearbox_mode", "MT") ?: "MT") == "AT") }
    var raceElapsed by remember { mutableFloatStateOf(0f) }
    var raceDistance by remember { mutableFloatStateOf(0f) }
    var bestQuarterMile by remember { mutableFloatStateOf(prefs.getFloat("best_quarter", 0f)) }
    var raceActive by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("READY") }
    var dynoCurrentHp by remember { mutableIntStateOf(prefs.getInt("dyno_current_hp", 0)) }
    var dynoCurrentTorque by remember { mutableIntStateOf(prefs.getInt("dyno_current_torque", 0)) }
    var dynoPreviousHp by remember { mutableIntStateOf(prefs.getInt("dyno_previous_hp", 0)) }
    var dynoPreviousTorque by remember { mutableIntStateOf(prefs.getInt("dyno_previous_torque", 0)) }
    var dynoCompareMode by remember { mutableStateOf("LAST") }
    var showEarnings by remember { mutableStateOf(false) }
    var pendingEarnings by remember { mutableIntStateOf(0) }
    var pendingHours by remember { mutableFloatStateOf(0f) }

    var exhaustIndex by remember { mutableIntStateOf(prefs.getInt("exhaust_index", 0).coerceIn(exhausts.indices)) }
    var partLevels by remember { mutableStateOf(parsePartLevels(prefs.getString("part_levels", "") ?: "")) }
    var universalOwned by remember { mutableStateOf(prefs.getStringSet("universal_owned", mutableSetOf()) ?: emptySet()) }
    var soundPreset by remember { mutableStateOf("STREET") }
    var intakeMix by remember { mutableFloatStateOf(1.0f) }
    var engineMix by remember { mutableFloatStateOf(1.0f) }
    var exhaustMix by remember { mutableFloatStateOf(1.0f) }
    var masterMix by remember { mutableFloatStateOf(1.0f) }
    var ownedCars by remember {
        mutableStateOf(prefs.getStringSet("owned_cars", mutableSetOf("0"))?.mapNotNull { it.toIntOrNull() }?.toSet() ?: setOf(0))
    }
    var showCarPicker by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showScenePicker by remember { mutableStateOf(false) }
    var showRecords by remember { mutableStateOf(false) }

    // Device-local settings, restored at launch.
    var settingsLanguage by remember { mutableStateOf(prefs.getString("settings_language", "English") ?: "English") }
    var speedUnit by remember { mutableStateOf(prefs.getString("speed_unit", "KM/H") ?: "KM/H") }
    var gearboxMode by remember { mutableStateOf(prefs.getString("gearbox_mode", "MT") ?: "MT") }
    var manualClutch by remember { mutableStateOf(prefs.getBoolean("manual_clutch", false)) }
    var vibrationEnabled by remember { mutableStateOf(prefs.getBoolean("vibration", true)) }
    var cockpitShake by remember { mutableStateOf(prefs.getBoolean("cockpit_shake", true)) }
    var overheatBeep by remember { mutableStateOf(prefs.getBoolean("overheat_beep", true)) }
    var shiftLights by remember { mutableStateOf(prefs.getBoolean("shift_lights", true)) }
    var timeOfDay by remember { mutableStateOf(prefs.getString("time_of_day", "Real clock") ?: "Real clock") }
    var weather by remember { mutableStateOf(prefs.getString("weather", "Auto") ?: "Auto") }
    var wipers by remember { mutableStateOf(prefs.getString("wipers", "Auto") ?: "Auto") }
    var mirrors by remember { mutableStateOf(prefs.getBoolean("mirrors", true)) }
    var garageReminders by remember { mutableStateOf(prefs.getBoolean("garage_reminders", false)) }
    var selectedScene by remember { mutableStateOf(prefs.getString("selected_scene", "Highway Sunset") ?: "Highway Sunset") }
    var unlockedScenes by remember { mutableStateOf(prefs.getStringSet("unlocked_scenes", setOf("Highway Sunset"))?.toSet() ?: setOf("Highway Sunset")) }
    var clutchInput by remember { mutableFloatStateOf(0f) }
    var bestTopSpeed by remember { mutableFloatStateOf(prefs.getFloat("best_top_speed", 0f)) }
    var bestZeroToHundred by remember { mutableFloatStateOf(prefs.getFloat("best_0_100", 0f)) }
    var zeroToHundredTimer by remember { mutableFloatStateOf(-1f) }

    val car = cars[selectedCar]
    val spec = engines[selectedEngineIndex]
    val activePartLevels = engineParts.associate { part ->
        part.id to (partLevels["$selectedEngineIndex:${part.id}"] ?: 0)
    }
    val levelPower = activePartLevels.values.sum() * 1.0f +
        (universalOwned.size * 2.0f)
    val hp = (spec.hp * (1f + levelPower / 100f)).roundToInt()
    val redline = (spec.redline * (if ("overrev" in universalOwned) 1.08f else 1f)).roundToInt()

    // One-time offline earnings calculation from the last app launch.
    LaunchedEffect(Unit) {
        val now = System.currentTimeMillis()
        val previous = prefs.getLong("last_open", 0L)
        if (previous > 0L) {
            val hours = ((now - previous).coerceAtLeast(0L) / 3_600_000f).coerceAtMost(8f)
            val reward = (hours * 66f).roundToInt()
            if (reward >= 10) {
                pendingHours = hours
                pendingEarnings = reward
                showEarnings = true
            }
        }
        prefs.edit().putLong("last_open", now).apply()
    }

    // Persist player progress whenever progression state changes.
    LaunchedEffect(credits, mileage, selectedCar, selectedEngineIndex, ownedEngines, bestQuarterMile, ownedCars, universalOwned, partLevels, exhaustIndex, dynoCurrentHp, dynoCurrentTorque, dynoPreviousHp, dynoPreviousTorque, bestTopSpeed, bestZeroToHundred, settingsLanguage, speedUnit, gearboxMode, manualClutch, vibrationEnabled, cockpitShake, overheatBeep, shiftLights, timeOfDay, weather, wipers, mirrors, garageReminders, selectedScene, unlockedScenes) {
        prefs.edit()
            .putInt("credits", credits)
            .putInt("mileage", mileage)
            .putInt("selected_car", selectedCar)
            .putInt("selected_engine", selectedEngineIndex)
            .putStringSet("owned_engines", ownedEngines.map { it.toString() }.toSet())
            .putFloat("best_quarter", bestQuarterMile)
            .putStringSet("owned_cars", ownedCars.map { it.toString() }.toSet())
            .putStringSet("universal_owned", universalOwned)
            .putString("part_levels", partLevels.entries.joinToString(";") { "${it.key}:${it.value}" })
            .putInt("exhaust_index", exhaustIndex)
            .putInt("dyno_current_hp", dynoCurrentHp)
            .putInt("dyno_current_torque", dynoCurrentTorque)
            .putInt("dyno_previous_hp", dynoPreviousHp)
            .putInt("dyno_previous_torque", dynoPreviousTorque)
            .putFloat("best_top_speed", bestTopSpeed)
            .putFloat("best_0_100", bestZeroToHundred)
            .putString("settings_language", settingsLanguage)
            .putString("speed_unit", speedUnit)
            .putString("gearbox_mode", gearboxMode)
            .putBoolean("manual_clutch", manualClutch)
            .putBoolean("vibration", vibrationEnabled)
            .putBoolean("cockpit_shake", cockpitShake)
            .putBoolean("overheat_beep", overheatBeep)
            .putBoolean("shift_lights", shiftLights)
            .putString("time_of_day", timeOfDay)
            .putString("weather", weather)
            .putString("wipers", wipers)
            .putBoolean("mirrors", mirrors)
            .putBoolean("garage_reminders", garageReminders)
            .putString("selected_scene", selectedScene)
            .putStringSet("unlocked_scenes", unlockedScenes)
            .apply()
    }

    // Physics and audio tick. This is intentionally a lightweight arcade model.
    LaunchedEffect(Unit) {
        var distanceCredit = 0f
        var nextOverheatBeepAt = 0L
        while (true) {
            val activeSpec = engines[selectedEngineIndex]
            val activeRedline = (activeSpec.redline * (if ("overrev" in universalOwned) 1.08f else 1f)).roundToInt()
            val activeEnginePartPower = engineParts.sumOf { partLevels["$selectedEngineIndex:${it.id}"] ?: 0 }
            val activeHp = (activeSpec.hp * (1f + (activeEnginePartPower + universalOwned.size * 2f) / 100f)).roundToInt()
            val idle = activeSpec.idle.toFloat()
            if (engineOn) {
                val boostFactor = 1f + (partLevels["$selectedEngineIndex:turbo"] ?: 0) * .12f + (partLevels["$selectedEngineIndex:supercharger"] ?: 0) * .10f
                val load = if (gear == 0) .82f else 1f
                val target = idle + throttle * (activeRedline - idle) * boostFactor * load
                val response = if ("flywheel" in universalOwned) .20f else .12f
                rpm += (target - rpm) * response
                if (brake > .1f) rpm -= brake * 420f
                if (throttle < .05f && speed < 5f) rpm = (rpm - 30f).coerceAtLeast(idle)
                if (automatic && gear == 1) {
                    if (rpm > activeRedline * .84f) rpm = activeRedline * .72f
                    if (rpm < idle) rpm = idle
                }
                val powerFactor = (activeHp / 121f).coerceAtLeast(.45f)
                val driveThrottle = if (manualClutch && clutchInput > .45f) 0f else throttle
                val accel = driveThrottle * (10.5f + powerFactor * 2.8f) / (if ("weight" in universalOwned) .88f else 1f)
                if (gear == -1) {
                    speed = (speed - accel * .04f + brake * 0.8f).coerceAtLeast(-35f)
                } else {
                    speed = (speed + accel * .05f - brake * 22f * .05f - if (throttle < .05f) .16f else 0f)
                        .coerceIn(0f, activeSpec.maxSpeed + activeHp * .04f)
                    if (gear == 0) speed = (speed - .3f).coerceAtLeast(0f)
                }
                bestTopSpeed = maxOf(bestTopSpeed, speed.absoluteValue)
                if (speed < 1f && throttle > .2f && zeroToHundredTimer < 0f) zeroToHundredTimer = 0f
                if (zeroToHundredTimer >= 0f) {
                    zeroToHundredTimer += .05f
                    if (speed >= 100f) {
                        if (bestZeroToHundred <= 0f || zeroToHundredTimer < bestZeroToHundred) bestZeroToHundred = zeroToHundredTimer
                        zeroToHundredTimer = -1f
                    } else if (throttle < .05f && speed < 1f) zeroToHundredTimer = -1f
                }
                temperature = (temperature + throttle * .015f - if ("radiator" in universalOwned) .012f else .006f).coerceIn(70f, 118f)
                boostPressure = (-.4f + throttle * (1.1f + (partLevels["$selectedEngineIndex:turbo"] ?: 0) * .18f)).coerceIn(-.4f, 2.2f)
                if (raceActive) {
                    raceElapsed += .05f
                    raceDistance += (speed.coerceAtLeast(0f) / 3.6f) * .05f
                    if (raceDistance >= 402f) {
                        raceActive = false
                        val time = raceElapsed
                        if (bestQuarterMile <= 0f || time < bestQuarterMile) bestQuarterMile = time
                        credits += 850
                        mileage += 1
                        audio.playVehicleEvent("race_win")
                        status = "QUARTER MILE COMPLETE  +850 MI"
                    }
                }
                distanceCredit += (speed.coerceAtLeast(0f) / 3600f) * .05f
                if (distanceCredit >= 1f) { mileage += 1; distanceCredit = 0f }
            } else {
                rpm = (rpm - 180f).coerceAtLeast(0f)
                speed = (speed - 2f).coerceAtLeast(0f)
                throttle = 0f
                brake = 0f
                boostPressure = -.4f
            }
            val nowMs = System.currentTimeMillis()
            if (overheatBeep && engineOn && temperature >= 110f && nowMs >= nextOverheatBeepAt) {
                audio.playOverheatWarning()
                nextOverheatBeepAt = nowMs + 1800L
            }
            audio.update(
                rpm = rpm,
                throttle = throttle,
                cylinders = activeSpec.cylinders,
                intake = intakeMix,
                engine = engineMix,
                exhaust = exhaustMix * exhausts[exhaustIndex].tone,
                master = masterMix,
                running = engineOn,
                engineKey = activeSpec.soundKey
            )
            delay(50)
        }
    }

    Surface(Modifier.fillMaxSize(), color = Background) {
        if (showSettingsScreen) {
            SettingsScreen(
                language = settingsLanguage, onLanguage = { settingsLanguage = it },
                speedUnit = speedUnit, onSpeedUnit = { speedUnit = it },
                gearboxMode = gearboxMode, onGearboxMode = { gearboxMode = it; automatic = it == "AT" },
                manualClutch = manualClutch, onManualClutch = { manualClutch = it },
                vibration = vibrationEnabled, onVibration = { vibrationEnabled = it },
                cockpitShake = cockpitShake, onCockpitShake = { cockpitShake = it },
                overheatBeep = overheatBeep, onOverheatBeep = { overheatBeep = it },
                shiftLights = shiftLights, onShiftLights = { shiftLights = it },
                timeOfDay = timeOfDay, onTimeOfDay = { timeOfDay = it },
                weather = weather, onWeather = { weather = it },
                wipers = wipers, onWipers = { wipers = it },
                mirrors = mirrors, onMirrors = { mirrors = it },
                garageReminders = garageReminders, onGarageReminders = { garageReminders = it },
                onRecords = { showRecords = true },
                onInvite = {
                    val inviteIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Try Engine Rev Simulator — tune engines, mix engine sounds and run drag tests!")
                    }
                    context.startActivity(Intent.createChooser(inviteIntent, "Invite friends"))
                },
                onBack = { showSettingsScreen = false }
            )
        } else {
            Column(Modifier.fillMaxSize()) {
                when (currentTab) {
                    MainTab.RACE -> RaceScreen(
                        car = car, spec = spec, rpm = rpm, redline = redline, speed = speed,
                        temperature = temperature, boost = boostPressure, gear = gear,
                        automatic = automatic, gearboxMode = gearboxMode,
                        engineOn = engineOn, throttle = throttle, brake = brake,
                        raceActive = raceActive, raceElapsed = raceElapsed, raceDistance = raceDistance,
                        status = status, mileage = mileage, sceneName = selectedScene, speedUnit = speedUnit,
                        timeOfDay = timeOfDay, weather = weather, wipers = wipers, mirrors = mirrors,
                        cockpitShake = cockpitShake, shiftLights = shiftLights, manualClutch = manualClutch,
                        clutchInput = clutchInput,
                        onSelectCar = { showCarPicker = true }, onSettings = { showSettingsScreen = true },
                        onSelectScene = { showScenePicker = true },
                        onEngine = { val start = !engineOn; engineOn = start; status = if (start) "ENGINE STARTED" else "ENGINE STOPPED" },
                        onGear = {
                            if (gear != it) audio.playVehicleEvent("gear_shift")
                            gear = it
                            if (vibrationEnabled) hapticView.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        }, onAutoMode = { mode -> gearboxMode = mode; automatic = mode == "AT" },
                        onThrottle = { value ->
                            if (value > 0.05f && throttle <= 0.05f) audio.playVehicleEvent("accelerate")
                            throttle = value
                        },
                        onBrake = { value ->
                            if (value > 0.05f && brake <= 0.05f) audio.playVehicleEvent("brake")
                            brake = value
                        },
                        onClutch = { clutchInput = it },
                        onRace = {
                            if (!engineOn) { status = "START ENGINE FIRST" }
                            else {
                                audio.playVehicleEvent("race_start")
                                raceActive = true; raceElapsed = 0f; raceDistance = 0f; gear = 1
                                status = "QUARTER MILE RUNNING"
                            }
                        }
                    )
                    MainTab.TUNE -> TuneScreen(
                        car = car, spec = spec, currentHp = hp, mileage = mileage, credits = credits,
                        selectedTab = tuneTab, onTab = { tuneTab = it },
                        partLevels = activePartLevels, onBuyPart = { part ->
                            val key = "$selectedEngineIndex:${part.id}"
                            val level = partLevels[key] ?: 0
                            val price = part.price * (level + 1)
                            if (credits >= price && level < 3) {
                                credits -= price
                                partLevels = partLevels + (key to level + 1)
                                status = "${part.title.uppercase()} UPGRADED"
                            } else status = if (level >= 3) "MAX LEVEL" else "NOT ENOUGH MILES"
                        },
                        exhaustIndex = exhaustIndex, onExhaust = { index ->
                            val e = exhausts[index]
                            if (index == 0 || credits >= e.price) {
                                if (index != 0) credits -= e.price
                                exhaustIndex = index
                                status = "${e.title.uppercase()} FITTED"
                            } else status = "NOT ENOUGH MILES"
                        },
                        owned = universalOwned, onUpgrade = { part ->
                            if (part.id in universalOwned) status = "ALREADY FITTED"
                            else if (credits >= part.price) { credits -= part.price; universalOwned = universalOwned + part.id; status = "${part.title.uppercase()} FITTED" }
                            else status = "NOT ENOUGH MILES"
                        },
                        soundPreset = soundPreset, onPreset = { preset ->
                            soundPreset = preset
                            when (preset) {
                                "QUIET" -> { intakeMix = .45f; engineMix = .75f; exhaustMix = .45f; masterMix = .72f }
                                "STREET" -> { intakeMix = 1f; engineMix = 1f; exhaustMix = 1f; masterMix = 1f }
                                "TRACK" -> { intakeMix = 1.25f; engineMix = 1.2f; exhaustMix = 1.35f; masterMix = 1.1f }
                                "PIPE" -> { intakeMix = 1.1f; engineMix = 1.2f; exhaustMix = 1.6f; masterMix = 1.12f }
                            }
                        },
                        intake = intakeMix, engine = engineMix, exhaust = exhaustMix, master = masterMix,
                        onMix = { id, value ->
                            when (id) { "intake" -> intakeMix = value; "engine" -> engineMix = value; "exhaust" -> exhaustMix = value; "master" -> masterMix = value }
                            soundPreset = "CUSTOM"
                        },
                        onStart = { engineOn = !engineOn }
                    )
                    MainTab.DYNO -> DynoScreen(
                        spec = spec, car = car, hp = hp, rpm = rpm, redline = redline,
                        mileage = mileage, partLevels = activePartLevels,
                        currentRunHp = dynoCurrentHp, currentRunTorque = dynoCurrentTorque,
                        previousRunHp = dynoPreviousHp, previousRunTorque = dynoPreviousTorque,
                        compareMode = dynoCompareMode, context = context,
                        onCompareMode = { dynoCompareMode = it },
                        onTest = {
                            val resultHp = hp
                            val resultTorque = (resultHp * 1.33f).roundToInt()
                            dynoPreviousHp = if (dynoCurrentHp > 0) dynoCurrentHp else spec.hp
                            dynoPreviousTorque = if (dynoCurrentTorque > 0) dynoCurrentTorque else (spec.hp * 1.33f).roundToInt()
                            dynoCurrentHp = resultHp
                            dynoCurrentTorque = resultTorque
                            status = "DYNO RUN COMPLETE"
                        },
                        onBuyPart = { part ->
                            val key = "$selectedEngineIndex:${part.id}"
                            val level = partLevels[key] ?: 0
                            val price = part.price * (level + 1)
                            if (credits >= price && level < 3) {
                                credits -= price
                                partLevels = partLevels + (key to level + 1)
                                status = "${part.title.uppercase()} UPGRADED"
                            } else status = if (level >= 3) "MAX LEVEL" else "NOT ENOUGH MILES"
                        }
                    )
                    MainTab.GARAGE -> EngineGarageScreen(
                        engines = engines, selected = selectedEngineIndex, owned = ownedEngines,
                        credits = credits, mileage = mileage, onBack = { currentTab = MainTab.RACE },
                        onSelect = { index -> selectedEngineIndex = index; rpm = 0f; speed = 0f; engineOn = false; gear = 0 },
                        onBuy = { index ->
                            val price = engines[index].unlockCost
                            if (credits >= price) {
                                credits -= price
                                ownedEngines = ownedEngines + index
                                selectedEngineIndex = index
                                rpm = 0f; speed = 0f; engineOn = false; gear = 0
                                status = "${engines[index].name.uppercase()} UNLOCKED"
                            } else status = "NOT ENOUGH MILES"
                        }
                    )
                    MainTab.ASSETS -> AssetsLibraryScreen(audio = audio)
                    MainTab.SHOP -> ShopScreen(credits = credits, mileage = mileage, onClaim = { credits += it })
                }
                BottomNavigationBar(current = currentTab, onSelect = { currentTab = it })
            }
        }
    }


    if (showEarnings) {
        AlertDialog(
            onDismissRequest = { },
            containerColor = Panel,
            title = { Text("GARAGE EARNINGS", color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp) },
            text = {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(62.dp).background(Orange, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Text("▣", color = Background, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("Away for ${pendingHours.formatHours()}", color = Muted)
                    Spacer(Modifier.height(8.dp))
                    Text("+$pendingEarnings miles", color = OrangeLight, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Text("Your engines kept earning (66/hour, max 8 h)", color = Muted, fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { credits += pendingEarnings; showEarnings = false; pendingEarnings = 0 }) {
                    Text("CLAIM", color = Orange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
    if (showCarPicker) {
        AlertDialog(
            onDismissRequest = { showCarPicker = false },
            containerColor = Panel,
            title = { Text("SELECT ENGINE / CAR") },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    cars.forEachIndexed { index, c ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                if (index in ownedCars) {
                                    selectedCar = index
                                    val engineForCar = cars[index].engine
                                    if (engineForCar in ownedEngines) selectedEngineIndex = engineForCar
                                    showCarPicker = false
                                }
                            }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(c.name, fontWeight = FontWeight.Bold)
                                Text(engines[c.engine].fullName, color = Muted, fontSize = 12.sp)
                            }
                            Text(if (index in ownedCars) "SELECT" else "${c.price} MI", color = if (index in ownedCars) Green else Orange)
                        }
                        Divider(color = PanelAlt)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCarPicker = false }) { Text("CLOSE") } }
        )
    }
    if (showScenePicker) {
        ScenePickerDialog(
            selectedScene = selectedScene,
            unlockedScenes = unlockedScenes,
            credits = credits,
            speedUnit = speedUnit,
            onSpeedUnit = { speedUnit = it },
            onChoose = { scene ->
                if (scene.name in unlockedScenes) {
                    selectedScene = scene.name
                    showScenePicker = false
                } else if (credits >= scene.cost) {
                    credits -= scene.cost
                    unlockedScenes = unlockedScenes + scene.name
                    selectedScene = scene.name
                    showScenePicker = false
                    status = "${scene.name.uppercase()} UNLOCKED"
                } else {
                    status = "NOT ENOUGH MILES"
                }
            },
            onClose = { showScenePicker = false }
        )
    }
    if (showRecords) {
        AlertDialog(
            onDismissRequest = { showRecords = false },
            containerColor = Panel,
            title = { Text("RECORDS & LEADERBOARDS", color = Color.White, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    RecordRow("BEST 0–100", if (bestZeroToHundred > 0f) "${bestZeroToHundred.format1()} s" else "—")
                    RecordRow("¼ MILE", if (bestQuarterMile > 0f) "${bestQuarterMile.format1()} s" else "—")
                    RecordRow("TOP SPEED", if (bestTopSpeed > 0f) "${(if (speedUnit == "MPH") bestTopSpeed * .621371f else bestTopSpeed).roundToInt()} $speedUnit" else "—")
                    Text("Local records only. Online leaderboards are not configured in this build.", color = Muted, fontSize = 11.sp)
                }
            },
            confirmButton = { TextButton(onClick = { showRecords = false }) { Text("DONE", color = Orange) } }
        )
    }

}

@Composable
private fun RecordRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
        Text(value, color = OrangeLight, fontSize = 18.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun ColumnScope.RaceScreen(
    car: CarPreset, spec: EnginePreset, rpm: Float, redline: Int, speed: Float,
    temperature: Float, boost: Float, gear: Int, automatic: Boolean,
    engineOn: Boolean, throttle: Float, brake: Float, raceActive: Boolean,
    raceElapsed: Float, raceDistance: Float, status: String, mileage: Int,
    gearboxMode: String, sceneName: String, speedUnit: String, timeOfDay: String,
    weather: String, wipers: String, mirrors: Boolean, cockpitShake: Boolean,
    shiftLights: Boolean, manualClutch: Boolean, clutchInput: Float,
    onSelectCar: () -> Unit, onSettings: () -> Unit, onSelectScene: () -> Unit,
    onEngine: () -> Unit, onGear: (Int) -> Unit,
    onAutoMode: (String) -> Unit, onThrottle: (Float) -> Unit, onBrake: (Float) -> Unit,
    onClutch: (Float) -> Unit, onRace: () -> Unit
) {
    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1.2f).clickable(onClick = onSelectCar)) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp).background(Color(0xFF27354D), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Text(spec.short, color = Cyan, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(car.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
                        Text("${spec.cylinders} CYL · ${spec.displacement}", color = Muted, fontSize = 10.sp)
                    }
                    Text("⌄", color = Muted, fontSize = 20.sp)
                }
            }
            MileagePill(mileage)
            Text("⚙", color = Muted, fontSize = 21.sp, modifier = Modifier.clickable(onClick = onSettings).padding(4.dp))
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(200.dp)) {
            RoadScene(Modifier.fillMaxSize(), engineOn, sceneName, weather, wipers, mirrors, cockpitShake, timeOfDay)
            Row(Modifier.fillMaxWidth().align(Alignment.TopCenter), horizontalArrangement = Arrangement.SpaceBetween) {
                MiniInfo("TRIP", "${raceDistance.format1()} m", "NEXT", "402 m")
                Column(Modifier.clickable(onClick = onSelectScene).background(Color(0xCC171A21), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 7.dp)) {
                    Text(if (weather == "Rain") "☂  RAIN" else if (timeOfDay == "Night") "☾  NIGHT" else "☀  ${timeOfDay.uppercase()}", color = Cyan, fontSize = 8.sp, letterSpacing = 1.sp)
                    Text(sceneName.uppercase(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Box(Modifier.align(Alignment.TopCenter).padding(top = 54.dp).width(120.dp).height(33.dp).background(Color(0xCC242833), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Text("──  ◇  ──", color = Color.White, fontSize = 12.sp)
            }
            Text(if (engineOn) "● REC" else "● IDLE", color = if (engineOn) Color.Red else Muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.TopEnd).padding(top = 62.dp, end = 8.dp))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RoundGauge("RPM", rpm, redline.toFloat(), "${(rpm / 1000f).format1()}", "x 1000", Modifier.weight(1f), Orange)
            val displayedSpeed = if (speedUnit == "MPH") speed.absoluteValue * .621371f else speed.absoluteValue
            val maxDisplayedSpeed = if (speedUnit == "MPH") (spec.maxSpeed + 20f) * .621371f else spec.maxSpeed + 20f
            RoundGauge("SPEED", displayedSpeed, maxDisplayedSpeed, displayedSpeed.roundToInt().toString(), speedUnit, Modifier.weight(1f), Cyan)
        }
        if (shiftLights) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(10) { index ->
                    val active = rpm / redline.coerceAtLeast(1) >= (index + 1) / 10f
                    Box(Modifier.weight(1f).height(6.dp).background(if (active) (if (index > 7) Color(0xFFE34848) else if (index > 5) Orange else Green) else PanelAlt, RoundedCornerShape(3.dp)))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            MiniMetric("${temperature.roundToInt()}°", "TEMP")
            MiniMetric("${boost.format1()} BAR", "BOOST")
            MiniMetric("${rpm.roundToInt()}", "RPM")
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1.2f).background(Panel, RoundedCornerShape(18.dp)).padding(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("MT", "PDL", "AT").forEach { mode ->
                        TextButton(onClick = { onAutoMode(mode) }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                            Text(mode, color = if (mode == gearboxMode) Orange else Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                listOf(-1 to "R", 0 to "N", 1 to "D").forEach { (value, label) ->
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp).height(48.dp)
                            .background(if (gear == value) Color(0xFF64400F) else PanelAlt, RoundedCornerShape(12.dp))
                            .border(if (gear == value) 1.5.dp else 0.dp, if (gear == value) Orange else Color.Transparent, RoundedCornerShape(12.dp))
                            .clickable { onGear(value) },
                        contentAlignment = Alignment.Center
                    ) { Text(label, color = if (gear == value) OrangeLight else Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp) }
                }
            }
            HoldPedal("BRAKE", brake, Color(0xFFB3B8C2), Modifier.weight(if (manualClutch) .65f else .75f).height(190.dp), onBrake)
            if (manualClutch && gearboxMode == "MT") {
                HoldPedal("CLUTCH", clutchInput, Cyan, Modifier.weight(.65f).height(190.dp), onClutch)
            }
            HoldPedal("THROTTLE", throttle, Orange, Modifier.weight(.9f).height(190.dp), onThrottle)
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onEngine, modifier = Modifier.fillMaxWidth().height(70.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (engineOn) Color(0xFF8C2931) else Color(0xFF24B86F)),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(if (engineOn) "■  STOP ENGINE" else "▶  START ENGINE", color = Color.White, fontSize = 18.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(if (raceActive) "QUARTER MILE · ${raceElapsed.format1()} s" else status, color = if (raceActive) Orange else Muted, fontSize = 10.sp)
                Text("${raceDistance.roundToInt()} / 402 m", color = Color.White, fontSize = 12.sp)
            }
            OutlinedButton(onClick = onRace, enabled = !raceActive, border = androidx.compose.foundation.BorderStroke(1.dp, Orange)) {
                Text("START DRAG", color = Orange, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ColumnScope.TuneScreen(
    car: CarPreset, spec: EnginePreset, currentHp: Int, mileage: Int, credits: Int,
    selectedTab: TuneTab, onTab: (TuneTab) -> Unit,
    partLevels: Map<String, Int>, onBuyPart: (Part) -> Unit,
    exhaustIndex: Int, onExhaust: (Int) -> Unit,
    owned: Set<String>, onUpgrade: (Part) -> Unit,
    soundPreset: String, onPreset: (String) -> Unit,
    intake: Float, engine: Float, exhaust: Float, master: Float,
    onMix: (String, Float) -> Unit, onStart: () -> Unit
) {
    Column(Modifier.weight(1f).fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 30.sp)
            Spacer(Modifier.width(24.dp))
            Text("TUNING GARAGE", color = Color.White, fontSize = 20.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), maxLines = 1)
            MileagePill(mileage)
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            TuneTab.values().forEach { tab ->
                Column(Modifier.clickable { onTab(tab) }.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tab.title, color = if (selectedTab == tab) Orange else Muted, fontSize = 14.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(9.dp))
                    Box(Modifier.width(if (tab == TuneTab.SOUND) 112.dp else 92.dp).height(3.dp).background(if (selectedTab == tab) Orange else Color.Transparent, RoundedCornerShape(5.dp)))
                }
            }
        }
        Divider(color = PanelAlt)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            when (selectedTab) {
                TuneTab.ENGINE -> {
                    Spacer(Modifier.height(12.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clickable { }) {
                        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("◴", color = Cyan, fontSize = 28.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("TEST ON THE DYNO", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text("Live power & torque graph, before/after, shareable sheet", color = Muted, fontSize = 12.sp)
                            }
                            Text("›", color = Muted, fontSize = 25.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF222A38)), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(spec.fullName, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("Parts here fit this engine only", color = Muted, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("$currentHp HP", fontSize = 25.sp, fontWeight = FontWeight.Black)
                                Text("estimated", color = Muted, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    engineParts.forEach { part ->
                        val level = partLevels[part.id] ?: 0
                        PartCard(part = part, level = level, onBuy = { onBuyPart(part) }, price = part.price * (level + 1))
                        Spacer(Modifier.height(10.dp))
                    }
                }
                TuneTab.EXHAUST -> {
                    Spacer(Modifier.height(12.dp))
                    Text("Exhaust fitted to ${spec.fullName}. Fit a muffler, hold REV and hear the difference instantly.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                    Spacer(Modifier.height(12.dp))
                    exhausts.forEachIndexed { index, item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Panel),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                                .border(if (index == exhaustIndex) 1.5.dp else 0.dp, if (index == exhaustIndex) Orange else Color.Transparent, RoundedCornerShape(18.dp))
                        ) {
                            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.size(58.dp).background(PanelAlt, RoundedCornerShape(12.dp)), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Text("▥", color = if (index <= exhaustIndex) Orange else Muted, fontSize = 25.sp)
                                    Text("${index + 1}/6", color = Muted, fontSize = 9.sp)
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                    Text(item.description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                                }
                                Spacer(Modifier.width(8.dp))
                                if (index == exhaustIndex) {
                                    Text("FITTED", color = Green, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                } else {
                                    Button(onClick = { onExhaust(index) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange)) {
                                        Text(if (item.price == 0) "FIT" else "${item.price} MI", color = Background, fontWeight = FontWeight.Black, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                TuneTab.UPGRADES -> {
                    Spacer(Modifier.height(12.dp))
                    Text("Universal parts — bought once, fitted to every engine.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    universalUpgrades.forEach { part ->
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(66.dp).background(Color(0xFF40321E), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                                    Text(part.icon, color = Orange, fontSize = 27.sp, fontWeight = FontWeight.Black)
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(part.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                    Text(part.description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                                }
                                Spacer(Modifier.width(7.dp))
                                if (part.id in owned) Text("FITTED", color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                else Button(onClick = { onUpgrade(part) }, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 7.dp), colors = ButtonDefaults.buttonColors(containerColor = PanelAlt)) {
                                    Text("${part.price} MI", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                TuneTab.SOUND -> {
                    Spacer(Modifier.height(14.dp))
                    Text("One-tap presets fix the classic \"intake drowns the engine\" problem. Or mix the three buses yourself.", color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("QUIET" to "☾", "STREET" to "▣", "TRACK" to "⚑", "PIPE" to "♨").forEach { (name, glyph) ->
                            Column(
                                Modifier.weight(1f).background(if (soundPreset == name) Color(0xFF332A1E) else Panel, RoundedCornerShape(15.dp))
                                    .border(if (soundPreset == name) 1.dp else 0.dp, if (soundPreset == name) Orange else Color.Transparent, RoundedCornerShape(15.dp))
                                    .clickable { onPreset(name) }.padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(glyph, color = if (soundPreset == name) Orange else Muted, fontSize = 25.sp)
                                Spacer(Modifier.height(8.dp))
                                Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(when (name) { "QUIET" -> "late night"; "STREET" -> "balanced"; "TRACK" -> "bright"; else -> "exhaust" }, color = Muted, fontSize = 9.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp)) {
                            SoundSlider("INTAKE", intake) { onMix("intake", it) }
                            Spacer(Modifier.height(18.dp))
                            SoundSlider("ENGINE", engine) { onMix("engine", it) }
                            Spacer(Modifier.height(18.dp))
                            SoundSlider("EXHAUST", exhaust) { onMix("exhaust", it) }
                            Divider(color = Color.LightGray, modifier = Modifier.padding(vertical = 16.dp))
                            SoundSlider("MASTER", master) { onMix("master", it) }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Audio latency: low-buffer AudioTrack · 48,000 Hz · procedural synthesis · no bundled audio files", color = Muted, fontSize = 10.sp, lineHeight = 16.sp)
                }
                else -> Unit
            }
        }
        Row(Modifier.fillMaxWidth().background(Panel).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(spec.fullName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("0 rpm · $currentHp HP", color = Muted, fontSize = 11.sp)
            }
            OutlinedButton(onClick = onStart, border = androidx.compose.foundation.BorderStroke(1.5.dp, Orange), shape = RoundedCornerShape(14.dp)) {
                Text("START", color = Orange, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp, modifier = Modifier.padding(horizontal = 26.dp, vertical = 7.dp))
            }
        }
    }
}

@Composable
private fun PartCard(part: Part, level: Int, price: Int, onBuy: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(58.dp).background(Color(0xFF40321E), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Text(part.icon, color = Orange, fontSize = 27.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(part.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(if (level == 0) "Stock" else "Stage $level", color = Muted, fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) { i ->
                        Box(Modifier.size(width = 12.dp, height = 18.dp).background(if (i < level) Orange else PanelAlt, RoundedCornerShape(3.dp)))
                    }
                }
            }
            Spacer(Modifier.height(9.dp))
            Text(part.description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (level >= 3) "MAX LEVEL" else "Next: Stage ${level + 1} · +${part.gain}%", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Button(onClick = onBuy, enabled = level < 3, colors = ButtonDefaults.buttonColors(containerColor = Orange), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(if (level >= 3) "MAX" else "$price MI", color = Background, fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun SoundSlider(label: String, value: Float, onValue: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.width(82.dp))
        Slider(value = value, onValueChange = onValue, valueRange = 0f..1.6f, modifier = Modifier.weight(1f), colors = SliderDefaults.colors(thumbColor = OrangeLight, activeTrackColor = Orange, inactiveTrackColor = PanelAlt))
        Text("${(value * 100).roundToInt()}%", color = Color.White, fontSize = 12.sp, modifier = Modifier.width(42.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

@Composable
private fun ColumnScope.DynoScreen(
    spec: EnginePreset,
    car: CarPreset,
    hp: Int,
    rpm: Float,
    redline: Int,
    mileage: Int,
    partLevels: Map<String, Int>,
    currentRunHp: Int,
    currentRunTorque: Int,
    previousRunHp: Int,
    previousRunTorque: Int,
    compareMode: String,
    context: Context,
    onCompareMode: (String) -> Unit,
    onTest: () -> Unit,
    onBuyPart: (Part) -> Unit
) {
    val displayedHp = if (currentRunHp > 0) currentRunHp else hp
    val displayedTorque = if (currentRunTorque > 0) currentRunTorque else (hp * 1.33f).roundToInt()
    val referenceHp = if (compareMode == "LAST" && previousRunHp > 0) previousRunHp else spec.hp
    val referenceTorque = if (compareMode == "LAST" && previousRunTorque > 0) previousRunTorque else (spec.hp * 1.33f).roundToInt()
    val difference = displayedHp - referenceHp

    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("DYNO", color = Color.White, fontSize = 21.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            MileagePill(mileage)
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151820)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF566C8C), RoundedCornerShape(24.dp))
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(Color(0xFF30291F), CircleShape), contentAlignment = Alignment.Center) {
                        Text("◴", color = Orange, fontSize = 29.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("ENGINE REV DYNO", color = Orange, fontSize = 11.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.Bold)
                        Text(spec.fullName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    listOf("LAST" to "vs last", "STOCK" to "vs stock").forEach { (mode, label) ->
                        val selected = compareMode == mode
                        OutlinedButton(
                            onClick = { onCompareMode(mode) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) Orange else PanelAlt),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (selected) Orange else Muted)
                        ) { Text(label, fontSize = 10.sp) }
                        Spacer(Modifier.width(6.dp))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("HP", color = Orange, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("Nm", color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                DynoGraph(
                    rpm = rpm,
                    redline = redline.toFloat(),
                    currentHp = displayedHp,
                    referenceHp = referenceHp,
                    currentTorque = displayedTorque,
                    referenceTorque = referenceTorque
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("2k", "3k", "4k", "5k", "6k", "7k").forEach {
                        Text(it, color = Muted, fontSize = 9.sp)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("PEAK POWER", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                        Text("$displayedHp", color = Orange, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("HP @ $redline", color = Muted, fontSize = 10.sp)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("PEAK TORQUE", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                        Text("$displayedTorque", color = Cyan, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("Nm @ 4,200", color = Muted, fontSize = 10.sp)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(if (compareMode == "LAST") "VS LAST RUN" else "VS STOCK", color = Muted, fontSize = 9.sp, letterSpacing = 1.4.sp)
                        Text("${if (difference >= 0) "+" else ""}$difference", color = if (difference >= 0) Green else OrangeLight, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("HP", color = Muted, fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(18.dp, 3.dp).background(Orange))
                    Text("  now", color = Muted, fontSize = 10.sp)
                    Spacer(Modifier.width(16.dp))
                    Box(Modifier.size(18.dp, 3.dp).background(Color(0xFF69717E)))
                    Text("  before", color = Muted, fontSize = 10.sp)
                    Spacer(Modifier.width(12.dp))
                    Box(Modifier.size(18.dp, 3.dp).background(Cyan))
                    Text("  torque", color = Muted, fontSize = 10.sp)
                    Spacer(Modifier.weight(1f))
                    Text(if (currentRunHp > 0) "measured game run" else "predicted — run the dyno", color = Muted, fontSize = 9.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text("Values are game estimates, not real vehicle test data.", color = Muted, fontSize = 9.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171A21)), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text(car.name, color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                Text("${rpm.roundToInt()} RPM · ${(rpm / redline.coerceAtLeast(1) * 100).roundToInt()}% rev range · roller simulation", color = Muted, fontSize = 10.sp)
                DynoCarIllustration(Modifier.fillMaxWidth().height(115.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onTest,
                modifier = Modifier.weight(1.35f).height(58.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("◴  START DYNO PULL", color = Background, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = .8.sp)
            }
            OutlinedButton(
                onClick = {
                    val shareText = "Engine Rev Dyno\n${spec.fullName}\nPower: $displayedHp HP\nTorque: $displayedTorque Nm"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share dyno result"))
                },
                modifier = Modifier.weight(.8f).height(58.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Cyan),
                shape = RoundedCornerShape(14.dp)
            ) { Text("↗  SHARE", color = Cyan, fontWeight = FontWeight.Black, fontSize = 12.sp) }
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).height(20.dp).background(Orange, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(10.dp))
            Text("ENGINE PARTS", color = Color.White, letterSpacing = 2.sp, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(spec.fullName, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Parts here fit this engine only", color = Muted, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("$hp HP", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Text("current setup", color = Muted, fontSize = 10.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        engineParts.forEach { part ->
            val level = partLevels[part.id] ?: 0
            PartCard(part = part, level = level, price = part.price * (level + 1), onBuy = { onBuyPart(part) })
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ColumnScope.EngineGarageScreen(
    engines: List<EnginePreset>,
    selected: Int,
    owned: Set<Int>,
    credits: Int,
    mileage: Int,
    onBack: () -> Unit,
    onSelect: (Int) -> Unit,
    onBuy: (Int) -> Unit
) {
    var category by remember { mutableStateOf("GLOBAL") }
    val categories = listOf("GLOBAL", "DESI", "LEGENDS", "WORLD")
    val filtered = engines.withIndex().filter { it.value.category == category }

    Column(Modifier.weight(1f).fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 30.sp, modifier = Modifier.clickable(onClick = onBack))
            Spacer(Modifier.width(24.dp))
            Text("GARAGE", color = Color.White, fontSize = 21.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            MileagePill(mileage)
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(26.dp)) {
            categories.forEach { tab ->
                Column(Modifier.clickable { category = tab }.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tab, color = if (category == tab) Orange else Muted, fontSize = 13.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(9.dp))
                    Box(Modifier.width(100.dp).height(3.dp).background(if (category == tab) Orange else Color.Transparent, RoundedCornerShape(4.dp)))
                }
            }
        }
        Divider(color = PanelAlt)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
            filtered.forEach { indexed ->
                val index = indexed.index
                val engine = indexed.value
                val isOwned = index in owned
                val isSelected = index == selected
                val iconColor = when (engine.category) {
                    "DESI" -> Color(0xFF77D9BD)
                    "LEGENDS" -> Color(0xFFB7A0E8)
                    "WORLD" -> Color(0xFF80C8E8)
                    else -> Color(0xFF91B6F7)
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        .border(if (isSelected) 1.5.dp else 1.dp, if (isSelected) Color(0xFF8CB5FF) else PanelAlt, RoundedCornerShape(22.dp))
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(90.dp).background(iconColor.copy(alpha = .18f), RoundedCornerShape(18.dp)).border(1.dp, iconColor.copy(alpha = .65f), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                            Text(engine.short, color = iconColor, fontSize = 25.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(engine.fullName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(5.dp))
                            Text("${engine.cylinders} cyl · ${engine.redline} rpm · ${engine.powerKw} kW${if (engine.turbo) " · turbo" else ""}", color = Muted, fontSize = 11.sp)
                            Spacer(Modifier.height(8.dp))
                            if (isSelected) {
                                Box(Modifier.background(Color(0xFF163A30), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 5.dp)) {
                                    Text("IN COCKPIT", color = Green, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                }
                            } else if (isOwned) {
                                TextButton(onClick = { onSelect(index) }, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)) {
                                    Text("SELECT ENGINE", color = Orange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Button(
                                        onClick = { onBuy(index) },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (engine.unlockCost <= credits) Orange else PanelAlt),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text("${engine.unlockCost.toString().reversed().chunked(3).joinToString(",").reversed()} MI", color = if (engine.unlockCost <= credits) Background else Muted, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text("▣ rent", color = Muted, fontSize = 10.sp)
                                }
                            }
                        }
                        if (!isOwned) {
                            Text("♙", color = Muted, fontSize = 24.sp)
                        } else if (isSelected) {
                            Text("›", color = Muted, fontSize = 27.sp)
                        }
                    }
                }
            }
            if (filtered.isEmpty()) {
                Text("No engines in this category yet.", color = Muted, modifier = Modifier.padding(20.dp))
            }
        }
    }
}

@Composable
private fun ColumnScope.ShopScreen(credits: Int, mileage: Int, onClaim: (Int) -> Unit) {
    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("MILE SHOP", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Text("Earn miles by driving and completing drag runs.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("YOUR WALLET", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
                Text("$credits MI", color = Orange, fontSize = 34.sp, fontWeight = FontWeight.Black)
                Text("Odometer: $mileage miles", color = Muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        listOf(250 to "Daily drive bonus", 850 to "Quarter-mile completion", 500 to "Garage test reward").forEach { (reward, title) ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, fontWeight = FontWeight.Bold)
                        Text("+$reward miles", color = Muted, fontSize = 11.sp)
                    }
                    Button(onClick = { onClaim(reward) }, colors = ButtonDefaults.buttonColors(containerColor = Orange)) {
                        Text("CLAIM", color = Background, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
        Text("Demo rewards are local game currency. No real-money purchases are enabled.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun BottomNavigationBar(current: MainTab, onSelect: (MainTab) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Panel).navigationBarsPadding().padding(horizontal = 7.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceAround) {
        MainTab.values().forEach { tab ->
            Column(Modifier.weight(1f).clickable { onSelect(tab) }.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tab.glyph, fontSize = 21.sp, color = if (current == tab) Orange else Muted)
                Spacer(Modifier.height(3.dp))
                Text(tab.title, color = if (current == tab) Orange else Muted, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MileagePill(value: Int = 1448) {
    Row(Modifier.background(Panel, CircleShape).border(1.dp, PanelAlt, CircleShape).padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("◴", color = Orange, fontSize = 17.sp)
        Spacer(Modifier.width(7.dp))
        Text("$value mi", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MiniInfo(top: String, value: String, bottom: String, value2: String) {
    Column(Modifier.background(Color(0xCC171A21), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 7.dp)) {
        Text(top, color = Muted, fontSize = 8.sp, letterSpacing = 1.5.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        if (bottom.isNotBlank()) {
            Text(bottom, color = Orange, fontSize = 8.sp, letterSpacing = 1.5.sp)
            Text(value2, color = OrangeLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MiniMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
        Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
    }
}

@Composable
private fun RoundGauge(title: String, value: Float, max: Float, center: String, unit: String, modifier: Modifier, color: Color) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1f)) {
            val stroke = size.minDimension * .055f
            val diameter = size.minDimension * .88f
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            drawCircle(Color(0xFF080A0F), radius = diameter / 2f, center = Offset(size.width / 2f, size.height / 2f))
            drawArc(Color(0xFF3D424E), 135f, 270f, false, topLeft, Size(diameter, diameter), style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = StrokeCap.Round))
            val fraction = (value / max.coerceAtLeast(1f)).coerceIn(0f, 1f)
            drawArc(color, 135f, 270f * fraction, false, topLeft, Size(diameter, diameter), style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = StrokeCap.Round))
            for (i in 0..10) {
                val a = Math.toRadians((135 + i * 27).toDouble())
                val r1 = diameter * .37f
                val r2 = diameter * .43f
                drawLine(Muted, Offset(size.width/2 + cos(a).toFloat()*r1, size.height/2 + sin(a).toFloat()*r1), Offset(size.width/2 + cos(a).toFloat()*r2, size.height/2 + sin(a).toFloat()*r2), 2.dp.toPx())
            }
        }
        Text(title, color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
        Text(center, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
        Text(unit, color = Muted, fontSize = 8.sp, letterSpacing = 2.sp)
    }
}

@Composable
private fun RoadScene(
    modifier: Modifier,
    engineOn: Boolean,
    sceneName: String,
    weather: String,
    wipers: String,
    mirrors: Boolean,
    cockpitShake: Boolean,
    timeOfDay: String
) {
    val scene = windshieldScenes.firstOrNull { it.name == sceneName } ?: windshieldScenes.first()
    val darkened = timeOfDay == "Night" || scene.kind == "night"
    val daySky = when (timeOfDay) {
        "Day" -> Color(0xFF74AFCB)
        "Dusk" -> Color(0xFFB96D48)
        "Night" -> Color(0xFF11182B)
        else -> scene.skyTop
    }
    Canvas(modifier.background(Color(0xFF202936))) {
        val shake = if (cockpitShake && engineOn) (sin(System.currentTimeMillis() / 70.0) * 2.0).toFloat().dp.toPx() else 0f
        drawRect(Brush.verticalGradient(listOf(if (darkened) Color(0xFF11182B) else daySky, if (weather == "Rain") Color(0xFF39434F) else scene.skyBottom)), size = size)
        val mountain = Path().apply {
            moveTo(0f, size.height*.56f); lineTo(size.width*.18f, size.height*.32f)
            lineTo(size.width*.28f, size.height*.48f); lineTo(size.width*.46f, size.height*.22f)
            lineTo(size.width*.60f, size.height*.48f); lineTo(size.width*.78f, size.height*.31f)
            lineTo(size.width, size.height*.53f); lineTo(size.width, size.height); lineTo(0f, size.height); close()
        }
        drawPath(mountain, scene.ground.copy(alpha = if (weather == "Rain") .85f else 1f))
        val road = Path().apply {
            moveTo(size.width*.43f, size.height*.48f); lineTo(size.width*.57f, size.height*.48f)
            lineTo(size.width*1.02f, size.height); lineTo(size.width*-.02f, size.height); close()
        }
        drawPath(road, Color(0xFF262B32))
        drawLine(Color(0xFFB8B6A4), Offset(size.width*.43f, size.height*.48f), Offset(0f, size.height), 3.dp.toPx())
        drawLine(Color(0xFFB8B6A4), Offset(size.width*.57f, size.height*.48f), Offset(size.width, size.height), 3.dp.toPx())
        for (i in 0..4) {
            val y = size.height*(.55f + i*.105f)
            val half = size.width*(.009f + i*.013f)
            val cx = size.width/2
            drawLine(Color(0xFFFFD66B), Offset(cx + shake, y), Offset(cx + shake, y + size.height*(.025f + i*.012f)), 3.dp.toPx() + i*1.2f)
        }
        if (engineOn) {
            drawCircle(Orange.copy(alpha = .10f), size.width*.20f, Offset(size.width/2, size.height*.88f))
        }
        if (weather == "Rain") {
            for (i in 0..26) {
                val x = (i * 47f % size.width)
                val y = (i * 31f % size.height)
                drawLine(Color(0xFFB8D0DC).copy(alpha = .35f), Offset(x, y), Offset(x - 5.dp.toPx(), y + 14.dp.toPx()), 1.dp.toPx())
            }
        }
        if (wipers != "Off" && weather == "Rain") {
            drawLine(Color(0xFF15191F), Offset(size.width*.16f, size.height*.95f), Offset(size.width*.40f, size.height*.53f), 5.dp.toPx(), cap = StrokeCap.Round)
            if (wipers == "Fast") {
                drawLine(Color(0xFF15191F), Offset(size.width*.84f, size.height*.95f), Offset(size.width*.60f, size.height*.53f), 5.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        if (mirrors) {
            drawRoundRect(Color(0xFF141820), Offset(size.width*.015f, size.height*.70f), Size(size.width*.19f, size.height*.16f), androidx.compose.ui.geometry.CornerRadius(9.dp.toPx()))
            drawRoundRect(Color(0xFF141820), Offset(size.width*.795f, size.height*.70f), Size(size.width*.19f, size.height*.16f), androidx.compose.ui.geometry.CornerRadius(9.dp.toPx()))
            drawLine(Color(0xFF8E9BAA), Offset(size.width*.03f, size.height*.83f), Offset(size.width*.18f, size.height*.74f), 1.dp.toPx())
            drawLine(Color(0xFF8E9BAA), Offset(size.width*.82f, size.height*.74f), Offset(size.width*.97f, size.height*.83f), 1.dp.toPx())
        }
    }
}

@Composable
private fun DynoGraph(
    rpm: Float,
    redline: Float,
    currentHp: Int,
    referenceHp: Int,
    currentTorque: Int,
    referenceTorque: Int
) {
    Canvas(Modifier.fillMaxWidth().height(245.dp)) {
        val left = size.width * .08f
        val right = size.width * .96f
        val top = size.height * .08f
        val bottom = size.height * .90f
        val chartW = right - left
        val chartH = bottom - top
        for (i in 0..4) {
            val y = top + chartH * i / 4f
            drawLine(Color(0xFF2D313B), Offset(left, y), Offset(right, y), 1.dp.toPx())
        }
        for (i in 0..5) {
            val x = left + chartW * i / 5f
            drawLine(Color(0xFF242832), Offset(x, top), Offset(x, bottom), 1.dp.toPx())
        }
        fun drawCurve(peak: Int, isTorque: Boolean, color: Color, width: Float) {
            val path = Path()
            val peakPosition = if (isTorque) .48f else .74f
            val amplitude = if (isTorque) .64f else .72f
            for (i in 0..120) {
                val t = i / 120f
                val distance = (t - peakPosition) / if (isTorque) .48f else .40f
                val bell = kotlin.math.exp((-distance * distance * 1.7f).toDouble()).toFloat()
                val normalized = (.12f + amplitude * bell) * (peak.coerceAtLeast(1) / maxOf(currentHp, referenceHp, currentTorque, referenceTorque, 1).toFloat()).coerceIn(.48f, 1.0f)
                val y = bottom - normalized.coerceIn(.05f, .92f) * chartH
                val x = left + t * chartW
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color, style = androidx.compose.ui.graphics.drawscope.Stroke(width, cap = StrokeCap.Round))
        }
        drawCurve(referenceHp, false, Color(0xFF747B88).copy(alpha = .75f), 2.dp.toPx())
        drawCurve(referenceTorque, true, Cyan.copy(alpha = .42f), 2.dp.toPx())
        drawCurve(currentTorque, true, Cyan, 2.5.dp.toPx())
        drawCurve(currentHp, false, Orange, 3.dp.toPx())
        val markerX = left + chartW * (rpm / redline.coerceAtLeast(1f)).coerceIn(0f, 1f)
        drawLine(Cyan.copy(alpha = .75f), Offset(markerX, top), Offset(markerX, bottom), 1.5.dp.toPx())
    }
}

@Composable
private fun DynoCarIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val baseY = size.height * .78f
        drawRect(Color(0xFF252A34), Offset(0f, baseY), Size(size.width, size.height - baseY))
        for (i in 0..12) {
            val x = i * size.width / 12f
            drawLine(Color(0xFF5A4B2D), Offset(x, baseY), Offset(x + size.width * .035f, size.height), 5.dp.toPx())
        }
        val body = Path().apply {
            moveTo(size.width * .18f, baseY * .62f)
            lineTo(size.width * .27f, baseY * .35f)
            lineTo(size.width * .40f, baseY * .20f)
            lineTo(size.width * .62f, baseY * .20f)
            lineTo(size.width * .77f, baseY * .42f)
            lineTo(size.width * .87f, baseY * .53f)
            lineTo(size.width * .87f, baseY * .73f)
            lineTo(size.width * .14f, baseY * .73f)
            close()
        }
        drawPath(body, Brush.linearGradient(listOf(Color(0xFF9BC8FF), Color(0xFF42699D))))
        val window = Path().apply {
            moveTo(size.width * .31f, baseY * .36f)
            lineTo(size.width * .42f, baseY * .23f)
            lineTo(size.width * .60f, baseY * .23f)
            lineTo(size.width * .70f, baseY * .42f)
            lineTo(size.width * .31f, baseY * .42f)
            close()
        }
        drawPath(window, Color(0xFF17212E))
        listOf(.30f, .72f).forEach { x ->
            val center = Offset(size.width * x, baseY * .73f)
            drawCircle(Color(0xFF080A0E), size.height * .18f, center)
            drawCircle(Color(0xFF9299A5), size.height * .105f, center)
            drawCircle(Color(0xFF303641), size.height * .045f, center)
        }
        drawLine(Orange, Offset(size.width*.15f, baseY*.81f), Offset(size.width*.10f, baseY), 3.dp.toPx())
        drawLine(Orange, Offset(size.width*.87f, baseY*.81f), Offset(size.width*.93f, baseY), 3.dp.toPx())
    }
}

@Composable
private fun HoldPedal(label: String, amount: Float, color: Color, modifier: Modifier, onChange: (Float) -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    Column(
        modifier.background(Panel, RoundedCornerShape(20.dp))
            .border(if (pressed) 1.5.dp else 1.dp, if (pressed) color else PanelAlt, RoundedCornerShape(20.dp))
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    pressed = true
                    onChange(1f)
                    try { awaitRelease() } finally { pressed = false; onChange(0f) }
                })
            }.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text("≋", color = if (pressed) color else Muted, fontSize = 21.sp)
        Text(label, color = Muted, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text("${(if (pressed) 100 else amount.times(100).roundToInt())}%", color = if (pressed) color else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
    }
}

private fun parsePartLevels(raw: String): Map<String, Int> = raw.split(";").mapNotNull {
    val pair = it.split(":")
    if (pair.size == 2) pair[0] to (pair[1].toIntOrNull() ?: 0) else null
}.toMap()

private fun Float.format1() = String.format(java.util.Locale.US, "%.1f", this)
private fun Float.formatHours(): String = if (this < 1f) "${(this * 60).roundToInt()} min" else "${format1()} h"
