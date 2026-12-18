#!/usr/bin/env bash
set -eu
mkdir -p captures
status=0
gradle connectedDebugAndroidTest -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true || status=$?
adb logcat -d -s PharmacyLife:D > captures/lifecycle.txt
for name in $(adb shell run-as ru.kearchik.pharmacy ls files | tr -d '\r' | grep -E '^[0-9]+-[a-z]+\.png$'); do
    adb exec-out run-as ru.kearchik.pharmacy cat files/"$name" > "captures/$name"
done
exit "$status"
