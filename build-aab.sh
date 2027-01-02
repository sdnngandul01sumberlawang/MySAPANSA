#!/usr/bin/env bash
# Membuat AAB untuk Play Store. Dijalankan setelah build.sh (memakai bin/classes.dex).
set -euo pipefail
cd "$(dirname "$0")"
: "${KEYSTORE:?}" "${KEYSTORE_PASSWORD:?}"
export KEYSTORE_PASSWORD
VERSION=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml)
AAPT2=$(ls -d "${ANDROID_HOME:-/none}"/build-tools/*/aapt2 2>/dev/null | sort -V | tail -1 || true)
AAPT2=${AAPT2:-aapt2}
JAR="${ANDROID_HOME:-/none}/platforms/android-36/android.jar"
W=bin/aab
rm -rf "$W"; mkdir -p "$W/base/manifest" "$W/base/dex" "$W/assets"
cp -r assets/. "$W/assets/"
touch "$W/assets/playstore"   # mematikan fitur update GitHub (dilarang Play Store)
cp AndroidManifest.xml "$W/AndroidManifest.xml"
if [ -f "$JAR" ]; then
  # Play Store mensyaratkan target API 36.
  sed -i 's/targetSdkVersion="33"/targetSdkVersion="36"/; s/<application /<application android:enableOnBackInvokedCallback="false" /' "$W/AndroidManifest.xml"
else
  JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
  echo "PERINGATAN: android-36 tidak ada, AAB ini masih target API 33"
fi
"$AAPT2" compile --dir res -o "$W/res.zip"
"$AAPT2" link --proto-format -I "$JAR" --manifest "$W/AndroidManifest.xml" -A "$W/assets" -o "$W/proto.apk" "$W/res.zip"
unzip -q "$W/proto.apk" -d "$W/base"
mv "$W/base/AndroidManifest.xml" "$W/base/manifest/"
cp bin/classes.dex "$W/base/dex/"
(cd "$W/base" && zip -qr ../base.zip .)
[ -f bin/bundletool.jar ] || curl -fsSL -o bin/bundletool.jar https://github.com/google/bundletool/releases/download/1.17.2/bundletool-all-1.17.2.jar
java -jar bin/bundletool.jar build-bundle --modules="$W/base.zip" --output="bin/MySAPANSA-$VERSION.aab"
jarsigner -keystore "$KEYSTORE" -storepass:env KEYSTORE_PASSWORD -keypass:env KEYSTORE_PASSWORD \
  -sigalg SHA256withRSA -digestalg SHA-256 "bin/MySAPANSA-$VERSION.aab" mysapansa >/dev/null
echo "Selesai: bin/MySAPANSA-$VERSION.aab"
