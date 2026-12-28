#!/usr/bin/env bash
# Run ./gradlew with the given arguments, trying again only when it failed
# because a dependency could not be downloaded (Maven Central answering 429, a
# file reported missing for a moment). Any other failure ends at once.
#
# Usage: tools/ci/gradle-retry-downloads.sh <log_file> <gradle args...>
#
# The log keeps the output of every attempt: tasks finished in an earlier one
# do not print their warnings again, and report-release-warnings.py needs them.
# GRADLE_RETRY_DELAYS sets the waits in seconds, one per extra attempt.
set -uo pipefail

log=${1:?log file}
shift
read -ra delays <<<"${GRADLE_RETRY_DELAYS-30 60 120}"

module='[[:alnum:]_.-]+:[[:alnum:]_.-]+:[[:alnum:]_.+-]+'
download_failure="Could not (GET|HEAD) '|Could not download |Could not (find|resolve) $module"

: >"$log"
for ((attempt = 0; ; attempt++)); do
    start=$(($(wc -l <"$log") + 1))
    ./gradlew "$@" 2>&1 | tee -a "$log"
    status=${PIPESTATUS[0]}
    ((status == 0)) && exit 0
    ((attempt < ${#delays[@]})) || exit "$status"
    # Not grep -q: it closes the pipe early, which pipefail reports as a failure.
    tail -n "+$start" "$log" | grep -E "$download_failure" >/dev/null || exit "$status"
    echo "::warning::Dependency download failed, trying again in ${delays[attempt]}s ($((attempt + 1))/${#delays[@]})"
    sleep "${delays[attempt]}"
done
