# Privacy Policy — Bilan Pregnancy Tracker

_Last updated: December 29, 2026 (App v2.0.0)_

**Bilan Pregnancy Tracker** ("Bilan", Android package `com.projectbharat.counterapp`) is an offline-first maternal and child care diary developed by **Bharat Rasave** covering menstrual cycle & TTC tracking, pregnancy care & baby movement counting, and postpartum/baby care.

## 1. Data Stored Locally on Your Device
All personal records stay inside app-private storage on your Android device by default:
- **Pregnancy movement logs & sessions:** Stored locally in an offline SQLite (Room) database (counts, timestamps, strength, optional notes, and optional motion-sensor suggestions).
- **Pregnancy Care Hub:** Contraction start/end timestamps, Indian MCP scan & vaccine checklist states, daily supplement/hydration check-ins, and hospital bag checklist (`SharedPreferences`).
- **Cycle & TTC tracker:** Last period date, cycle/period length settings, TTC mode preference, cycle length history, daily flow intensity, and mood/symptom tags (`SharedPreferences`).
- **Postpartum & Baby Care:** Optional baby name, date of birth, feeding timer/bottle entries, diaper counts, sleep timer state, UIP/IAP immunization check-ins, weight/length growth entries, milestone check-ins, and daily maternal recovery mood/energy notes (`SharedPreferences`).
- **Preferences & reminders:** Language (English/Marathi), theme mode (Dark/Rose/Light/Auto), life stage selection, and local reminder schedules.

Android automatic cloud backup and device-to-device data transfer are **disabled** (`allowBackup="false"`, explicit `data_extraction_rules.xml`) so private health diary entries are not copied without your action.

## 2. Microphone & Offline AI Voice Counting
- Microphone permission (`RECORD_AUDIO`) and the foreground microphone service (`BabyVoiceService`) are **optional** and activated only when you explicitly start hands-free AI voice counting.
- Audio is processed **strictly in memory on your device** using locally installed Sherpa-ONNX speech recognition models.
- Audio recordings are **never saved to disk, uploaded, transmitted, or shared** with any server or third party.
- Internet access is used only to download offline voice recognition model files (via a user-visible foreground data-sync notification) and for optional Pro Google Drive sync or Google Play Billing.

## 3. Optional Backups & Google Drive Sync
- **Manual device backup / CSV / PDF export:** Files are generated locally and saved or shared only where you choose through Android's system file picker or share sheet.
- **Pro Google Drive sync (optional):** If you subscribe to Pro (`tynimovez_pro`), connect your Google account, and enable sync, database snapshots are stored inside your own Google account's hidden app-specific Drive folder (`https://www.googleapis.com/auth/drive.appdata`). We do not operate any backend server that receives, reads, or sells your data.

## 4. Subscriptions & Payments
- Optional Pro features use **Google Play Billing** (`tynimovez_pro`). Payment details are processed solely by Google Play and are never seen or stored by Bilan.

## 5. Data Sharing, Retention & Deletion
- Bilan contains **no third-party advertising SDKs, behavioral analytics trackers, or data brokers**. We do not sell or share personal or health data.
- **Local data deletion:** You can delete individual entries inside the app, clear app storage in Android Settings, or uninstall Bilan to permanently erase all local records.
- **Google Drive data deletion:** You can disconnect Google Drive inside **Studio → Backup & sync** and revoke/delete hidden app data anytime at [Google Account → Security → Third-party apps & services](https://myaccount.google.com/permissions).

## 6. Children & Intended Users
Bilan is designed for **adults** (expectant mothers, parents, and caregivers) tracking personal cycle, pregnancy, and infant-care diaries. It is not directed at children under 13 and does not create accounts for children.

## 7. Medical Disclaimer
Bilan is a **personal wellness and record-keeping diary**, not a medical device, fetal monitor, diagnostic tool, or clinical substitute.
- Kick counts and the 5-1-1 contraction guide are reference aids only. If baby's movements decrease or change, or if you have bleeding, pain, fever, or urgent symptoms, contact your maternity-care professional immediately.
- Indian UIP/IAP immunization schedules and wake window guides are reference checklists only—always confirm dates and doses with your pediatrician.
- Postpartum mood and energy check-ins are private self-reflection prompts, not a mental health diagnosis.

## 8. Contact
For privacy questions, data inquiries, or support, contact the developer via the Google Play listing or open an issue at [github.com/project-bharat/tynimovez](https://github.com/project-bharat/tynimovez).
