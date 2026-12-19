#!/usr/bin/env bash
# usage: gradle-retry.sh <berkas-log> <argumen gradle...>   (GRADLE_RETRY_QUIET=1 -> keluaran hanya ke berkas log)
LOG="$1"; shift
MAX="${GRADLE_NET_RETRIES:-3}"
NET_PAT='Could not GET|Could not HEAD|Could not download|Connect to [^ ]+ failed|Read timed out|Connect timed out|Connection reset|Connection refused|Premature end of Content-Length|Remote host terminated the handshake|Unexpected end of file from server|UnknownHostException|SocketTimeoutException|SSLHandshakeException|NoHttpResponseException|Received status code (429|50[0-9])|Gateway Time-?out|Network is unreachable|Temporary failure in name resolution'
: > "$LOG"
ATT="$(mktemp)"
N=1
while :; do
  if [ -n "$GRADLE_RETRY_QUIET" ]; then
    # shellcheck disable=SC2086
    ./gradlew "$@" $GRADLE_NET_OPTS > "$ATT" 2>&1
    RC=$?
  else
    # shellcheck disable=SC2086
    ./gradlew "$@" $GRADLE_NET_OPTS 2>&1 | tee "$ATT"
    RC=${PIPESTATUS[0]}
  fi
  cat "$ATT" >> "$LOG"
  [ "$RC" -eq 0 ] && break
  if [ "$N" -lt "$MAX" ] && grep -q -E "$NET_PAT" "$ATT"; then
    W=$((N * 20))
    echo "::warning::Gradle gagal karena JARINGAN (percobaan $N/$MAX). Ulang dalam ${W} dtk; hasil tugas yang sudah selesai dipakai ulang."
    echo "[gradle-retry] galat jaringan, percobaan $N/$MAX, tunggu ${W} dtk" >> "$LOG"
    sleep "$W"
    N=$((N + 1))
    continue
  fi
  break
done
rm -f "$ATT"
exit "$RC"
