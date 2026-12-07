package com.example.enginerev

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sceneview.SceneView
import io.github.sceneview.rememberModelInstance
import kotlinx.coroutines.delay

private data class RemoteEngineModel(
    val title: String,
    val details: String,
    val url: String
)

private val repositoryModels = listOf(
    RemoteEngineModel(
        "Engine-X Car Engine",
        "GLB · 113 nodes · car engine assembly",
        "https://raw.githubusercontent.com/sofbflt-cloud/Engin/main/engine-x-car-engine.glb"
    ),
    RemoteEngineModel(
        "Engine-X Marine Diesel",
        "GLB · 208 nodes · six-cylinder marine diesel",
        "https://raw.githubusercontent.com/sofbflt-cloud/Engin/main/engine-x-marine-diesel-engine.glb"
    ),
    RemoteEngineModel(
        "Engine-X Turbocharger",
        "GLB · 66 nodes · turbo assembly",
        "https://raw.githubusercontent.com/sofbflt-cloud/Engin/main/engine-x-turbocharger.glb"
    ),
    RemoteEngineModel(
        "Inline-Six Diesel",
        "GLB · single mesh node · diesel engine",
        "https://raw.githubusercontent.com/sofbflt-cloud/Engin/main/inline-six-diesel-engine.glb"
    )
)

private data class SoundSample(val title: String, val category: String, val key: String)

private val repositorySounds = listOf(
    SoundSample("Sedan start", "CARS", "cars/sedan_start_01"),
    SoundSample("Sedan idle", "CARS", "cars/sedan_idle_01"),
    SoundSample("Sedan accelerate", "CARS", "cars/sedan_accelerate_01"),
    SoundSample("Sports car pass", "CARS", "cars/sports_car_pass_01"),
    SoundSample("Car horn", "CARS", "cars/car_horn_01"),
    SoundSample("Door close", "CARS", "cars/car_door_close_01"),
    SoundSample("Tyre screech", "CARS", "cars/tire_screech_01"),
    SoundSample("Gear shift", "CARS", "cars/gear_shift_01"),
    SoundSample("Car crash", "CARS", "cars/car_crash_01"),
    SoundSample("Car lock beep", "CARS", "cars/car_lock_beep_01"),
    SoundSample("Motorbike start", "BIKES", "bikes/motorbike_start_01"),
    SoundSample("Motorbike pass", "BIKES", "bikes/motorbike_pass_01"),
    SoundSample("Bicycle bell", "BIKES", "bikes/bicycle_bell_01"),
    SoundSample("Skateboard ollie", "BIKES", "bikes/skateboard_ollie_01"),
    SoundSample("Truck pass", "TRUCKS", "trucks/truck_pass_01"),
    SoundSample("Police siren", "TRUCKS", "trucks/police_siren_01"),
    SoundSample("Ambulance siren", "TRUCKS", "trucks/ambulance_siren_01"),
    SoundSample("Air brakes", "TRUCKS", "trucks/air_brakes_01"),
    SoundSample("Train pass", "RAIL", "trains/train_pass_01"),
    SoundSample("Train horn", "RAIL", "trains/train_horn_01"),
    SoundSample("Subway doors", "RAIL", "trains/subway_doors_01"),
    SoundSample("Airliner flyover", "AIR", "air/airliner_flyover_01"),
    SoundSample("Helicopter pass", "AIR", "air/helicopter_pass_01"),
    SoundSample("Quad drone", "AIR", "air/drone_quad_01"),
    SoundSample("Speedboat pass", "WATER", "water/speedboat_pass_01"),
    SoundSample("Ship horn", "WATER", "water/ship_horn_01"),
    SoundSample("Rowing", "WATER", "water/rowing_01"),
    SoundSample("Excavator", "MACHINES", "machines/excavator_01"),
    SoundSample("Forklift", "MACHINES", "machines/forklift_01"),
    SoundSample("Jackhammer", "MACHINES", "machines/jackhammer_01"),
    SoundSample("Generator", "MACHINES", "machines/generator_01"),
    SoundSample("Hydraulic press", "MACHINES", "machines/hydraulic_press_01"),
    SoundSample("Garage door", "MACHINES", "machines/garage_door_01"),
    SoundSample("Tractor", "MACHINES", "machines/tractor_01"),
    SoundSample("Race countdown", "RACE", "ui/race_countdown_01"),
    SoundSample("Race start", "RACE", "ui/race_start_01"),
    SoundSample("Checkpoint", "RACE", "ui/checkpoint_01"),
    SoundSample("Race win", "RACE", "ui/race_win_01"),
    SoundSample("City traffic loop", "AMBIENCE", "ambience/city_traffic_loop_01"),
    SoundSample("Factory loop", "AMBIENCE", "ambience/factory_loop_01")
)

