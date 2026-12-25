#!/usr/bin/env bash
# Batch 382: perakit laporan `laporan-untuk-claude.txt` — DIPINDAH VERBATIM dari langkah "Create Compact Report for Claude"
# (android-artifact.yml) ke skrip ini agar job fan-in ringkas. Logika/format laporan TIDAK diubah.
# Masukan (di direktori kerja = akar repo): hasil gabungan artifact `lf-part-*` (gradle-*.log, gradle-exit.txt, app/build/reports/**,
# app/build/test-results/**). Bagian yang tak ada => NOT VERIFIED (alat gagal != lulus).
# Env: REPO_NAME RUN_NUMBER RUN_ID COMMIT_SHA REF_NAME GITHUB_STEP_SUMMARY.
set +e
DET_XML=app/build/reports/detekt/detekt.xml
DETT_XML=$(find app/build/reports/detekt -maxdepth 1 -name '*.xml' ! -name 'detekt.xml' 2>/dev/null | head -n 1)
LINT_XML=app/build/reports/lint-results-debug.xml
LINT_TXT=app/build/reports/lint-results-debug.txt
TEST_DIR=app/build/test-results/testDebugUnitTest
ARCH=app/build/reports/archunit/archunit-report.txt
SARIF=app/build/reports/spotbugs/spotbugs.sarif
STATIC_EXIT=$(sed -n 's/^STATIC_EXIT=//p' gradle-exit.txt 2>/dev/null | head -n 1)
TYPED_EXIT=$(sed -n 's/^TYPED_EXIT=//p' gradle-exit.txt 2>/dev/null | head -n 1)
TEST_EXIT=$(sed -n 's/^TEST_EXIT=//p' gradle-exit.txt 2>/dev/null | head -n 1)
ARCH_EXIT=$(sed -n 's/^ARCH_EXIT=//p' gradle-exit.txt 2>/dev/null | head -n 1)
SPOTBUGS_EXIT=$(sed -n 's/^SPOTBUGS_EXIT=//p' gradle-exit.txt 2>/dev/null | head -n 1)
STATIC_EXIT=${STATIC_EXIT:-n/a}
TYPED_EXIT=${TYPED_EXIT:-n/a}
TEST_EXIT=${TEST_EXIT:-n/a}
ARCH_EXIT=${ARCH_EXIT:-n/a}
SPOTBUGS_EXIT=${SPOTBUGS_EXIT:-n/a}
A_VIOL=""
: > report-arch.tmp
: > report-sarif.tmp
: > report-static.tmp
: > report-test.tmp
: > report-kwarn.tmp

# Kutipan akar masalah dari log Gradle (tanpa baris stack frame): blok FAILURE/"What went wrong",
# baris kompilasi `e:`, task FAILED, lalu ekor log.
excerpt() {
  [ -f "$1" ] || { echo "(log $1 tidak ada)"; return; }
  echo "-- AKAR MASALAH (kutipan $1) --"
  sed -n '/^FAILURE:/,/^\* Try:/p' "$1" | grep -v -E '^\s+at ' | head -n 60
  grep -E '^e: |^> Task .* FAILED|Script compilation error|Could not resolve|Unresolved reference|No such file' "$1" | head -n 30
  echo "-- EKOR LOG $1 (40 baris terakhir, tanpa stack frame) --"
  grep -v -E '^\s+at ' "$1" | tail -n 40
}

# detekt_report <label> <xml> <berkas-detail>: cetak 1 baris ringkasan, detail temuan ditambahkan ke
# <berkas-detail>. Status 1 = laporan XML tidak ada (NOT VERIFIED).
detekt_report() {
  label="$1"; xml="$2"; out="$3"
  if [ -n "$xml" ] && [ -f "$xml" ]; then
    n=$(grep -c '<error ' "$xml" 2>/dev/null)
    n=${n:-0}
    if [ "$n" = "0" ]; then
      echo "$label: ✅ LULUS (0 temuan)"
    else
      echo "$label: ❌ $n temuan"
      {
        echo "$label (maks 60):"
        awk 'function dec(x) { gsub(/&quot;/, "\"", x); gsub(/&apos;/, "\047", x); gsub(/&lt;/, "<", x); gsub(/&gt;/, ">", x); gsub(/&amp;/, "\\&", x); return x } /<file name=/ { match($0, /name="[^"]*"/); f = substr($0, RSTART + 6, RLENGTH - 7); sub(/.*\/com\/audioenhancer\/booster\//, "", f) } /<error / { match($0, /line="[0-9]+"/); l = substr($0, RSTART + 6, RLENGTH - 7); match($0, /message="[^"]*"/); m = dec(substr($0, RSTART + 9, RLENGTH - 10)); match($0, /source="[^"]*"/); s = substr($0, RSTART + 8, RLENGTH - 9); print "- " s " @ " f ":" l " - " substr(m, 1, 140) }' "$xml" | head -n 60
      } >> "$out"
    fi
    return 0
  fi
  echo "$label: ❔ NOT VERIFIED (laporan XML tidak terbentuk; lihat kutipan log)"
  echo "Laporan XML $label tidak ada." >> "$out"
  return 1
}

