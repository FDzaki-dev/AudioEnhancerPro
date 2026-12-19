#!/usr/bin/env bash
# Batch 382: bootstrap Gradle Wrapper (direktori scratch terisolasi) — dipindah VERBATIM dari langkah di android-artifact.yml
# (logika sama dengan build.yml). Menulis gradle-wrapper-bootstrap.log. Gagal 3x = exit 1.
set -o pipefail
{
  if [ ! -f gradlew ]; then
    BOOTSTRAP_DIR=$(mktemp -d)
    echo "// scratch, cuma buat bootstrap wrapper generik" > "$BOOTSTRAP_DIR/settings.gradle.kts"
    # Batch 291: percobaan ulang (3x, jeda 15/30 dtk). Tugas `wrapper` memvalidasi URL distribusi ke
    # services.gradle.org; gangguan jaringan/CDN sesaat menggagalkannya ("Test of distribution url ...
    # failed", run325) padahal tak ada hubungannya dengan kode proyek. Status HTTP dicatat tiap gagal
    # supaya penyebab (timeout/429/5xx) terbaca di gradle-wrapper-bootstrap.log. Gagal 3x = tetap gagal.
    WRAPPER_OK=0
    for ATTEMPT in 1 2 3; do
      if ( cd "$BOOTSTRAP_DIR" && gradle wrapper --gradle-version 8.9 ); then WRAPPER_OK=1; break; fi
      echo "::warning::Bootstrap wrapper gagal (percobaan $ATTEMPT/3); cek URL: $(curl -sS -I -L -o /dev/null --max-time 20 -w 'HTTP %{http_code}' https://services.gradle.org/distributions/gradle-8.9-bin.zip 2>&1)"
      [ "$ATTEMPT" -lt 3 ] && sleep $((ATTEMPT * 15))
    done
    [ "$WRAPPER_OK" = 1 ] || exit 1
    cp "$BOOTSTRAP_DIR/gradlew" .
    cp "$BOOTSTRAP_DIR/gradlew.bat" .
    mkdir -p gradle/wrapper
    cp "$BOOTSTRAP_DIR/gradle/wrapper/gradle-wrapper.jar" gradle/wrapper/
    cp "$BOOTSTRAP_DIR/gradle/wrapper/gradle-wrapper.properties" gradle/wrapper/
    rm -rf "$BOOTSTRAP_DIR"
  fi
  chmod +x gradlew
} 2>&1 | tee gradle-wrapper-bootstrap.log
