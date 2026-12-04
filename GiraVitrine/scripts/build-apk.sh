#!/usr/bin/env bash
set -euo pipefail

project=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
tools="$sdk/build-tools/35.0.0"
android_jar="$sdk/platforms/android-35/android.jar"
if [[ -z $sdk || ! -x $tools/aapt2 || ! -f $android_jar ]]; then
    printf '%s\n' 'Indique o SDK em ANDROID_HOME e instale Android 35 e Build-Tools 35.0.0.' >&2
    exit 1
fi

java_bin=""
if [[ -n ${JAVA_HOME:-} ]]; then
    java_bin="$JAVA_HOME/bin/"
fi
export PATH="${java_bin:+$java_bin:}$PATH"

mkdir -p "$project/app/build"
work=$(mktemp -d "$project/app/build/manual.XXXXXX")
trap 'rm -rf -- "$work"' EXIT
source_dir="$project/app/src/main"
mkdir -p "$work"/{classes,generated,dex}
manifest="$work/AndroidManifest.xml"
sed 's|^<manifest |<manifest package="br.com.cafecomdadosegatos.tvdeofertas" |' \
    "$source_dir/AndroidManifest.xml" > "$manifest"
output=${1:-"$project/app/build/giravitrine-0.5.1-teste.apk"}
mkdir -p "$(dirname -- "$output")"

"$tools/aapt2" compile --dir "$source_dir/res" -o "$work/resources.zip"
"$tools/aapt2" link -o "$work/base.apk" --manifest "$manifest" -I "$android_jar" \
    --java "$work/generated" -A "$source_dir/assets" "$work/resources.zip"
mapfile -d '' sources < <(find "$source_dir/java" "$work/generated" -name '*.java' -print0)
javac --release 8 -encoding UTF-8 -cp "$android_jar" -d "$work/classes" "${sources[@]}"
jar cf "$work/classes.jar" -C "$work/classes" .
"$tools/d8" --min-api 28 --lib "$android_jar" --output "$work/dex" "$work/classes.jar"
zip -q -j "$work/base.apk" "$work/dex/classes.dex"
"$tools/zipalign" -p -f 4 "$work/base.apk" "$work/aligned.apk"

signing=${XDG_DATA_HOME:-"$HOME/.local/share"}/tv-de-ofertas/assinatura-teste
if [[ ! -e $signing/teste.jks ]]; then
    (umask 077
     mkdir -p "$signing"
     openssl rand -hex 32 > "$signing/senha"
     keytool -genkeypair -noprompt -storetype PKCS12 -keystore "$signing/teste.jks" \
         -storepass:file "$signing/senha" -alias tv-de-ofertas-teste \
         -dname 'CN=TV de Ofertas Teste' -keyalg RSA -keysize 2048 -validity 3650)
fi
"$tools/apksigner" sign --min-sdk-version 28 --v4-signing-enabled false \
    --ks "$signing/teste.jks" --ks-pass "file:$signing/senha" --out "$output" "$work/aligned.apk"
"$tools/apksigner" verify --verbose --min-sdk-version 28 "$output"
"$tools/zipalign" -c 4 "$output"
printf '\nAPK: %s\n' "$output"
