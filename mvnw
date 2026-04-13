#!/bin/sh
set -e

BASE_DIR=$(cd "$(dirname "$0")"; pwd -P)
WRAPPER_DIR="$BASE_DIR/.mvn/wrapper"
WRAPPER_PROPS="$WRAPPER_DIR/maven-wrapper.properties"

if [ ! -f "$WRAPPER_PROPS" ]; then
  echo "Missing $WRAPPER_PROPS"
  exit 1
fi

DISTRIBUTION_URL=$(grep '^distributionUrl=' "$WRAPPER_PROPS" | cut -d'=' -f2-)
if [ -z "$DISTRIBUTION_URL" ]; then
  echo "distributionUrl is not set in $WRAPPER_PROPS"
  exit 1
fi

MAVEN_ARCHIVE=$(basename "$DISTRIBUTION_URL")
MAVEN_VERSION=$(echo "$MAVEN_ARCHIVE" | sed -E 's/apache-maven-([0-9.]+)-bin.zip/\1/')
MAVEN_HOME="$WRAPPER_DIR/apache-maven-$MAVEN_VERSION"
MAVEN_BIN="$MAVEN_HOME/bin/mvn"

if [ ! -x "$MAVEN_BIN" ]; then
  mkdir -p "$WRAPPER_DIR"
  TMP_ZIP="$WRAPPER_DIR/$MAVEN_ARCHIVE"

  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$DISTRIBUTION_URL" -o "$TMP_ZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$DISTRIBUTION_URL" -O "$TMP_ZIP"
  else
    echo "Neither curl nor wget is available to download Maven."
    exit 1
  fi

  unzip -q -o "$TMP_ZIP" -d "$WRAPPER_DIR"
  rm -f "$TMP_ZIP"
fi

exec "$MAVEN_BIN" "$@"
