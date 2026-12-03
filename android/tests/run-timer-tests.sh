#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Set ANDROID_HOME to the SDK directory}"
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}"
TEST_CLASSES=$(mktemp -d)
trap 'rm -rf "$TEST_CLASSES"' EXIT
"${JAVA_BIN}javac" --release 17 -cp "$ANDROID_HOME/platforms/android-36/android.jar" -d "$TEST_CLASSES" tests/android/os/SystemClock.java app/src/main/java/org/bareunwalking/app/WalkStore.java tests/org/bareunwalking/app/TimerTest.java
"${JAVA_BIN}java" -cp "$TEST_CLASSES:$ANDROID_HOME/platforms/android-36/android.jar" org.bareunwalking.app.TimerTest