# --- ArchUnit (Batch 201): baris [PASS] dibuang, hanya header + pelanggaran. Status HANYA dari berkas laporan
#     yang ditulis `ArchitectureTest` (ARCHUNIT_STATUS=OK); tak ada berkas / status bukan OK -> NOT VERIFIED ---
NEED_ARCH_LOG=0
if [ -s "$ARCH" ]; then
  A_STATUS=$(sed -n 's/^ARCHUNIT_STATUS=//p' "$ARCH" | head -n 1)
  if [ "$A_STATUS" = "OK" ]; then
    A_VIOL=$(sed -n 's/^VIOLATIONS=//p' "$ARCH" | head -n 1)
    A_RULES=$(sed -n 's/^RULES=//p' "$ARCH" | head -n 1)
    if [ "$A_VIOL" = "0" ]; then
      ARCH_SUMMARY="ArchUnit: ✅ LULUS (${A_RULES:-?} aturan, 0 pelanggaran)"
    else
      ARCH_SUMMARY="ArchUnit: ❌ ${A_VIOL:-?} PELANGGARAN"
    fi
  else
    ARCH_SUMMARY="ArchUnit: ❔ NOT VERIFIED (alat gagal jalan)"
    NEED_ARCH_LOG=1
  fi
  grep -v '^\[PASS\] ' "$ARCH" > report-arch.tmp
else
  ARCH_SUMMARY="ArchUnit: ❔ NOT VERIFIED (laporan tidak terbentuk: tes dilewati/gagal; lihat kutipan log)"
  echo "Berkas $ARCH tidak ada." > report-arch.tmp
  NEED_ARCH_LOG=1
fi
if [ "$NEED_ARCH_LOG" = "1" ] || [ "$ARCH_EXIT" != "0" ]; then
  { echo ""; excerpt gradle-arch.log; } >> report-arch.tmp
fi

# --- SpotBugs (SARIF, Batch 201): 1 baris per titik, duplikat digabung "xN" ---
NEED_SB_LOG=0
if [ -s "$SARIF" ] && jq -e '.runs' "$SARIF" > /dev/null 2>&1 && S_COUNT=$(jq '[.runs[].results[]?] | length' "$SARIF" 2>/dev/null) && [ -n "$S_COUNT" ]; then
  if [ "$S_COUNT" = "0" ]; then
    SARIF_SUMMARY="SpotBugs: ✅ LULUS (0 temuan)"
  else
    SARIF_SUMMARY="SpotBugs: ❌ $S_COUNT temuan"
  fi
  {
    if [ "$S_COUNT" -gt 0 ]; then
      echo "Per aturan (terbanyak dulu):"
      jq -r '[.runs[].results[]?] | group_by(.ruleId) | map({r: .[0].ruleId, n: length}) | sort_by(-.n)[] | "  \(.n)x \(.r)"' "$SARIF" 2>/dev/null | head -n 40
      echo ""
      echo "Titik temuan (noise Kotlin disaring di config/spotbugs/exclude.xml; maks 120):"
      jq -r '[.runs[].results[]?] | map({k: "\(.ruleId) @ \(.locations[0].physicalLocation.artifactLocation.uri // "?"):\(.locations[0].physicalLocation.region.startLine // 0)"}) | group_by(.k) | map("- \(.[0].k)" + (if length > 1 then " x\(length)" else "" end)) | .[:120][]' "$SARIF" 2>/dev/null
    fi
  } > report-sarif.tmp
else
  SARIF_SUMMARY="SpotBugs: ❔ NOT VERIFIED (SARIF tidak terbentuk / tidak valid / jq gagal; lihat kutipan log)"
  echo "Berkas $SARIF tidak ada atau tidak bisa dibaca." > report-sarif.tmp
  NEED_SB_LOG=1
