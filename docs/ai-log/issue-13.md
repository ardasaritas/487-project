# Issue #13: Sunday: Google Play Store upload steps, demo rehearsal and Moodle submission

Owner: Everyone (Arda Sarıtaş, Işık Dönger, Başak Uran) · Branch: `main` (docs pushed directly, at Arda's request)

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

### Prompt 1

- **Tool:** Claude Code (Claude Opus 5.5)
- **By:** Arda Sarıtaş
- **Time:** 2026-12-14 13:17 UTC

> https://github.com/ardasaritas/487-project/issues/13 can you just implement the steps of google play  with solid references, so that we can study from there too

**Result:** Wrote [`docs/play-store-steps.md`](../play-store-steps.md): the 10 publishing steps (account and fee, release prep, upload key and signed .aab, Play Console app setup, store listing assets, App content declarations, testing tracks, the 12-tester / 14-day closed test for new personal accounts, production release and review, updates), each with official developer.android.com / support.google.com links checked on 14.12.2026, plus a 20-question self-quiz. Added `keystore.properties` to `.gitignore`. Review: the doc notes our `com.example` applicationId would be rejected by Play; changing it is a team decision, not done here.

## What I must be able to explain in the demo

<!-- Agents: keep this section up to date after every change. -->

### How it works
- Publishing goes **Account → Build → Console → Listing → Content → Test → Production → Maintain**.
- We pay US$25 once and verify identity, build a **signed Android App Bundle** with our **upload key**, and Google re-signs the APKs with the **app signing key** it keeps (Play App Signing).
- In Play Console we create the app, fill in the store listing and App content (privacy policy, Data safety, content rating, target audience, ads), test on internal / closed tracks, and as a new personal account we need 12 testers for 14 days before applying for production. Then a production release is reviewed (up to 7+ days) and rolled out.

### Key files
- `docs/play-store-steps.md`: the full study guide with sources and the self-quiz.
- `app/build.gradle.kts`: `applicationId`, `versionCode`, `versionName`, `targetSdk` (37, meets Play's API 36 rule), and the `release` build type.
- `.gitignore`: keeps `*.jks`, `*.keystore`, `keystore.properties` and `*.aab` out of Git.

### Likely instructor questions (with short answers)
- **Q:** What does a developer account cost and what else is needed?
  **A:** US$25 one time, age 18+, identity verification with ID; personal accounts also verify an Android device.
- **Q:** What is Play App Signing?
  **A:** Google holds the app signing key and signs the installed APKs; we only hold the upload key, which Google can reset if lost.
- **Q:** Why .aab and not .apk?
  **A:** Required for new apps since August 2021; Play generates smaller, device-specific APKs from it.
- **Q:** versionCode vs versionName?
  **A:** versionCode is an integer that must increase for every upload; versionName is the text users see.
- **Q:** What is the 12-testers rule?
  **A:** Personal accounts created after 13.11.2023 need a closed test with at least 12 testers opted in for 14 continuous days before applying for production.
- **Q:** Which declarations are required in App content?
  **A:** Privacy policy (public HTTPS page), Data safety, content rating (IARC), target audience, ads, plus app access if there's a login.
- **Q:** Can we publish with our current applicationId?
  **A:** No, Play rejects `com.example`; we'd pick a unique ID before the first upload and never change it.

### Live change I could make on request
- Bump the version for an update: in `app/build.gradle.kts` set `versionCode = 2` and `versionName = "1.1"`.
- Change the Play identity: set `applicationId = "com.ctis487.papertracker"` in `defaultConfig` (leave `namespace` as is), then rebuild.
