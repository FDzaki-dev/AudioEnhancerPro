#!/usr/bin/env bash
# Batch 382: jalankan SATU bagian analisis (matrix `part` di android-artifact.yml). Perintah Gradle PERSIS sama dengan 5 invocation serial
# sebelumnya (B201/B356); kini tiap bagian di runner sendiri (paralel). NON-BLOCKING: `set +e`, selalu exit 0; kode keluar Gradle
# ditulis ke gradle-exit-<part>.txt (`<NAMA>_EXIT=<n>`), log ke gradle-<part>.log. Tiap invocation tetap `--no-build-cache` (tugas dari
# cache tak mencetak peringatan kompilator -> 0 peringatan bisa berarti "dari cache", bukan "bersih").
# usage: ci-part.sh <static|typed|arch|spotbugs|test>     Env: RUNNER_TEMP (gradle-retry.sh ada di sana)
set +e
PART="$1"
G="$RUNNER_TEMP/gradle-retry.sh"
case "$PART" in
  static)
    "$G" gradle-static.log detekt lintDebug --continue --no-build-cache
    echo "STATIC_EXIT=$?" > gradle-exit-static.txt ;;
  typed)
    "$G" gradle-typed.log detektDebug --continue --no-build-cache
    echo "TYPED_EXIT=$?" > gradle-exit-typed.txt ;;
  arch)
    GRADLE_NET_RETRIES=1 "$G" gradle-arch.log testDebugUnitTest --tests "com.audioenhancer.booster.ArchitectureTest" --continue --no-build-cache --no-configuration-cache
    echo "ARCH_EXIT=$?" > gradle-exit-arch.txt ;;
  spotbugs)
    "$G" gradle-spotbugs.log spotbugsDebug -Pboomly.spotbugs=true --no-build-cache --no-configuration-cache
    echo "SPOTBUGS_EXIT=$?" > gradle-exit-spotbugs.txt ;;
  test)
    GRADLE_NET_RETRIES=1 "$G" gradle-test.log testDebugUnitTest --continue --no-build-cache
    echo "TEST_EXIT=$?" > gradle-exit-test.txt ;;
  *)
    echo "ci-part.sh: bagian tidak dikenal: '$PART'" ; echo "UNKNOWN_EXIT=2" > "gradle-exit-$PART.txt" ;;
esac
# Hindari tabrakan saat penggabungan `lf-part-*` (`merge-multiple`): tiap berkas laporan HANYA berasal dari bagian pemiliknya.
#  - arch menjalankan tes terfilter: hasil JUnit-nya tak boleh ikut (bisa menyamarkan kegagalan bagian `test` sebagai "lulus 12 tes");
#  - test juga menjalankan ArchitectureTest: laporan ArchUnit milik bagian `arch`;
#  - typed: `detekt.xml` (detekt polos) milik bagian `static`.
case "$PART" in
  arch)  rm -rf app/build/test-results ;;
  test)  rm -rf app/build/reports/archunit ;;
  typed) rm -f app/build/reports/detekt/detekt.xml ;;
esac
cat "gradle-exit-$PART.txt" 2>/dev/null
exit 0
