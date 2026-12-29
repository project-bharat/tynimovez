# Google Play Production Release Checklist — Bilan Pregnancy Tracker

## Code & Build Verification (Completed in CI)
- [x] `targetSdk = 35` (Android 15) and `minSdk = 24`
- [x] `versionCode = 2`, `versionName = "1.1.0"`
- [x] R8 code shrinking + resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`) with ProGuard keep rules
- [x] Cleartext HTTP traffic disabled (`network_security_config.xml`)
- [x] Explicit Android 12+ `data_extraction_rules.xml` matching `allowBackup = false`
- [x] Edge-to-edge UI (`enableEdgeToEdge()`) with system-bar insets and Dark/Light/Auto theme toggle
- [x] Predictive back enabled (`enableOnBackInvokedCallback="true"`) + in-app `BackHandler` across all tabs
- [x] Branded notification icons (`ic_stat_bilan`) and consistent **Bilan Pregnancy Tracker** naming
- [x] Live ticking session timer, working **Finish session** flow with strength + note, and DAO persistence fixes

## Remaining Manual Steps Before Play Console Rollout
1. **Release Signing & AAB**
   - Generate an upload keystore (store securely outside Git) and enable Play App Signing.
   - Export env vars `BILAN_KEYSTORE_PATH`, `BILAN_KEYSTORE_PASSWORD`, `BILAN_KEY_ALIAS`, `BILAN_KEY_PASSWORD` and run:
     ```sh
     ./gradlew bundleRelease
     ```
   - Test the R8-minified release build on a physical Android device (especially Sherpa-ONNX voice counting, foreground notifications, Room DB restore, and Google Play Billing).
2. **Host Privacy Policy**
   - Publish `docs/PRIVACY_POLICY.md` at a public HTTPS URL (e.g., GitHub Pages) and paste the URL in Play Console → App content → Privacy policy.
3. **Play Console Declarations**
   - Complete **Health apps** declaration (personal tracking / maternity diary — not a medical device).
   - Complete **Data safety** form (local-only audio not collected; optional Drive `appDataFolder` sync user-controlled).
   - Declare `FOREGROUND_SERVICE_MICROPHONE` (with demo video showing user-initiated hands-free movement counting) and `FOREGROUND_SERVICE_DATA_SYNC` (offline voice model download).
4. **Google Drive Pro Setup (Optional)**
   - Set `default_web_client_id` in `app/src/main/res/values/strings.xml`.
   - Register debug and Play App Signing SHA-1 certificates in Google Cloud OAuth.
   - Activate Play subscription product `tynimovez_pro` and test with a license tester account.
5. **Store Listing Assets**
   - Feature graphic (1024×500), 4–8 phone screenshots (English & Marathi; Dark Listening Room + Light Daylight), short/full descriptions, and content rating questionnaire.
