#!/bin/sh

# Gradle startup script for GitHub Actions / Linux
# Download wrapper jar if missing
if [ ! -f "$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar" ]; then
    echo "Gradle wrapper jar not found, downloading..."
    mkdir -p "$(dirname "$0")/gradle/wrapper"
    curl -L -o "$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar" \
        "https://github.com/gradle/gradle/raw/master/gradle/wrapper/gradle-wrapper.jar"
fi

exec "$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar" "$@"
