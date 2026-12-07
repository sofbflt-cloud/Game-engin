#!/usr/bin/env bash
# Local build: requires JDK 17, Android SDK (platform 36) and Gradle 8.13 on PATH.
set -e
gradle :app:assembleRelease
echo "APK: app/build/outputs/apk/release/"
