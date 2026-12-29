# Google Play Submission Kit — Bilan Pregnancy Tracker v2.0.0

Everything below is copy-paste ready for **Google Play Console** (`com.projectbharat.counterapp`, `versionCode = 4`, `versionName = "2.0.0"`).

---

## 1. Store Listing Copy

### App Title (≤ 30 chars)
- **English:** `Bilan: Cycle, Pregnancy & Baby` (30 chars)
- **Marathi:** `Bilan: पाळी, गर्भ व बाळ काळजी` (29 chars)

### Short Description (≤ 80 chars)
- **English:** `Private cycle, kick counter, Indian scans, vaccines & baby care. Offline EN/MR.` (79 chars)
- **Marathi:** `खाजगी पाळी, हालचाल मोजणी, लसीकरण व बाळ काळजी. ऑफलाइन मराठी/इंग्रजी.` (67 chars)

### Full Description (English)
```text
Bilan is an offline-first maternal and child care companion built for India — supporting you calmly from menstrual cycle & TTC planning, through pregnancy, into newborn care. Available in English and Marathi.

THREE STAGES, ONE PRIVATE APP

1. Cycle & TTC
• Interactive circular cycle wheel with daily phase insights
• Period, fertile window, and ovulation peak tracking (with TTC toggle)
• Flow intensity, mood & symptom tags, 6-cycle trend bars, and Cycle PDF summary
• One-tap “Positive test?” handoff auto-fills your LMP into Pregnancy Timeline

2. Pregnancy & Care Hub
• Baby movement / kick counter with live 2-hour timer, haptic tap, Undo, and Finish session notes
• Optional hands-free offline AI voice counting (English & Marathi Sherpa-ONNX — stays strictly in memory on your phone)
• Optional motion-sensor suggestion helper (you confirm every movement)
• Pregnancy timeline supporting LMP, Conception, IVF Day 3/5, and confirmed Due Date
• Contraction timer with duration, spacing, and 5-1-1 reference guide
• Indian MCP Card ANC & scan checklist (Dating, NT + Double Marker, Td-1/2, TIFFA, GDM, Growth & Doppler)
• Daily IFA / Calcium / Folic Acid / Hydration log & Hospital Bag checklist
• Analytics charts and shareable monthly PDF report
• Joyful “Baby is here?” handoff saves DOB and transitions right into Baby Care

3. Postpartum & Baby Care
• Live Left / Right breastfeed timer, +60 / +90 / +120 ml bottle logs, diaper tracker (wet / dirty / mixed), and sleep timer with age-based wake window guidance
• Indian UIP (Government) & IAP (Private) immunization schedules auto-dated from baby’s DOB
• Growth weight/length tracker, 0–8 month milestones, and Pediatric PDF summary
• Private maternal recovery mood & energy check-in

DESIGNED FOR PRIVACY & CALM
• Offline-first with NO ads, NO trackers, and NO third-party data sharing
• Android auto-backup disabled by default; optional manual JSON/CSV/PDF exports
• Optional Pro Google Drive sync saves snapshots solely inside your own hidden Drive appDataFolder
• Dark, Rose, Light, and Auto themes

MEDICAL DISCLAIMER
Bilan is a personal diary, not a medical device, fetal monitor, or diagnostic tool. Contact your doctor or pediatrician promptly for any medical concerns or changes in your baby’s movement pattern.
```

### Release Notes — v2.0.0 ("What's New", ≤ 500 chars)
```text
• Complete 3-stage lifecycle: Cycle & TTC, Pregnancy Care Hub, and Postpartum & Baby Care
• New Cycle wheel, TTC mode, symptom log & Cycle PDF summary
• New Baby Care: L/R feed & sleep timers, diapers, Indian UIP/IAP vaccines & Pediatric PDF
• Redesigned calm visual experience with floating mini-player, stage-aware navigation & Rose theme
• Improved offline safety, strict Android 15 compatibility, and seamless stage handoffs
```

---

## 2. Privacy Policy URL
- **GitHub Pages (Live HTTPS):** `https://project-bharat.github.io/tynimovez/`
- Source files: [docs/index.html](index.html) and [docs/PRIVACY_POLICY.md](PRIVACY_POLICY.md)
- Paste into: **Play Console → App content → Privacy policy**.

---

## 3. Data Safety Form Answers

