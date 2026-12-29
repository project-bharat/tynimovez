# Privacy Policy — Bilan Pregnancy Tracker

_Last updated: December 29, 2026_

Bilan Pregnancy Tracker ("Bilan", package `com.projectbharat.counterapp`) is a personal baby movement diary and pregnancy timeline app developed by **Bharat Rasave**.

## Data We Store
- **Movement logs & sessions:** Stored locally on your device in an offline SQLite (Room) database.
- **Pregnancy dates & reminder preferences:** Stored locally on your device in app-private storage (`SharedPreferences`).
- **Automatic cloud backup is disabled by default:** Android device auto-backup and device-to-device data extraction are turned off so private diary records are not copied unexpectedly.

## Microphone & Offline AI Voice Counting
- Microphone access (`RECORD_AUDIO`) is **optional** and requested only when you explicitly start AI voice counting.
- Audio is processed **strictly in memory on your device** using locally installed Sherpa-ONNX speech recognition models.
- Audio recordings are **never saved, uploaded, or shared** with any server or third party.
- Internet access is used only to download offline voice models when needed and (for Pro subscribers who opt in) to sync backups to your own Google Drive `appDataFolder`.

## Optional Backups & Google Drive Sync
- **Manual device backup / CSV export:** Files are created only where you choose using Android's system file picker.
- **Pro Google Drive sync (optional):** When you connect your Google account and enable sync, whole-database JSON snapshots are stored inside your own Google account's hidden app-specific Drive folder (`drive.appdata`). We do not operate a server that reads or stores your records. You can disconnect Google Drive or delete app data from your Google account at any time.

## Subscriptions & Payments
- Optional Pro features use **Google Play Billing**. Payment details are handled solely by Google Play and are never seen by Bilan.

## Medical Disclaimer
Bilan is a **personal movement diary**, not a medical device, fetal monitor, or diagnostic tool. It does not assess fetal wellbeing or define a universal movement target. If your baby's usual movement pattern changes or decreases, contact your maternity-care professional promptly—do not wait for a timer or count target.

## Contact
For privacy questions or support, please contact the developer via the Google Play listing or GitHub repository (`https://github.com/project-bharat/tynimovez`).
