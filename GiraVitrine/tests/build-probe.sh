#!/usr/bin/env bash
set -euo pipefail

project=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
build="$sdk/build-tools/35.0.0"
android_jar="$sdk/platforms/android-35/android.jar"
probe="$project/tests/ui-probe"
signing=${XDG_DATA_HOME:-"$HOME/.local/share"}/tv-de-ofertas/assinatura-teste
if [[ -z $sdk || ! -x $build/aapt2 || ! -f $android_jar || ! -e $signing/teste.jks ]]; then
    printf '%s\n' 'Gere o APK do painel com scripts/build-apk.sh antes de compilar o leitor de teste.' >&2
    exit 1
fi
if [[ -n ${JAVA_HOME:-} ]]; then
    export PATH="$JAVA_HOME/bin:$PATH"
fi
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
mkdir -p "$work"/{classes,dex} "$project/app/build"

"$build/aapt2" link -o "$work/base.apk" --manifest "$probe/AndroidManifest.xml" -I "$android_jar"
javac --release 8 -encoding UTF-8 -cp "$android_jar" -d "$work/classes" "$probe/Probe.java"
jar cf "$work/probe.jar" -C "$work/classes" .
"$build/d8" --min-api 28 --lib "$android_jar" --output "$work/dex" "$work/probe.jar"
zip -q -j "$work/base.apk" "$work/dex/classes.dex"
"$build/zipalign" -f 4 "$work/base.apk" "$work/aligned.apk"
"$build/apksigner" sign --ks "$signing/teste.jks" --ks-pass "file:$signing/senha" \
    --out "$project/app/build/leitor-testes.apk" "$work/aligned.apk"
