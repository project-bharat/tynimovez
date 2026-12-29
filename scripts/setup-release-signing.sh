#!/usr/bin/env bash
set -euo pipefail

# Safe local helper for Bilan Pregnancy Tracker Play Store upload keystore.
# Run this on YOUR computer (never commit .jks files or passwords to Git).

REPO="${GITHUB_REPO:-project-bharat/tynimovez}"
SIGN_DIR="${BILAN_SIGNING_DIR:-$HOME/.bilan-signing}"
KEYSTORE="$SIGN_DIR/bilan-upload.jks"
ALIAS="${BILAN_KEY_ALIAS:-bilan-upload}"

mkdir -p "$SIGN_DIR"
chmod 700 "$SIGN_DIR"

if [ -f "$KEYSTORE" ]; then
  echo "Existing keystore found at: $KEYSTORE"
else
  echo "Creating new 4096-bit RSA upload keystore at: $KEYSTORE"
  read -rsp "Enter keystore password (min 8 chars): " STORE_PASS; echo
  read -rsp "Confirm keystore password: " STORE_PASS_CONFIRM; echo
  if [ "$STORE_PASS" != "$STORE_PASS_CONFIRM" ] || [ "${#STORE_PASS}" -lt 8 ]; then
    echo "Passwords did not match or were shorter than 8 characters." >&2
    exit 1
  fi
  read -rsp "Enter key password (press Enter to reuse keystore password): " KEY_PASS; echo
  KEY_PASS="${KEY_PASS:-$STORE_PASS}"

  keytool -genkeypair -v \
    -keystore "$KEYSTORE" \
    -storetype JKS \
    -alias "$ALIAS" \
    -keyalg RSA \
    -keysize 4096 \
    -validity 10000 \
    -storepass "$STORE_PASS" \
    -keypass "$KEY_PASS" \
    -dname "CN=Bharat Rasave, O=Project Bharat, C=IN"

  chmod 600 "$KEYSTORE"
fi

echo
echo "=== Certificate Fingerprints (copy SHA-1 to Google Cloud OAuth if enabling Drive Sync) ==="
keytool -list -v -keystore "$KEYSTORE" -alias "$ALIAS" | grep -E "Alias name:|SHA1:|SHA256:" || true

echo
echo "=== Optional: Upload encrypted signing secrets to GitHub Actions ($REPO) ==="
read -rp "Push secrets to $REPO using gh CLI now? [y/N]: " PUSH_NOW
if [[ "${PUSH_NOW:-N}" =~ ^[Yy]$ ]]; then
  command -v gh >/dev/null || { echo "Install GitHub CLI (gh) first." >&2; exit 1; }
  if [ -z "${STORE_PASS:-}" ]; then
    read -rsp "Enter keystore password: " STORE_PASS; echo
    read -rsp "Enter key password (press Enter to reuse keystore password): " KEY_PASS; echo
    KEY_PASS="${KEY_PASS:-$STORE_PASS}"
  fi
  base64 < "$KEYSTORE" | tr -d '\n' | gh secret set BILAN_KEYSTORE_BASE64 -R "$REPO"
  printf '%s' "$STORE_PASS" | gh secret set BILAN_KEYSTORE_PASSWORD -R "$REPO"
  printf '%s' "$ALIAS" | gh secret set BILAN_KEY_ALIAS -R "$REPO"
  printf '%s' "$KEY_PASS" | gh secret set BILAN_KEY_PASSWORD -R "$REPO"
  echo "Done! Trigger Actions -> 'Bilan — Signed Play Store Bundle (AAB)' to build your signed .aab."
else
  echo "Skipped secret upload. Keep a secure offline backup of $KEYSTORE and your passwords!"
fi
