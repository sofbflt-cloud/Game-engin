package com.example.enginerev

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SettingsBg = Color(0xFF101116)
private val SettingsPanel = Color(0xFF20232D)
private val SettingsAlt = Color(0xFF292D38)
private val SettingsOrange = Color(0xFFFF9700)
private val SettingsMuted = Color(0xFF9297A4)

internal data class WindshieldScene(
    val name: String,
    val cost: Int,
    val kind: String,
    val skyTop: Color,
    val skyBottom: Color,
    val ground: Color,
    val sun: Color
)

internal val windshieldScenes = listOf(
    WindshieldScene("Highway Sunset", 0, "sunset", Color(0xFFB77A47), Color(0xFF39485C), Color(0xFF151820), Color(0xFFFFB45B)),
    WindshieldScene("Night City", 1500, "night", Color(0xFF101A35), Color(0xFF273B55), Color(0xFF10151D), Color(0xFFB9C8E8)),
    WindshieldScene("Desert Towers", 3000, "desert", Color(0xFFDBA66B), Color(0xFF687F9A), Color(0xFF3C3026), Color(0xFFFFD08A)),
    WindshieldScene("Village Road", 2000, "village", Color(0xFF8BB8C4), Color(0xFF597D8B), Color(0xFF243C2B), Color(0xFFE7E3B7)),
    WindshieldScene("Mountain Pass", 4000, "mountain", Color(0xFF263246), Color(0xFF6F8290), Color(0xFF202630), Color(0xFFE3E6F0)),
    WindshieldScene("Coastal Drive", 5000, "coast", Color(0xFF75B9D3), Color(0xFFCEE3DC), Color(0xFF18536A), Color(0xFFFFF0C2)),
    WindshieldScene("Diwali Night", 2500, "festival", Color(0xFF1B1738), Color(0xFF41324C), Color(0xFF161622), Color(0xFFFFB145)),
    WindshieldScene("Holi Rang", 2500, "festival", Color(0xFFB9D9E5), Color(0xFFE8B9C5), Color(0xFF365B56), Color(0xFFFFE3AA))
)

