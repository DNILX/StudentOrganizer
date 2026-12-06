#!/bin/sh
set -eu
cd "$(dirname "$0")"
if [ -n "${JAVA_HOME:-}" ]; then
    PATH="$JAVA_HOME/bin:$PATH"
    export PATH
fi
if ! command -v javac >/dev/null 2>&1; then
    echo "A JDK is required. Set JAVA_HOME or add the JDK bin folder to PATH."
    exit 1
fi
if [ -z "${JAVAFX_HOME:-}" ] || [ ! -f "$JAVAFX_HOME/lib/javafx.controls.jar" ]; then
    echo "Set JAVAFX_HOME to your platform's JavaFX SDK folder containing lib."
    exit 1
fi
mkdir -p out
javac -encoding UTF-8 --module-path "$JAVAFX_HOME/lib" --add-modules javafx.controls -d out ./src/*.java
java --module-path "$JAVAFX_HOME/lib" --add-modules javafx.controls -cp out StudentOrganizer
