#!/usr/bin/env bash
# Batch 381: lini masa mentah langkah job build (durasi per langkah) -> $GITHUB_STEP_SUMMARY. NON-BLOCKING:
# `set +e`, selalu `exit 0`, keluaran dibatasi byte. Data untuk menentukan langkah terlama pada batch percepatan berikutnya.
# Butuh: GH_TOKEN (izin `actions: read`), GITHUB_REPOSITORY, GITHUB_RUN_ID. Tanpa itu / API gagal = dicatat NOT VERIFIED.
set +e
OUT="${GITHUB_STEP_SUMMARY:-/dev/stdout}"
MAX_BYTES="${CI_TIMELINE_MAX_BYTES:-8000}"
if [ -z "$GH_TOKEN" ] || [ -z "$GITHUB_REPOSITORY" ] || [ -z "$GITHUB_RUN_ID" ]; then
  echo "### Lini masa durasi: NOT VERIFIED (GH_TOKEN/GITHUB_REPOSITORY/GITHUB_RUN_ID tidak tersedia)" >> "$OUT"
  exit 0
fi
RAW="$(gh api "repos/$GITHUB_REPOSITORY/actions/runs/$GITHUB_RUN_ID/jobs" --jq '.jobs[] | .name as $j | .steps[]? | select(.started_at != null and .completed_at != null) | [$j, .name, (.conclusion // "-"), (((.completed_at | fromdateiso8601) - (.started_at | fromdateiso8601)) | tostring)] | @tsv' 2>/dev/null)"
if [ -z "$RAW" ]; then
  echo "### Lini masa durasi: NOT VERIFIED (gh api jobs tidak mengembalikan data)" >> "$OUT"
  exit 0
fi
{
  echo "### ⏱️ Lini masa durasi langkah (detik, mentah dari API jobs; langkah ini sendiri belum terhitung)"
  echo ""
  echo "| Langkah | Detik | Status |"
  echo "|---|---:|---|"
  printf '%s\n' "$RAW" | awk -F'\t' '{ printf "| %s | %s | %s |\n", $2, $4, $3; total += $4 } END { printf "| **Total langkah selesai** | **%d** | |\n", total }'
} | head -c "$MAX_BYTES" >> "$OUT"
exit 0
