#!/usr/bin/env bash
set -euo pipefail
mkdir -p captures
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w ru.kearchik.pharmacy.test/androidx.test.runner.AndroidJUnitRunner | tee captures/tests.txt
adb logcat -d -s PharmacyLife:D > captures/lifecycle.txt
for name in $(adb shell run-as ru.kearchik.pharmacy ls files | tr -d '\r' | grep -E '^[0-9]+-[a-z]+\.png$'); do
    adb exec-out run-as ru.kearchik.pharmacy cat files/"$name" > "captures/$name"
    file "captures/$name"
done
grep -q 'OK (6 tests)' captures/tests.txt
