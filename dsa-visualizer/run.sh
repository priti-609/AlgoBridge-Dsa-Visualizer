#!/usr/bin/env bash
# One-step launcher for macOS and Linux:   ./run.sh
#  - loads GEMINI_API_KEY from a local .env file if there is one (optional; the app runs without it)
#  - checks for Java 21+
#  - uses your Maven if installed, otherwise downloads a private copy into .tools/ (no install needed)
#  - builds and starts the app
set -euo pipefail
cd "$(dirname "$0")"

MAVEN_VERSION="3.9.9"
TOOLS_DIR=".tools"

# ---- 1. optional .env file (KEY=value lines; never committed, see .gitignore) ----
if [ -f .env ]; then
  while IFS= read -r line || [ -n "$line" ]; do
    line="${line%$'\r'}"
    case "$line" in ''|'#'*) continue ;; esac
    key="${line%%=*}"; value="${line#*=}"
    key="$(echo "$key" | tr -d '[:space:]')"
    value="${value%\"}"; value="${value#\"}"; value="${value%\'}"; value="${value#\'}"
    [[ "$key" =~ ^[A-Za-z_][A-Za-z0-9_]*$ ]] && export "$key=$value"
  done < .env
fi
if [ -n "${GEMINI_API_KEY:-}${GOOGLE_API_KEY:-}" ]; then
  echo "Gemini API key found: AI features are on."
else
  echo "No Gemini API key found: the visualizer works, AI features show a setup hint. (See README.)"
fi

# ---- 2. Java 21+ ----
if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: Java was not found. Install a JDK 21 or newer (free): https://adoptium.net  then run ./run.sh again." >&2
  exit 1
fi
java_line="$(java -version 2>&1 | grep -m1 ' version "' || true)"   # skips "Picked up JAVA_TOOL_OPTIONS" noise
java_major="$(echo "$java_line" | sed -E 's/.*version "([0-9]+)[."].*/\1/')"
if ! [[ "$java_major" =~ ^[0-9]+$ ]] || [ "$java_major" -lt 21 ]; then
  echo "ERROR: Java 21 or newer is required (found: ${java_line:-unknown})." >&2
  echo "Install a JDK 21+ from https://adoptium.net and make sure it is first on your PATH." >&2
  exit 1
fi

# ---- 3. Maven: system one, or a private copy ----
if command -v mvn >/dev/null 2>&1; then
  MVN="mvn"
else
  MVN="$TOOLS_DIR/apache-maven-$MAVEN_VERSION/bin/mvn"
  if [ ! -x "$MVN" ]; then
    echo "Maven not found. Downloading a private copy (about 9 MB, one time only)..."
    mkdir -p "$TOOLS_DIR"
    base="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.tar.gz"
    archive="$TOOLS_DIR/maven.tar.gz"
    if command -v curl >/dev/null 2>&1; then
      curl -fsSL "$base" -o "$archive"; curl -fsSL "$base.sha512" -o "$archive.sha512"
    elif command -v wget >/dev/null 2>&1; then
      wget -q "$base" -O "$archive"; wget -q "$base.sha512" -O "$archive.sha512"
    else
      echo "ERROR: need curl or wget to download Maven, or install Maven yourself (https://maven.apache.org)." >&2
      exit 1
    fi
    expected="$(tr -d '[:space:]' < "$archive.sha512" | cut -c1-128)"
    if command -v sha512sum >/dev/null 2>&1; then actual="$(sha512sum "$archive" | cut -d' ' -f1)"
    else actual="$(shasum -a 512 "$archive" | cut -d' ' -f1)"; fi
    if [ "$expected" != "$actual" ]; then
      rm -f "$archive" "$archive.sha512"
      echo "ERROR: the downloaded Maven file failed its checksum. Please run ./run.sh again." >&2
      exit 1
    fi
    tar -xzf "$archive" -C "$TOOLS_DIR"
    rm -f "$archive" "$archive.sha512"
  fi
fi

# ---- 4. build and run ----
echo "Starting DSA Visualizer (the first run downloads JavaFX and takes a minute)..."
exec "$MVN" -B -ntp -q compile javafx:run
