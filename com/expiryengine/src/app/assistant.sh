#!/usr/bin/env bash
set -euo pipefail

API_KEY="${GEMINI_API_KEY:-$DEFAULT_KEY}"
QUESTION="${1:-}"
IMAGE_PATH="${2:-}"

if [[ -z "$QUESTION" && -z "$IMAGE_PATH" ]]; then
  echo "Error: Provide a question or select an image." >&2
  exit 1
fi

if [[ -z "$QUESTION" ]]; then
  QUESTION="Describe this image in detail."
fi

escape_json() {
  local s="$1"
  s="${s//\\/\\\\}"
  s="${s//\"/\\\"}"
  s="${s//$'\n'/\\n}"
  s="${s//$'\r'/\\r}"
  s="${s//$'\t'/\\t}"
  printf '"%s"' "$s"
}

detect_mime_type() {
  local path="$1"
  local lower="${path,,}"
  case "$lower" in
    *.jpg|*.jpeg) printf 'image/jpeg' ;;
    *.png)        printf 'image/png' ;;
    *.webp)       printf 'image/webp' ;;
    *.gif)        printf 'image/gif' ;;
    *)
      if command -v file >/dev/null 2>&1; then
        file --mime-type -b "$path"
      else
        printf 'image/jpeg'
      fi
      ;;
  esac
}

ESCAPED_QUESTION="$(escape_json "$QUESTION")"

if [[ -n "$IMAGE_PATH" ]]; then
  if [[ ! -f "$IMAGE_PATH" ]]; then
    echo "Error: Image file not found: $IMAGE_PATH" >&2
    exit 1
  fi

  MIME_TYPE="$(detect_mime_type "$IMAGE_PATH")"
  B64_IMAGE="$(base64 -w 0 "$IMAGE_PATH" 2>/dev/null || base64 "$IMAGE_PATH" | tr -d '\n\r')"

  PAYLOAD_FILE="$(mktemp)"
  trap 'rm -f "$PAYLOAD_FILE"' EXIT

  cat <<JSON > "$PAYLOAD_FILE"
{
  "contents": [{
    "parts": [
      {"text": ${ESCAPED_QUESTION}},
      {
        "inline_data": {
          "mime_type": "${MIME_TYPE}",
          "data": "${B64_IMAGE}"
        }
      }
    ]
  }]
}
JSON

  RESPONSE=$(curl -sS -X POST \
    "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent" \
    -H "x-goog-api-key: ${API_KEY}" \
    -H "Content-Type: application/json" \
    --data-binary @"$PAYLOAD_FILE")
else
  RESPONSE=$(curl -sS -X POST \
    "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent" \
    -H "x-goog-api-key: ${API_KEY}" \
    -H "Content-Type: application/json" \
    -d "{
      \"contents\": [{
        \"parts\": [{\"text\": ${ESCAPED_QUESTION}}]
      }]
    }")
fi

if command -v jq >/dev/null 2>&1; then
  printf '%s\n' "$RESPONSE" | jq -r '
    if .error then
      error(.error.message)
    else
      .candidates[0].content.parts[] | select(.thought != true) | .text // empty
    end'
else
  python3 -c '
import json, sys
data = json.load(sys.stdin)
if "error" in data:
    sys.stderr.write(data["error"].get("message", json.dumps(data["error"])) + "\n")
    sys.exit(1)
parts = data.get("candidates", [{}])[0].get("content", {}).get("parts", [])
print("".join(p.get("text", "") for p in parts if not p.get("thought")))
' <<< "$RESPONSE"
fi