fi
if [ "$NEED_SB_LOG" = "1" ] || [ "$SPOTBUGS_EXIT" != "0" ]; then
  { echo ""; excerpt gradle-spotbugs.log; } >> report-sarif.tmp
fi

# --- detekt polos + detekt typed (detektDebug) + lintDebug ---
NEED_STATIC_LOG=0
NEED_TYPED_LOG=0
DET_SUMMARY=$(detekt_report "detekt" "$DET_XML" report-static.tmp) || NEED_STATIC_LOG=1
DETT_SUMMARY=$(detekt_report "detekt typed (detektDebug)" "$DETT_XML" report-static.tmp) || NEED_TYPED_LOG=1
DETEKT_TYPED_DIAG=$(grep -h -m1 'DETEKT_TYPED_DIAG' gradle-typed.log 2>/dev/null | head -n 1 | cut -c1-200)
DETEKT_TYPED_DIAG=${DETEKT_TYPED_DIAG:-n/a}
if [ -f "$LINT_XML" ]; then
  LNT=$(grep -c -E '<issue([[:space:]]|$)' "$LINT_XML" 2>/dev/null)
  LNE=$(grep -c -E 'severity="(Error|Fatal)"' "$LINT_XML" 2>/dev/null)
  LNW=$(grep -c 'severity="Warning"' "$LINT_XML" 2>/dev/null)
  LNI=$(grep -c 'severity="Informational"' "$LINT_XML" 2>/dev/null)
  LNT=${LNT:-0}
  LNE=${LNE:-0}
  LNW=${LNW:-0}
  LNI=${LNI:-0}
  if [ "$LNT" = "0" ]; then
    LINT_SUMMARY="lintDebug: ✅ LULUS (0 isu)"
  else
    LINT_SUMMARY="lintDebug: ❌ $LNT isu ($LNE error, $LNW warning, $LNI info)"
    {
      echo "lintDebug (maks 60 baris):"
      grep -E '^[^[:space:]].*: (Fatal|Error|Warning|Information): ' "$LINT_TXT" 2>/dev/null | cut -c1-220 | head -n 60
    } >> report-static.tmp
  fi
else
  LINT_SUMMARY="lintDebug: ❔ NOT VERIFIED (lint-results-debug.xml tidak terbentuk; lihat kutipan log)"
  echo "Berkas $LINT_XML tidak ada." >> report-static.tmp
  NEED_STATIC_LOG=1
fi
if [ "$NEED_STATIC_LOG" = "1" ] || [ "$STATIC_EXIT" != "0" ]; then
  { echo ""; excerpt gradle-static.log; } >> report-static.tmp
fi
if [ "$NEED_TYPED_LOG" = "1" ] || [ "$TYPED_EXIT" != "0" ]; then
  { echo ""; excerpt gradle-typed.log; } >> report-static.tmp
fi

