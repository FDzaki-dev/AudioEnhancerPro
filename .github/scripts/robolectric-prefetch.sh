#!/usr/bin/env bash
# Batch 382: unduh sekali JAR Robolectric android-all (retry 4x + SHA-1) — dipindah VERBATIM dari android-artifact.yml.
# Env: ROBO_ANDROID_ALL, GITHUB_OUTPUT. Output: java_opts (kosong = mode online lama).
set +e
V="$ROBO_ANDROID_ALL"
DIR="$HOME/.robolectric-android-all"
JAR="$DIR/android-all-instrumented-$V.jar"
URL="https://repo1.maven.org/maven2/org/robolectric/android-all-instrumented/$V/android-all-instrumented-$V.jar"
mkdir -p "$DIR"
verify() { [ -s "$1" ] && unzip -tq "$1" > /dev/null 2>&1; }
if verify "$JAR"; then
  echo "Cache hit: JAR Robolectric sudah ada, 0 unduhan."
else
  rm -f "$JAR"
  for A in 1 2 3 4; do
    if curl -fsSL --connect-timeout 15 --max-time 300 -o "$JAR.part" "$URL" && verify "$JAR.part"; then
      EXP=$(curl -fsSL --connect-timeout 15 --max-time 30 "$URL.sha1" 2> /dev/null | cut -d' ' -f1 | tr -d '[:space:]')
      ACT=$(sha1sum "$JAR.part" | cut -d' ' -f1)
      if [ -z "$EXP" ] || [ "$EXP" = "$ACT" ]; then
        mv "$JAR.part" "$JAR"
        break
      fi
      echo "::warning::SHA-1 JAR Robolectric tidak cocok (percobaan $A/4)."
    fi
    rm -f "$JAR.part"
    if [ "$A" -lt 4 ]; then
      echo "::warning::Unduh JAR Robolectric gagal (percobaan $A/4); ulang dalam $((A * 15)) dtk."
      sleep $((A * 15))
    fi
  done
fi
if verify "$JAR"; then
  echo "java_opts=-Drobolectric.offline=true -Drobolectric.dependency.dir=$DIR" >> "$GITHUB_OUTPUT"
  echo "Robolectric OFFLINE siap ($(du -h "$JAR" | cut -f1))."
else
  echo "java_opts=" >> "$GITHUB_OUTPUT"
  echo "::warning::JAR Robolectric tidak tersedia setelah 4 percobaan; tes jalan mode ONLINE seperti sebelumnya (tes Robolectric bisa gagal karena jaringan)."
fi
exit 0