| Question | Answer |
| --- | --- |
| Does your app collect or share any required user data types? | **No** *(local-only health logs never leave the device; optional Google Drive sync writes strictly to the user's own `drive.appdata` folder with no developer backend)* |
| Is all user data encrypted in transit? | **Yes** *(HTTPS only; cleartext traffic disabled via `network_security_config.xml`)* |
| Do you provide a way for users to request data deletion? | **Yes** *(Delete entries in-app, clear Android app storage / uninstall, and revoke/delete hidden Google Drive app data via Google Account Permissions)* |
| Microphone audio (`RECORD_AUDIO`) | **Processed ephemerally in memory on-device only** (Sherpa-ONNX offline speech recognition; never stored or transmitted) |
| Third-party ads or analytics SDKs? | **None** |
| Purchase history (Google Play Billing `tynimovez_pro`) | Handled solely by Google Play Billing |

> **Note:** If Play Console asks you to declare `Health & fitness` or `App functionality` for optional Pro Google Drive backup initiated by the user, mark **Optional**, **Not shared**, **Encrypted in transit**, and **Ephemeral / user-controlled storage in user's Drive**.

---

## 4. Health Apps Declaration (Play Console → App content → Health apps)
Select:
- **Women's health** (menstrual cycle tracking, pregnancy timeline)
- **Personal tracking / baby & maternal wellness diary**
- Confirm **NOT a medical device**, **does NOT diagnose, treat, cure, or prevent any disease**, and does not require regulatory clearance.

---

## 5. Foreground Service Declarations (Android 15 / API 35)

### A. `FOREGROUND_SERVICE_MICROPHONE` — `BabyVoiceService`
- **User-facing benefit:** Enables expectant mothers to keep hands-free offline AI voice counting running while lying comfortably on their side with the screen dimmed or switching briefly to another view during a movement-counting session.
- **Trigger:** Started **strictly by explicit user tap** on **"Start with AI voice"** or the microphone button inside an active movement session after granting `RECORD_AUDIO`.
- **Stop control:** Persistent notification action, floating mini-player **Stop** pill, or session end.
- **Privacy note:** Audio stays strictly in RAM on-device (Sherpa-ONNX) and is never recorded or uploaded.
- **60-second demo video checklist:**
  1. Show opening Bilan → tapping **Start with AI voice**.
  2. Show Android microphone permission prompt → Allow.
  3. Show live foreground notification + waveform meter + speaking `"one"` / `"two"` incrementing the count.
  4. Background the app (Home screen) → show persistent notification keeping count active.
  5. Tap **Stop** on the notification (or mini-player) → confirm microphone indicator disappears immediately.

### B. `FOREGROUND_SERVICE_DATA_SYNC` — `SpeechModelDownloadWorker`
- **User-facing benefit:** Downloads the offline English/Marathi Sherpa-ONNX speech recognition models once over HTTPS with a visible progress notification so voice counting works 100% offline afterward.
- **Trigger:** First-install setup scheduler or manual download tap inside **Studio → AI voice setup**.

---

## 6. Optional Pro Subscription (`tynimovez_pro`) & Google Drive Setup
1. **Play Console → Monetize → Subscriptions:** Create/activate product ID `tynimovez_pro` with base plan pricing (India INR + global).
2. **Google Cloud Console (optional Drive Sync):**
   - Enable **Google Drive API**.
   - Add OAuth consent screen scope: `https://www.googleapis.com/auth/drive.appdata`.
   - Create an **Android OAuth Client** for `com.projectbharat.counterapp` using both your **Upload Key SHA-1** (printed by `scripts/setup-release-signing.sh`) and **Play App Signing SHA-1** (from Play Console → Setup → App integrity).
   - Create a **Web OAuth Client** and paste its Client ID into `default_web_client_id` inside `app/src/main/res/values/strings.xml`.
3. **Upload Keystore & Signed `.aab`:**
   - Run `bash scripts/setup-release-signing.sh` on your **local computer** (never commit `.jks` files or passwords).
   - Opt in to upload the 4 encrypted secrets (`BILAN_KEYSTORE_BASE64`, `BILAN_KEYSTORE_PASSWORD`, `BILAN_KEY_ALIAS`, `BILAN_KEY_PASSWORD`) to GitHub Actions.
   - Trigger **GitHub Actions → Bilan — Signed Play Store Bundle (AAB)** to build, verify (`jarsigner`), and download `Bilan-v2.0.0-vc4-b<N>.aab` + `mapping-*.txt`.

---

## 7. Physical Android Phone Smoke Test Checklist (12 Checks)
Install either `Bilan-Debug-APK-90.apk` (quick test) or the Play Internal Testing track build (tests real R8 + Play App Signing + Billing):
1. [ ] Fresh install opens cleanly to Bilan splash (`#101012` dark / warm ivory light) with no crash.
2. [ ] Switch **EN ↔ मराठी** and verify Dark / Rose / Light / Auto themes render crisply with edge-to-edge system bars.
3. [ ] In **Cycle**, slide the wheel day indicator, toggle TTC, save symptoms, export Cycle PDF, and confirm Android share sheet opens cleanly.
4. [ ] Tap **Positive test? → Switch** and confirm LMP auto-populates inside Pregnancy **Timeline**.
5. [ ] Start a **Movement session**, verify timer ticks every second, tap `+1` (haptic + sound), Undo, switch to Care/Timeline to verify the **floating mini-player** appears, then **Finish session** with strength + note and verify it saves in **History**.
6. [ ] Tap **Start with AI voice** → grant mic permission → confirm Sherpa-ONNX offline counting works (and stops cleanly from notification).
7. [ ] In **Care**, start a **Contraction timer**, switch tabs to confirm floating mini-player takes priority, stop and verify spacing + 5-1-1 card updates.
8. [ ] Check **MCP Scans**, **Meds & Hydration**, and **Hospital Bag** persist after force-closing and reopening the app.
9. [ ] Tap **Baby is here? → Switch**, pick DOB, verify transition into **Baby Care** with accurate age weeks & wake window.
10. [ ] Start **L/R Feed timer** and **Sleep timer**, verify floating mini-player works, log `+90 ml` bottle & diaper counts, toggle **UIP / IAP** vaccines, export Pediatric PDF.
11. [ ] Test **Studio → Backup & sync** JSON export & restore (confirming Room DB + movement sessions stay intact).
12. [ ] Verify **Back button** walks back cleanly from sub-screens (`Reminders` / `Backup` → `Studio` → Stage Home) before exiting.
