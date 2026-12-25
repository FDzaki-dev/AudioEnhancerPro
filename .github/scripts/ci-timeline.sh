#!/usr/bin/env bash
# Batch 381: lini masa mentah langkah job build (durasi per langkah) -> $GITHUB_STEP_SUMMARY. NON-BLOCKING:
# `set +e`, selalu `exit 0`, keluaran dibatasi byte. Data untuk menentukan langkah terlama pada batch percepatan berikutnya.
# Butuh: GH_TOKEN (izin `actions: read`), GITHUB_REPOSITORY, GITHUB_RUN_ID. Tanpa itu / API gagal = dicatat NOT VERIFIED.
set +e
OUT="${GITHUB_STEP_SUMMARY:-/dev/stdout}"
MAX_BYTES="${CI_TIMELINE_MAX_BYTES:-2500}"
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
  echo "<details><summary>⏱️ <b>Lini masa</b> · detik, 3 langkah terlama per job</summary>"
  echo ""
  echo "| Job | Total | Terlama |"
  echo "|---|---:|---|"
  printf '%s\n' "$RAW" | awk -F'\t' '
    $3 != "skipped" { j = $1; if (!(j in seen)) { seen[j] = 1; order[++nj] = j } n[j]++; name[j, n[j]] = $2; sec[j, n[j]] = $4 + 0; sum[j] += $4 }
    END {
      for (a = 1; a <= nj; a++) {
        j = order[a]; line = ""
        for (k = 1; k <= 3; k++) {
          best = 0; bi = 0
          for (i = 1; i <= n[j]; i++) if (!((j, i) in used) && sec[j, i] > best) { best = sec[j, i]; bi = i }
          if (bi == 0) break
          used[j, bi] = 1; nm = name[j, bi]; gsub(/\|/, "/", nm)
          line = line (k > 1 ? " · " : "") nm " " best
        }
        printf "| %s | %d | %s |\n", j, sum[j], line; tot += sum[j]
      }
      printf "| **Jumlah semua job** | **%d** | |\n", tot
    }'
} | head -c "$MAX_BYTES" >> "$OUT"
# Penutup lipatan ditulis di luar batas byte supaya tag tak pernah terpotong.
printf '\n\n</details>\n' >> "$OUT"
exit 0