@Composable
fun AssetsLibraryScreen(audio: EngineAudioEngine) {
    var selectedModel by remember { mutableIntStateOf(0) }
    var audioReady by remember { mutableStateOf(audio.vehicleAudioReady) }
    var audioError by remember { mutableStateOf(audio.vehicleAudioError) }

    LaunchedEffect(audio) {
        while (true) {
            audioReady = audio.vehicleAudioReady
            audioError = audio.vehicleAudioError
            delay(500)
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("REPOSITORY ASSETS", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
        Text(
            "3D engine previews and playable vehicle sounds loaded from your GitHub repository.",
            color = Color(0xFF9297A4), fontSize = 12.sp
        )

        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF20232D)), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("3D ENGINE MODELS", color = Color(0xFFFF9700), fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    repositoryModels.forEachIndexed { index, model ->
                        FilterChip(
                            selected = selectedModel == index,
                            onClick = { selectedModel = index },
                            label = { Text(listOf("CAR", "MARINE", "TURBO", "I6")[index], fontSize = 10.sp) }
                        )
                    }
                }
                Text(repositoryModels[selectedModel].title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(repositoryModels[selectedModel].details, color = Color(0xFF9297A4), fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.fillMaxWidth().height(280.dp)
                        .background(Color(0xFF11141B), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    SceneView(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        rememberModelInstance(modelLoader, repositoryModels[selectedModel].url)?.let { instance ->
                            ModelNode(modelInstance = instance, scaleToUnits = 1.0f, autoAnimate = true)
                        }
                    }
                    Text(
                        "If the viewer is blank, check internet access and retry the model.",
                        color = Color(0xFF9297A4), fontSize = 10.sp,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
                    )
                }
                Text(
                    "Drag to rotate · pinch to zoom. FBX reference models are retained in the repository but are not rendered by this GLB viewer.",
                    color = Color(0xFF9297A4), fontSize = 10.sp
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF20232D)), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("VEHICLE SOUND LIBRARY", color = Color(0xFFFF9700), fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp, modifier = Modifier.weight(1f))
                    Text(if (audioReady) "READY" else "LOADING", color = if (audioReady) Color(0xFF28C77A) else Color(0xFFFFB33E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "40 original selections · OGG alternatives only · first-launch download from the repository",
                    color = Color(0xFF9297A4), fontSize = 11.sp
                )
                if (!audioError.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(audioError!!, color = Color(0xFFFFB33E), fontSize = 11.sp)
                    TextButton(onClick = { audio.retryVehicleAudioDownload() }) { Text("RETRY AUDIO DOWNLOAD") }
                }
                Spacer(Modifier.height(10.dp))
                repositorySounds.groupBy { it.category }.forEach { (category, samples) ->
                    Text(category, color = Color(0xFF9297A4), fontSize = 10.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    samples.forEach { sample ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(sample.title, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            if (category == "AMBIENCE") {
                                OutlinedButton(
                                    onClick = { audio.toggleVehicleAmbience(sample.key) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                                ) { Text("TOGGLE LOOP", fontSize = 9.sp) }
                            } else {
                                Button(
                                    onClick = { audio.playVehicleSample(sample.key) },
                                    enabled = audioReady,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9700)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp)
                                ) { Text("PLAY", color = Color(0xFF101116), fontSize = 9.sp, fontWeight = FontWeight.Black) }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    "The free sampler contains one sedan idle sample, not 12 engines × 5 RPM loops. The game's synthesized RPM audio remains active as fallback.",
                    color = Color(0xFF9297A4), fontSize = 10.sp
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF20232D)), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("FORMAT & LICENSE", color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                    "The repository sampler license allows use in personal and commercial games/apps and prohibits resale or redistribution as a standalone sound pack. Its license notice is extracted with the OGG files.",
                    color = Color(0xFF9297A4), fontSize = 11.sp
                )
                Text(
                    "Root Engine-X GLB/FBX model licenses are marked unverified in ASSET-LICENSES.md. Confirm source permissions before publishing a commercial build.",
                    color = Color(0xFFFFB33E), fontSize = 11.sp
                )
            }
        }
    }
}
