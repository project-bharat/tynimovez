# Google Play Production Release Checklist — Bilan Pregnancy Tracker (v2.0.0)

## Code, Build & Asset Preparation (Completed)
- [x] `targetSdk = 35` (Android 15) and `minSdk = 24`
- [x] `versionCode = 4`, `versionName = "2.0.0"` (`applicationId = "com.projectbharat.counterapp"`)
- [x] R8 code shrinking + resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`) with ProGuard rules
- [x] Cleartext HTTP traffic disabled (`network_security_config.xml`) & `allowBackup = false` + `data_extraction_rules.xml`
- [x] Edge-to-edge UI (`enableEdgeToEdge()`) with Dark, Rose, Light & Auto themes and EN/MR language toggle
- [x] Predictive back enabled (`enableOnBackInvokedCallback="true"`) + full in-app `BackHandler` stack across all 3 stages
- [x] All 3 lifecycle stages complete: **Cycle & TTC**, **Pregnancy & Care Hub**, **Postpartum & Baby Care**
- [x] Unit tests, strict `lintDebug` (0 errors), `assembleDebug`, and unsigned R8 `assembleRelease` passing in GitHub Actions (Build #90)
- [x] Signed AAB workflow ready: [`.github/workflows/release-aab.yml`](../.github/workflows/release-aab.yml)
- [x] Safe local upload keystore script ready: [`scripts/setup-release-signing.sh`](../scripts/setup-release-signing.sh)
- [x] v2.0.0 Privacy Policy updated ([`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) & [`index.html`](index.html))
- [x] Feature graphic ready: [`docs/play-store/feature-graphic-1024x500.png`](play-store/feature-graphic-1024x500.png)
- [x] Copy-paste Play Console answers & phone smoke-test guide ready: [`PLAY_STORE_SUBMISSION_KIT.md`](PLAY_STORE_SUBMISSION_KIT.md)

## Remaining Actions Requiring Your Machine, Phone, or Play Console Login
1. **Generate Upload Keystore & Build Signed `.aab`**
   - Run locally: `bash scripts/setup-release-signing.sh` (stores `~/.bilan-signing/bilan-upload.jks` outside Git and optionally pushes the 4 encrypted GitHub Actions Secrets).
   - Run **GitHub Actions → Bilan — Signed Play Store Bundle (AAB)** and download the signed `.aab` + R8 `mapping-*.txt`.
2. **Paste Live Privacy Policy URL into Play Console**
   - `https://project-bharat.github.io/tynimovez/` → **Play Console → App content → Privacy policy**.
3. **Complete Play Console Forms** *(exact copy-paste text in [`PLAY_STORE_SUBMISSION_KIT.md`](PLAY_STORE_SUBMISSION_KIT.md))*
   - **Data safety** & **Health apps** declaration.
   - **Foreground Service** declarations for `FOREGROUND_SERVICE_MICROPHONE` (upload 60-sec demo video recorded on phone) & `FOREGROUND_SERVICE_DATA_SYNC`.
   - **Content rating** questionnaire + upload 4–8 phone screenshots + `feature-graphic-1024x500.png`.
4. **Google Drive Pro Setup (Optional)**
   - Paste Web OAuth Client ID into `default_web_client_id` in `app/src/main/res/values/strings.xml`, register Upload + Play App Signing SHA-1s in Google Cloud, and activate Play SKU `tynimovez_pro`.
5. **Physical Phone Verification**
   - Run the 12-item smoke test checklist in [`PLAY_STORE_SUBMISSION_KIT.md`](PLAY_STORE_SUBMISSION_KIT.md) on your Android device via Play Internal Testing before promoting to Production.
