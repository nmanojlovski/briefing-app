#!/usr/bin/env bash
# Records a video of the app while DemoTour (app/src/androidTest) walks through it.
# Needs a running emulator or a connected phone. The video ends up in demo.mp4.
set -u

# Build and install first, so the video doesn't start with minutes of waiting.
./gradlew installDebug installDebugAndroidTest

adb shell rm -f /sdcard/demo.mp4
adb shell screenrecord --bit-rate 8000000 --time-limit 180 /sdcard/demo.mp4 &
recorder=$!
sleep 2

adb shell am instrument -w \
  -e class com.nmanojlovski.briefing.DemoTour \
  com.nmanojlovski.briefing.test/androidx.test.runner.AndroidJUnitRunner | tee tour-output.txt

# Stop recording cleanly (Ctrl+C), so the video file is finished properly.
adb shell pkill -INT screenrecord || true
wait $recorder || true
sleep 3
adb pull /sdcard/demo.mp4 demo.mp4

grep -q "OK (1 test)" tour-output.txt # fail if the tour itself failed