# --- Tes unit (JUnit XML Gradle): status HANYA dari laporan tes, bukan dari nama kelas di log ---
NEED_TEST_LOG=0
if ls "$TEST_DIR"/*.xml > /dev/null 2>&1; then
  T_SUM=$(awk '/<testsuite / { match($0, / tests="[0-9]+"/); t += substr($0, RSTART + 8, RLENGTH - 9); match($0, / failures="[0-9]+"/); f += substr($0, RSTART + 11, RLENGTH - 12); match($0, / errors="[0-9]+"/); e += substr($0, RSTART + 9, RLENGTH - 10); match($0, / skipped="[0-9]+"/); s += substr($0, RSTART + 10, RLENGTH - 11) } END { print t + 0, f + 0, e + 0, s + 0 }' "$TEST_DIR"/*.xml)
  set -- $T_SUM
  T_TOTAL=${1:-0}; T_FAIL=$(( ${2:-0} + ${3:-0} )); T_SKIP=${4:-0}
  if [ "$T_TOTAL" = "0" ]; then
    TEST_SUMMARY="Tes unit: ❔ NOT VERIFIED (0 tes dieksekusi; lihat kutipan log)"
    NEED_TEST_LOG=1
  elif [ "$T_FAIL" = "0" ]; then
    TEST_SUMMARY="Tes unit: ✅ LULUS ($T_TOTAL tes, $T_SKIP dilewati)"
  else
    TEST_SUMMARY="Tes unit: ❌ GAGAL ($T_FAIL gagal dari $T_TOTAL tes)"
    {
      echo "Tes gagal (maks 40):"
      awk 'function dec(x) { gsub(/&quot;/, "\"", x); gsub(/&apos;/, "\047", x); gsub(/&lt;/, "<", x); gsub(/&gt;/, ">", x); gsub(/&amp;/, "\\&", x); return x } /<testcase / { match($0, /classname="[^"]*"/); c = substr($0, RSTART + 11, RLENGTH - 12); match($0, / name="[^"]*"/); n = dec(substr($0, RSTART + 7, RLENGTH - 8)); sub(/.*\./, "", c) } /<(failure|error) / { match($0, /message="[^"]*"/); m = dec(substr($0, RSTART + 9, RLENGTH - 10)); print "- " c "." n ": " substr(m, 1, 160) }' "$TEST_DIR"/*.xml | head -n 40
    } >> report-test.tmp
  fi
else
  TEST_SUMMARY="Tes unit: ❔ NOT VERIFIED (laporan tes tidak terbentuk: kompilasi/tes gagal sebelum jalan; lihat kutipan log)"
  echo "Direktori $TEST_DIR tidak ada / kosong." >> report-test.tmp
  NEED_TEST_LOG=1
fi
if [ "$NEED_TEST_LOG" = "1" ] || { [ "$TEST_EXIT" != "0" ] && [ "${T_FAIL:-0}" = "0" ]; }; then
  { echo ""; excerpt gradle-test.log; } >> report-test.tmp
fi

# --- Peringatan kompilator Kotlin: baris `w: file://...`, tanpa kode tes, dedupe ---
if grep -q -E '^> Task :app:compileDebugKotlin$' gradle-static.log gradle-typed.log gradle-arch.log gradle-spotbugs.log gradle-test.log 2>/dev/null; then
  grep -h '^w: file://' gradle-static.log gradle-typed.log gradle-arch.log gradle-spotbugs.log gradle-test.log 2>/dev/null | grep -v -E '/src/(test|androidTest)/' | sed -E 's#^w: file://.*/com/audioenhancer/booster/#w: #' | cut -c1-140 | sort -u > kwarn.list
  KW=$(wc -l < kwarn.list | tr -d ' ')
  KW=${KW:-0}
  if [ "$KW" = "0" ]; then
    KWARN_SUMMARY="Peringatan kompilator Kotlin: ✅ LULUS (0)"
  else
    KWD=$(grep -c 'deprecated' kwarn.list)
    KWD=${KWD:-0}
    KWARN_SUMMARY="Peringatan kompilator Kotlin: ❌ $KW ($KWD deprecated, $((KW - KWD)) lainnya)"
    {
      if [ "$((KW - KWD))" -gt 0 ]; then
        echo "Selain deprecated (maks 40):"
        grep -v 'deprecated' kwarn.list | head -n 40
      fi
      if [ "$KWD" -gt 0 ]; then
        echo "Deprecated (maks 40):"
        grep 'deprecated' kwarn.list | head -n 40
      fi
    } > report-kwarn.tmp
  fi
else
  KWARN_SUMMARY="Peringatan kompilator Kotlin: ❔ NOT VERIFIED (tak ada tugas :app:compileDebugKotlin yang dieksekusi / log tidak ada)"
  echo "Tak ada baris '> Task :app:compileDebugKotlin' yang dieksekusi di gradle-static.log / gradle-typed.log / gradle-arch.log / gradle-spotbugs.log / gradle-test.log." > report-kwarn.tmp
fi

APP_NAME=$(grep -m1 'name="app_name"' app/src/main/res/values/strings.xml 2>/dev/null | sed -E 's/.*>([^<]*)<.*/\1/')
APPLICATION_ID=$(grep -m1 'applicationId' app/build.gradle.kts 2>/dev/null | sed -E 's/.*"([^"]+)".*/\1/')
GRADLE_ROOT=$(grep -m1 'rootProject.name' settings.gradle.kts 2>/dev/null | sed -E 's/.*"([^"]+)".*/\1/')
BATCH_PS=$(grep -o -m1 'Batch terakhir\*\*: [0-9]*' PROJECT_STATE.md 2>/dev/null | grep -o '[0-9]*$')