@Composable
internal fun SettingsScreen(
    language: String,
    onLanguage: (String) -> Unit,
    speedUnit: String,
    onSpeedUnit: (String) -> Unit,
    gearboxMode: String,
    onGearboxMode: (String) -> Unit,
    manualClutch: Boolean,
    onManualClutch: (Boolean) -> Unit,
    vibration: Boolean,
    onVibration: (Boolean) -> Unit,
    cockpitShake: Boolean,
    onCockpitShake: (Boolean) -> Unit,
    overheatBeep: Boolean,
    onOverheatBeep: (Boolean) -> Unit,
    shiftLights: Boolean,
    onShiftLights: (Boolean) -> Unit,
    timeOfDay: String,
    onTimeOfDay: (String) -> Unit,
    weather: String,
    onWeather: (String) -> Unit,
    wipers: String,
    onWipers: (String) -> Unit,
    mirrors: Boolean,
    onMirrors: (Boolean) -> Unit,
    garageReminders: Boolean,
    onGarageReminders: (Boolean) -> Unit,
    onRecords: () -> Unit,
    onInvite: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(SettingsBg)) {
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF1A1B20)).padding(horizontal = 20.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹", color = Color.White, fontSize = 34.sp, modifier = Modifier.clickable(onClick = onBack))
            Spacer(Modifier.width(25.dp))
            Text("SETTINGS", color = Color.White, fontSize = 21.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Black)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp)) {
            SettingSectionTitle("LANGUAGE")
            SettingPanel {
                SettingChoices(listOf("English", "Hinglish", "हिंदी"), language, onLanguage)
                Text("Menus, tips and notifications in your language.", color = SettingsMuted, fontSize = 12.sp)
            }

            SettingSectionTitle("SPEED UNITS")
            SettingPanel {
                SettingChoices(listOf("KM/H", "MPH"), speedUnit, onSpeedUnit)
                Text("Speedometer, trip, drag times, records and rev clips.", color = SettingsMuted, fontSize = 12.sp)
            }

            SettingSectionTitle("DRIVING")
            SettingPanel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Gearbox", color = Color.White, fontSize = 14.sp)
                        Text("H-pattern manual, paddles or automatic", color = SettingsMuted, fontSize = 12.sp)
                    }
                    SettingChoices(listOf("MT", "PDL", "AT"), gearboxMode, onGearboxMode, compact = true)
                }
                Divider(color = Color(0xFF626873), modifier = Modifier.padding(vertical = 10.dp))
                SettingSwitch("Manual clutch", "Clutch pedal with a bite point (H-pattern only). Dump it at idle and you stall!", manualClutch, onManualClutch)
                Divider(color = Color(0xFF626873), modifier = Modifier.padding(vertical = 10.dp))
                SettingSwitch("Vibration", "Phone vibration: engine rumble, gear shifts, limiter, buttons", vibration, onVibration)
                Divider(color = Color(0xFF626873), modifier = Modifier.padding(vertical = 10.dp))
                SettingSwitch("Cockpit shake", "Screen shake, bumps and body roll while driving", cockpitShake, onCockpitShake)
                Divider(color = Color(0xFF626873), modifier = Modifier.padding(vertical = 10.dp))
                SettingSwitch("Overheat beep", "Warning chime while the engine is too hot", overheatBeep, onOverheatBeep)
                Divider(color = Color(0xFF626873), modifier = Modifier.padding(vertical = 10.dp))
                SettingSwitch("Shift lights", "LED strip above the speed readout", shiftLights, onShiftLights)
            }

            SettingSectionTitle("WINDSHIELD")
            SettingPanel {
                SettingSubTitle("TIME OF DAY")
                SettingChoices(listOf("Real clock", "Scene", "Day", "Dusk", "Night"), timeOfDay, onTimeOfDay)
                Spacer(Modifier.height(13.dp))
                SettingSubTitle("WEATHER")
                SettingChoices(listOf("Auto", "Clear", "Rain"), weather, onWeather)
                Spacer(Modifier.height(13.dp))
                SettingSubTitle("WIPERS")
                SettingChoices(listOf("Auto", "Fast", "Off"), wipers, onWipers)
                Spacer(Modifier.height(12.dp))
                SettingSwitch("Mirrors", "Rear-view + side mirrors show the traffic behind you", mirrors, onMirrors)
            }

            SettingSectionTitle("RECORDS")
            Row(
                Modifier.fillMaxWidth().background(SettingsPanel, RoundedCornerShape(18.dp)).clickable(onClick = onRecords).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🏆", fontSize = 26.sp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Records & leaderboards", color = Color.White, fontSize = 15.sp)
                    Text("Best 0–100, ¼ mile and top speed", color = SettingsMuted, fontSize = 12.sp)
                }
                Text("›", color = SettingsMuted, fontSize = 26.sp)
            }

            SettingSectionTitle("NOTIFICATIONS")
            SettingPanel {
                SettingSwitch("Garage reminders", "Free crate ready, garage full, streak — max one a day, never at night", garageReminders, onGarageReminders)
            }

            SettingSectionTitle("CLOUD SAVE")
            SettingPanel {
                Text("Cloud save is not configured in this build. Your progress is saved on this device.", color = SettingsMuted, fontSize = 13.sp, lineHeight = 20.sp)
            }

            SettingSectionTitle("INVITE FRIENDS")
            Row(
                Modifier.fillMaxWidth().background(SettingsPanel, RoundedCornerShape(18.dp)).clickable(onClick = onInvite).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("↗", color = SettingsOrange, fontSize = 26.sp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Invite friends", color = Color.White, fontSize = 15.sp)
                    Text("Share Engine Rev Simulator", color = SettingsMuted, fontSize = 12.sp)
                }
                Text("›", color = SettingsMuted, fontSize = 26.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingSectionTitle(title: String) {
    Row(Modifier.padding(start = 7.dp, top = 16.dp, bottom = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(19.dp).background(SettingsOrange, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(10.dp))
        Text(title, color = Color.White, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingPanel(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(SettingsPanel, RoundedCornerShape(20.dp)).padding(16.dp), content = content)
}

@Composable
private fun SettingSubTitle(text: String) {
    Text(text, color = SettingsMuted, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun SettingChoices(
    choices: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    compact: Boolean = false
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 7.dp), verticalAlignment = Alignment.CenterVertically) {
        choices.forEach { choice ->
            val active = choice == selected
            Box(
                Modifier
                    .border(1.dp, if (active) SettingsOrange else SettingsAlt, RoundedCornerShape(13.dp))
                    .background(if (active) Color(0xFF3B2B17) else Color.Transparent, RoundedCornerShape(13.dp))
                    .clickable { onSelected(choice) }
                    .padding(horizontal = if (compact) 11.dp else 13.dp, vertical = if (compact) 9.dp else 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(choice, color = if (active) Color(0xFFFFB33E) else Color.White, fontSize = if (compact) 10.sp else 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SettingSwitch(title: String, description: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = Color.White, fontSize = 14.sp)
            Text(description, color = SettingsMuted, fontSize = 12.sp, lineHeight = 18.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SettingsOrange,
                checkedTrackColor = Color(0xFF624512),
                uncheckedThumbColor = Color(0xFF9AA0AA),
                uncheckedTrackColor = SettingsAlt
            )
        )
    }
}

@Composable
internal fun ScenePickerDialog(
    selectedScene: String,
    unlockedScenes: Set<String>,
    credits: Int,
    speedUnit: String,
    onSpeedUnit: (String) -> Unit,
    onChoose: (WindshieldScene) -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = SettingsPanel,
        title = {
            Column {
                Text("WINDSHIELD SCENE", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 1.7.sp)
                Text("ENGINE DEFAULT · $credits MI AVAILABLE", color = SettingsMuted, fontSize = 9.sp, letterSpacing = 1.4.sp)
            }
        },
        text = {
            Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState())) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("SPEED UNITS", color = SettingsMuted, fontSize = 10.sp, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
                    SettingChoices(listOf("KM/H", "MPH"), speedUnit, onSpeedUnit, compact = true)
                }
                Spacer(Modifier.height(13.dp))
                windshieldScenes.chunked(2).forEach { rowScenes ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowScenes.forEach { scene ->
                            val isUnlocked = scene.name in unlockedScenes
                            val isSelected = scene.name == selectedScene
                            Column(
                                Modifier.weight(1f).padding(bottom = 10.dp)
                                    .border(if (isSelected) 1.5.dp else 0.dp, if (isSelected) SettingsOrange else SettingsAlt, RoundedCornerShape(14.dp))
                                    .background(Color(0xFF151820), RoundedCornerShape(14.dp))
                                    .clickable { onChoose(scene) }
                            ) {
                                SceneThumbnail(scene, Modifier.fillMaxWidth().height(92.dp))
                                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(scene.name, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(if (isSelected) "SELECTED" else if (isUnlocked) "UNLOCKED" else "${scene.cost} MI", color = if (isSelected) SettingsOrange else SettingsMuted, fontSize = 9.sp)
                                    }
                                    if (isSelected) Text("✓", color = SettingsOrange, fontWeight = FontWeight.Black)
                                    else if (!isUnlocked) Text("▣", color = SettingsMuted, fontSize = 15.sp)
                                }
                            }
                        }
                        if (rowScenes.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Row(
                    Modifier.fillMaxWidth().border(1.dp, Color(0xFF8F7849), RoundedCornerShape(14.dp)).padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("∞", color = Color(0xFFFFD36D), fontSize = 27.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("ALL-ACCESS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Every scene, engine and part — no ads", color = SettingsMuted, fontSize = 10.sp)
                    }
                    Text("›", color = SettingsMuted, fontSize = 24.sp)
                }
                Text("Local demo build: in-app purchases and ads are not connected.", color = SettingsMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("CLOSE", color = SettingsOrange) } }
    )
}

@Composable
private fun SceneThumbnail(scene: WindshieldScene, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(listOf(scene.skyTop, scene.skyBottom)), size = size)
        val orbCenter = Offset(size.width * .72f, size.height * .28f)
        drawCircle(scene.sun.copy(alpha = .85f), size.minDimension * .13f, orbCenter)
        val hills = Path().apply {
            moveTo(0f, size.height * .68f)
            lineTo(size.width * .20f, size.height * .47f)
            lineTo(size.width * .37f, size.height * .63f)
            lineTo(size.width * .60f, size.height * .43f)
            lineTo(size.width * .78f, size.height * .62f)
            lineTo(size.width, size.height * .48f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(hills, scene.ground)
        val road = Path().apply {
            moveTo(size.width * .44f, size.height * .60f)
            lineTo(size.width * .56f, size.height * .60f)
            lineTo(size.width * 1.02f, size.height)
            lineTo(size.width * -.02f, size.height)
            close()
        }
        drawPath(road, Color(0xFF171A20))
        drawLine(Color(0xFFB7B9B6), Offset(size.width * .44f, size.height * .60f), Offset(0f, size.height), 1.5.dp.toPx())
        drawLine(Color(0xFFB7B9B6), Offset(size.width * .56f, size.height * .60f), Offset(size.width, size.height), 1.5.dp.toPx())
        for (i in 0..2) {
            val y = size.height * (.70f + i * .11f)
            drawLine(Color(0xFFFFD36D), Offset(size.width / 2, y), Offset(size.width / 2, y + 5.dp.toPx()), 1.5.dp.toPx())
        }
    }
}
