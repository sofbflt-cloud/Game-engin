VEHICLE SFX ASSET IMPORT

This project contains the integration code, not the paid sound files.
Purchase/download the Vehicle SFX pack from its creator, then copy its licensed
WAV or OGG files into this folder. Do not redistribute the original audio pack.

Engine loop names expected by VehicleSoundBank (either .ogg or .wav):
engines/small_car_idle_loop
engines/small_car_low_loop
engines/small_car_mid_loop
engines/small_car_high_loop
engines/small_car_redline_loop

Repeat for these keys:
small_car, sports_car, v8_muscle, supercar, rally_car, race_car,
diesel_truck, van, sports_bike, v_twin_chopper, dirt_bike, scooter

One-shot event names expected under events/ (either .ogg or .wav):
engine_start, engine_stop, engine_rev, accelerate, brake, gear_shift, backfire

The pack may use different filenames. Rename copies to the convention above, or
adapt VehicleSoundBank.findSound() to the exact filenames in your purchased pack.
The app will continue using its built-in procedural engine synth for an engine
whose sample loops have not been imported. Audio assets are loaded from APK assets.
