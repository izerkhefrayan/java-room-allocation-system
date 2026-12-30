#!/bin/sh
# Telecharge JUnit 5 dans lib/junit.jar (Linux / macOS)
set -e
version="1.11.4"
url="https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$version/junit-platform-console-standalone-$version.jar"
sha256="b016ef6b1c3454d6d7c2c88ce081dabf289699686af6622d6e4e2e1b54b4a2fc"
lib="$(cd "$(dirname "$0")" && pwd)/lib"
jar="$lib/junit.jar"

verifier() {
    if command -v sha256sum >/dev/null 2>&1; then
        somme=$(sha256sum "$1" | cut -d' ' -f1)
    else
        somme=$(shasum -a 256 "$1" | cut -d' ' -f1)
    fi
    [ "$somme" = "$sha256" ]
}

mkdir -p "$lib"
if [ -f "$jar" ] && verifier "$jar"; then
    echo "JUnit est deja installe."
    exit 0
fi

echo "Telechargement de JUnit $version..."
if command -v curl >/dev/null 2>&1; then
    curl -fL -o "$jar.tmp" "$url"
else
    wget -O "$jar.tmp" "$url"
fi
if ! verifier "$jar.tmp"; then
    echo "Le fichier telecharge est incorrect. Relancez le script." >&2
    exit 1
fi
mv "$jar.tmp" "$jar"
echo "JUnit installe dans $jar"