{
  echo "=== LAPORAN EVALUASI UNTUK CLAUDE ==="
  echo "Dibuat (UTC): $(date -u +%Y-%m-%dT%H:%M:%SZ)"
  echo ""
  echo "--- PENANDA PROYEK (WAJIB cocok sebelum dipakai) ---"
  echo "PROJECT=$REPO_NAME"
  echo "APP_NAME=${APP_NAME:-n/a}"
  echo "APPLICATION_ID=${APPLICATION_ID:-n/a}"
  echo "GRADLE_ROOT_PROJECT=${GRADLE_ROOT:-n/a}"
  echo "BATCH_PROJECT_STATE=${BATCH_PS:-n/a}"
  echo "COMMIT=$COMMIT_SHA"
  echo "BRANCH=$REF_NAME"
  echo "RUN_NUMBER=$RUN_NUMBER (counter workflow laporan; BUKAN versionCode APK) · RUN_ID=$RUN_ID"
  echo "DETEKT_TYPED_DIAG=$DETEKT_TYPED_DIAG"
  echo "Gradle exit: detekt+lintDebug=$STATIC_EXIT · detektDebug=$TYPED_EXIT · ArchUnit=$ARCH_EXIT · SpotBugs=$SPOTBUGS_EXIT · tes unit=$TEST_EXIT"
  echo ""
  echo "--- RINGKASAN ---"
  echo "$ARCH_SUMMARY"
  echo "$SARIF_SUMMARY"
  echo "$DET_SUMMARY"
  echo "$DETT_SUMMARY"
  echo "$LINT_SUMMARY"
  echo "$TEST_SUMMARY"
  echo "$KWARN_SUMMARY"
  echo "Catatan: NOT VERIFIED = alat tidak jalan / laporan tidak ada; BUKAN berarti bersih."
  if [ "$A_VIOL" != "0" ] || [ "$NEED_ARCH_LOG" = "1" ] || [ "$ARCH_EXIT" != "0" ]; then
    echo ""
    echo "--- ARSITEKTUR (ARCHUNIT) ---"
    cat report-arch.tmp
  fi
  if [ -s report-sarif.tmp ]; then
    echo ""
    echo "--- KUALITAS KODE (SPOTBUGS · SARIF) ---"
    cat report-sarif.tmp
  fi
  if [ -s report-static.tmp ]; then
    echo ""
    echo "--- STATIC ANALYSIS (DETEKT · LINT) ---"
    cat report-static.tmp
  fi
  if [ -s report-test.tmp ]; then
    echo ""
    echo "--- TES UNIT ---"
    cat report-test.tmp
  fi
  if [ -s report-kwarn.tmp ]; then
    echo ""
    echo "--- PERINGATAN KOMPILATOR KOTLIN ---"
    cat report-kwarn.tmp
  fi
} > laporan-untuk-claude.txt

echo "::notice::$ARCH_SUMMARY · $SARIF_SUMMARY · $DET_SUMMARY · $DETT_SUMMARY · $LINT_SUMMARY · $TEST_SUMMARY · $KWARN_SUMMARY"
# Ringkasan premium: kepala + bilah permata, rincian dilipat (terbuka otomatis hanya bila ada yang tidak lulus).
RESULTS=("$ARCH_SUMMARY" "$SARIF_SUMMARY" "$DET_SUMMARY" "$DETT_SUMMARY" "$LINT_SUMMARY" "$TEST_SUMMARY" "$KWARN_SUMMARY")
PASSED=0; GEMS=""
for r in "${RESULTS[@]}"; do case "$r" in *"✅"*) PASSED=$((PASSED + 1)); GEMS="${GEMS}🟩" ;; *) GEMS="${GEMS}🟥" ;; esac; done
if [ "$PASSED" -eq "${#RESULTS[@]}" ]; then VERDICT="Semua gerbang lulus"; OPEN=""; else VERDICT="Perlu ditindak"; OPEN=" open"; fi
{
  echo "## 💎 Boomly · Quality Report"
  echo ""
  echo "> $GEMS **$PASSED/${#RESULTS[@]}** · $VERDICT · Batch \`${BATCH_PS:-na}\` · Run \`#${RUN_NUMBER}\`"
  echo ""
  echo "<details$OPEN><summary>🔬 <b>Rincian per alat</b></summary>"
  echo ""
  echo "| Alat | Hasil |"
  echo "|---|---|"
  for r in "${RESULTS[@]}"; do
    name="${r%%:*}"; val="${r#*: }"
    echo "| **${name//|//}** | ${val//|//} |"
  done
  echo ""
  echo "📦 \`AEP_report_batch-${BATCH_PS:-na}_run-${RUN_NUMBER}\`"
  echo ""
  echo "</details>"
  echo ""
} >> "$GITHUB_STEP_SUMMARY"
cat laporan-untuk-claude.txt
