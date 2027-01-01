#!/usr/bin/env bash
# Membangun dan menandatangani APK. Perlu variabel KEYSTORE dan KEYSTORE_PASSWORD.
set -euo pipefail
cd "$(dirname "$0")"
: "${KEYSTORE:?KEYSTORE belum diisi}" "${KEYSTORE_PASSWORD:?KEYSTORE_PASSWORD belum diisi}"
export KEYSTORE_PASSWORD
JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
VERSION=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml)

rm -rf obj bin
mkdir -p obj bin
javac --release 8 -Xlint:-options -cp "$JAR" -d obj src/n1/mysapansa/sharkart/evo/*.java
dalvik-exchange --dex --output=bin/classes.dex obj
aapt package -f -M AndroidManifest.xml -S res -A assets -I "$JAR" -F bin/unsigned.apk
(cd bin && aapt add unsigned.apk classes.dex)
zipalign -f -p 4 bin/unsigned.apk bin/aligned.apk
apksigner sign --ks "$KEYSTORE" --ks-pass env:KEYSTORE_PASSWORD \
  --out "bin/MySAPANSA-$VERSION.apk" bin/aligned.apk
apksigner verify "bin/MySAPANSA-$VERSION.apk"
rm -f bin/*.idsig
echo "Selesai: bin/MySAPANSA-$VERSION.apk"
