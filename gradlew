#!/usr/bin/env sh
set -eu
GRADLE_VERSION="9.6.0"
: "${GRADLE_USER_HOME:=$HOME/.gradle}"
INSTALL_ROOT="$GRADLE_USER_HOME/roomlab-gradle"
INSTALL_DIR="$INSTALL_ROOT/gradle-$GRADLE_VERSION"
if [ ! -x "$INSTALL_DIR/bin/gradle" ]; then
    mkdir -p "$INSTALL_ROOT"
    ARCHIVE="$INSTALL_ROOT/gradle-$GRADLE_VERSION-bin.zip"
    if command -v curl >/dev/null 2>&1; then
        curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$ARCHIVE"
    elif command -v wget >/dev/null 2>&1; then
        wget -O "$ARCHIVE" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    else
        echo "Install curl or wget to download Gradle $GRADLE_VERSION." >&2
        exit 1
    fi
    unzip -q -o "$ARCHIVE" -d "$INSTALL_ROOT"
    rm -f "$ARCHIVE"
fi
exec "$INSTALL_DIR/bin/gradle" "$@"
