# Publishing Research Paper Tracker on Google Play

Study guide for the rubric item **"How to upload an app to Google Play Store? Each group member must know the steps of it (5 pts)."** We don't create a real developer account (it costs money), but every member must be able to walk through every step below without notes.

All facts were checked against official Google pages (developer.android.com and support.google.com) on **14 December 2026**. Play rules change often, so each step links its source. If the instructor asks "how do you know?", point to the link.

---

## The whole process on one screen

| # | Step | Where it happens | Output |
|---|------|------------------|--------|
| 1 | Create a developer account, pay the fee, verify identity | Play Console sign-up | A Play Console account |
| 2 | Prepare the app for release (applicationId, version, target API, no debug code) | Android Studio, `app/build.gradle.kts` | A release-ready project |
| 3 | Create an upload key and build a signed **.aab** | Android Studio: **Build > Generate Signed Bundle/APK** | `app-release.aab` + `upload-keystore.jks` |
| 4 | Create the app in Play Console | Play Console: **Create app** | An app entry (draft) |
| 5 | Fill in the store listing (text + graphics) | **Grow users > Store presence > Main store listing** | What users see on Google Play |
| 6 | Complete the App content declarations | **Policy and programs > App content** | Privacy policy, Data safety, content rating, target audience, ads |
| 7 | Upload the .aab to a testing track; Play App Signing is set up | **Test and release > Testing** | Internal / closed test release |
| 8 | (New personal accounts) closed test with 12 testers for 14 days, then apply for production | **Dashboard > Apply for production** | Production access |
| 9 | Create a production release, send for review, roll out | **Test and release > Production** | App live on Google Play |
| 10 | After launch: monitor and update with a higher versionCode | Play Console: Android vitals, reviews | Updates |

Memory hook: **Account → Build → Console → Listing → Content → Test → Production → Maintain.**

---

## Step 1: Create a Google Play developer account

1. Go to the Play Console sign-up page with a Google Account. You must be **at least 18**.
2. Choose the account type: **personal** (an individual, like us) or **organization** (a company, needs extra business details).
3. Accept the **Google Play Developer Distribution Agreement**.
4. Pay the **one-time registration fee of US$25** by credit or debit card (prepaid cards are not accepted).
5. **Verify your identity.** Google may ask for a government ID and a card, both in your legal name. If the information is wrong, the fee is **not refunded**.
6. Personal accounts only: verify that you have access to a real Android device, using the **Play Console mobile app**.

Why it exists: Google wants to know who publishes each app, so malware authors can't hide behind anonymous accounts. Since 2026 this identity also feeds **Android developer verification**: apps must come from verified developers to be installed on certified Android devices (starting in Brazil, Indonesia, Singapore and Thailand on 30 September 2026, then globally in 2027). Play Console developers who completed verification get their Play apps registered automatically.

Sources:
- [Get started with Play Console](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en)
- [Required information to create a Play Console developer account](https://support.google.com/googleplay/android-developer/answer/13628312?hl=en)
- [Android developer verification: rolling out to all developers (Android Developers Blog, March 2026)](https://developer.android.com/blog/posts/android-developer-verification-rolling-out-to-all-developers-on-play-console-and-android-developer-console)

---

## Step 2: Prepare the app for release

Everything here happens in `app/build.gradle.kts`, inside `android { defaultConfig { ... } }`.

### 2a. Choose a permanent applicationId

```kotlin
applicationId = "com.example.paper_tracker_project_487"   // what we have now
```

- The application ID **uniquely identifies the app on the device and on Google Play**. Once published it can **never change**: a different ID is treated as a completely different app, and Play never lets a package name be reused or deleted.
- Our current ID starts with `com.example`. Play Console rejects that prefix at upload time with the error *"You need to use a different package name because "com.example" is restricted."* So before a real upload we would change it to something we own, for example `com.ctis487.papertracker`.
- `applicationId` and `namespace` are different settings. `namespace` is the Kotlin package for the generated `R` and `BuildConfig` classes; `applicationId` is the identity on Play. Google recommends keeping them the same, but only `applicationId` matters for Play.

### 2b. Set versionCode and versionName

```kotlin
versionCode = 1       // integer, for Google Play and the system
versionName = "1.0"   // string, shown to users
```

| | versionCode | versionName |
|---|---|---|
| Type | Positive integer | String (e.g. `"1.0.0"`) |
| Who sees it | Google Play and Android, to compare versions | Users, on the store page and in app settings |
| Rule | **Must be higher for every upload.** Play rejects a versionCode it has already seen. Maximum is 2,100,000,000. | No ordering rule; use `major.minor.patch` |

Every update: `versionCode = 2`, `versionName = "1.1"`, and so on.

### 2c. Meet the target API level requirement

Google Play requires a recent `targetSdk` so apps use current Android security and privacy behavior.

- **Since 31 August 2026, new apps and app updates must target Android 16 (API level 36) or higher** (phone and tablet apps). Apps could request an extension to 1 November 2026.
- Our app has `targetSdk = 37`, so it **already meets** the rule. `minSdk = 34` only limits which devices can install it; it is not part of the Play requirement.

### 2d. Turn off debug features and consider shrinking

- The release build type must not be debuggable (`isDebuggable = false`, the default for `release`).
- Remove debug logging (`Log.d` calls) and tracing before release.
- Consider enabling code and resource shrinking (R8) for a smaller, harder-to-reverse-engineer app. Our `release` block currently has `optimization { enable = false }`; turning it on would need testing, because shrinking can remove classes used only through reflection (Room, Retrofit DTOs) unless keep rules exist.
- Test the **release** build on at least one phone-sized and one tablet-sized device before uploading.

Sources:
- [Prepare your app for release](https://developer.android.com/studio/publish/preparing)
- [Configure the app module (application ID)](https://developer.android.com/build/configure-app-module)
- [Create and set up your app: "Package names for app files are unique and permanent"](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en)
- [Version your app](https://developer.android.com/studio/publish/versioning)
- [Meet Google Play's target API level requirement](https://developer.android.com/google/play/requirements/target-sdk)
- [Target API level requirements for Google Play apps (Play Console Help)](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)

---

## Step 3: Create the upload key and build a signed Android App Bundle

### Why an .aab and not an .apk?

**Since August 2021, new apps must be published as an Android App Bundle (.aab).** An AAB contains all compiled code and resources; Google Play then generates optimized APKs for each device (screen density, CPU, language), so users download only what their device needs.

### Two keys: Play App Signing

| Key | Who keeps it | Used for | If lost |
|---|---|---|---|
| **Upload key** | Us, in a `.jks` keystore file | Signing the .aab before uploading it | Google can **reset** it (we request an upload key reset in Play Console) |
| **App signing key** | Google, in its secure infrastructure | Signing the APKs that are installed on users' phones | Managed by Google, so it can't be lost by us |

New apps are **enrolled in Play App Signing automatically** when the first bundle is uploaded. This is the safety reason it exists: before it, losing your signing key meant you could never update your app again.

### Build it in Android Studio

1. **Build > Generate Signed Bundle/APK**.
2. Select **Android App Bundle**, click **Next**.
3. Under **Key store path**, click **Create new** and fill in:
   - Key store path, e.g. `~/keys/paper-tracker-upload.jks` (**outside** the repository)
   - Keystore password
   - Key alias (e.g. `upload`) and key password
   - **Validity: at least 25 years** (for Play the key must stay valid until after 22 October 2033)
   - Certificate: name, organization, country
4. Click **OK**, then **Next**.
5. Choose the **release** build variant and click **Create**.
6. When it finishes, click **locate** in the pop-up. The file is `app/release/app-release.aab` (or under `app/build/outputs/bundle/release/`).

### Keep the key safe

- Never commit the keystore or its passwords. Our `.gitignore` already ignores `*.jks`, `*.keystore` and `*.aab`, and `keystore.properties`.
- If you want Gradle to sign automatically, put the passwords in a separate `keystore.properties` file and load it in `signingConfigs`, as shown in the official guide. Never write passwords directly in `build.gradle.kts`.

Sources:
- [About Android App Bundles](https://developer.android.com/guide/app-bundle)
- [Sign your app (Android Studio steps, 25-year validity, keystore.properties)](https://developer.android.com/studio/publish/app-signing)
- [Use Play App Signing (Play Console Help)](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en)
- [Upload your app to the Play Console: Play App Signing is "the mandatory way to upload and sign all new apps since August 2021"](https://developer.android.com/studio/publish/upload-bundle)

---

## Step 4: Create the app in Play Console

In Play Console: **Home > Create app**, then enter:

- **App name** as shown on Google Play: "Research Paper Tracker" (max 30 characters; can be changed later)
- **Default language**: English (United States)
- **App or game**: App (can be changed later)
- **Free or paid**: Free
- **Contact email** for users
- Accept the declarations: **Developer Program Policies**, **US export laws**, and the **Play App Signing Terms of Service**

Click **Create app**. The Dashboard now shows a "Set up your app" task list that guides steps 5 and 6.

Source: [Create and set up your app](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en)

---

## Step 5: Store listing (what users see)

### Text

| Field | Limit | Our example |
|---|---|---|
| App name | 30 characters | Research Paper Tracker |
| Short description | 80 characters | "Discover, organize and read arXiv papers, even offline." |
| Full description | 4,000 characters | Features: discover, search and filter, research areas, bookmarks and collections, offline PDFs, list/grid view |

Metadata rules: no emojis or ALL CAPS in the title, no ranking claims ("#1", "best app"), no price promotions, no keyword stuffing, no anonymous testimonials.

### Graphics

| Asset | Requirement |
|---|---|
| **App icon** | **512 × 512 px**, 32-bit PNG with alpha, max 1024 KB |
| **Feature graphic** | **1024 × 500 px**, JPEG or 24-bit PNG (no alpha) |
| **Phone screenshots** | **2 to 8**, JPEG or 24-bit PNG, each side 320–3840 px, aspect ratio no more than 2.3:1 (9:16 portrait or 16:9 landscape) |
| Tablet screenshots | At least 4 if you target tablets, each side 1080–7680 px |

Also on the listing: **app category** (for us: Education or Books & Reference), tags, and contact details (email required; website optional).

Note: the 512 px Play icon is a separate upload. It is not taken from our adaptive launcher icon in `mipmap-*`, but it should look the same.

Sources:
- [Add preview assets to showcase your app](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)
- [Metadata policy (30-character title, banned claims)](https://support.google.com/googleplay/android-developer/answer/9898842?hl=en)
- [Best practices for your store listing](https://support.google.com/googleplay/android-developer/answer/13393723?hl=en)

---

## Step 6: App content declarations

Found under **Policy and programs > App content**. Every item must be completed before the app can be reviewed.

### Privacy policy
- **Required for every app**, even one that collects no personal data.
- Must be on an **active, public URL** with HTTPS, accessible worldwide without login, and on a normal web page (**not a PDF**).
- For us: a simple page (e.g. GitHub Pages) saying the app stores the library, read state and PDFs only on the device and downloads paper metadata and PDFs from public servers.

### Data safety form
- **Every app published on Google Play must complete it**, even if it collects no data (only internal-test-only apps are exempt).
- "Collected" means **sent off the user's device**. Data that stays on the device is not "collected".
- The form also asks whether data is **encrypted in transit** (HTTPS) and whether users can **request deletion**.
- For us: bookmarks, collections, read state and downloaded PDFs stay in Room / app storage on the device, and the app only *downloads* paper metadata from jsonbin.io and PDFs from arXiv. We would most likely declare that **no user data is collected or shared**, and that traffic uses HTTPS. (We must re-check this if we ever add analytics or crash-reporting SDKs, because data sent by third-party libraries counts too.)

### Content rating
- Fill in the **IARC questionnaire** (violence, sexual content, language, user interaction, and so on).
- Ratings are then issued by regional authorities: **ESRB** (Americas), **PEGI** (Europe and Middle East), **USK** (Germany), and others. One questionnaire produces all of them.
- Lying in the questionnaire can get the app removed or suspended.
- For us: an educational paper reader with no violence or user-to-user chat, so expect the lowest age rating (e.g. PEGI 3 / ESRB Everyone).

### Target audience and content
- Choose age groups: 5 and under, 6–8, 9–12, 13–15, 16–17, 18+.
- If any group **under 13** is chosen, the app must follow the **Families policy** (stricter rules, only certified ad SDKs).
- For us: **18 and over** (university students and researchers), and the listing must not look like it is aimed at children.

### Other declarations
- **Ads**: does the app contain ads? (No.)
- **App access**: if parts need a login, give reviewers test credentials. (Not needed, we have no login.)
- **Permissions declarations**: only for sensitive permissions like SMS or call log. (Not needed; our app only needs normal permissions such as `INTERNET`.)

Sources:
- [Prepare your app for review (App content page)](https://support.google.com/googleplay/android-developer/answer/9859455?hl=en)
- [Provide information for Google Play's Data safety section](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en)
- [Content rating requirements](https://support.google.com/googleplay/android-developer/answer/9859655?hl=en)
- [Manage target audience and app content settings](https://support.google.com/googleplay/android-developer/answer/9867159?hl=en)

---

## Step 7: Testing tracks

Releases go through **tracks**. Each track gets its own release with an .aab.

| Track | Who can install | Limits | Review |
|---|---|---|---|
| **Internal testing** | Testers added by email | **Up to 100 testers** | Fast: available within minutes; may skip the full review |
| **Closed testing** | Testers by email list or Google Group | Email lists of up to 2,000 testers each; Google Groups unlimited | Reviewed |
| **Open testing** | Anyone can join from the Play Store page | Unlimited, or a limit of at least 1,000 | Reviewed, visible on Play |
| **Production** | Everyone in the selected countries | | Reviewed |

Testers join through an **opt-in link**, which appears once the test is published. The first test link can take several hours to start working.

Typical flow: **internal** (the team, quick smoke test) → **closed** (real testers) → (optional) **open** → **production**.

Source: [Set up an open, closed, or internal test](https://support.google.com/googleplay/android-developer/answer/9845334?hl=en)

---

## Step 8: Closed test requirement for new personal accounts

This is the step most people don't know, so the instructor may ask about it.

- Applies to **personal developer accounts created after 13 November 2023** (it would apply to us).
- Before production access, you must run a **closed test with at least 12 testers** who stay **opted in continuously for at least 14 days**. A tester who leaves and rejoins starts their 14 days again.
- Then, on the **Dashboard**, click **Apply for production** and answer questions in three parts:
  1. **About your closed test**: how easy it was to recruit testers, how they used the app, what feedback you got and how you collected it.
  2. **About your app**: target audience, the app's value, expected installs in the first year.
  3. **Production readiness**: what you changed after the test and why you think it is ready.
- Google usually answers **within 7 days**. Too few testers or too little engagement means continuing the test.

Why it exists: it stops low-quality or abusive apps from brand-new anonymous accounts going straight to millions of users. Organization accounts don't have this requirement.

Sources:
- [App testing requirements for new personal developer accounts](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Get started with Play Console (personal accounts must complete app testing requirements)](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en)

---

## Step 9: Production release and review

1. Go to **Test and release > Production** and click **Create new release**.
2. **Upload the .aab**. (Play App Signing is already set up from the first upload.)
3. The **release name** fills in from `versionName`. It is internal only.
4. Write **release notes** per language, max **500 characters** each, e.g.
   ```
   <en-US>
   First release: discover arXiv papers, bookmark them, and read PDFs offline.
   </en-US>
   ```
5. Choose **countries / regions** for distribution.
6. Click **Next**, fix anything listed under **Errors summary** (you can't publish with errors). Warnings are allowed.
7. Click **Start rollout to production** and send the changes for review.
8. **Review**: the status becomes **In review**. It can take **up to 7 days or longer** in exceptional cases, especially for new accounts. If rejected, fix the policy issue and resubmit, or appeal.
9. Once approved the app is live. With **managed publishing** you can approve it but choose the exact moment it goes live.

For updates (not the first release) you can choose a **staged rollout** percentage (e.g. 10% of users first), and increase it if there are no crashes.

Sources:
- [Prepare and roll out a release](https://support.google.com/googleplay/android-developer/answer/9859348?hl=en)
- [Publish your app (review times, managed publishing)](https://support.google.com/googleplay/android-developer/answer/9859751?hl=en)

---

## Step 10: After launch

- Watch **Android vitals** (crash rate, ANR rate), **ratings and reviews**, and the **Pre-launch report** (Google's automatic tests on real devices).
- To update: change code → **increase `versionCode`** (and `versionName`) → build a new signed .aab with the **same upload key** → create a new release → review → rollout.
- Each year, raise `targetSdk` to keep meeting the target API level rule, otherwise new updates are blocked.

Sources:
- [Upload your app to the Play Console ("increase the version code … then build and upload a new app bundle")](https://developer.android.com/studio/publish/upload-bundle)
- [Meet Google Play's target API level requirement](https://developer.android.com/google/play/requirements/target-sdk)

---

## Self-quiz for the demo

Cover the answers and test each other.

1. **How much does a Google Play developer account cost?**
   A one-time US$25 registration fee, paid by card (no prepaid cards). It is not refunded if identity verification fails.

2. **What is the difference between a personal and an organization account?**
   Personal is for an individual; organization is for a company and needs business details. New personal accounts must pass the closed testing requirement before production.

3. **What is the closed testing requirement?**
   Personal accounts created after 13 November 2023 must run a closed test with at least 12 testers opted in for 14 days in a row, then apply for production access from the Dashboard.

4. **Why does Play want an .aab instead of an .apk?**
   Since August 2021 new apps must use AAB. Play builds optimized APKs per device from it, so downloads are smaller.

5. **What is Play App Signing? Which keys exist?**
   Google keeps the app signing key and signs the APKs users install. We keep only the upload key, used to sign the .aab we upload. If we lose the upload key, Google can reset it.

6. **How do you build a signed bundle in Android Studio?**
   Build > Generate Signed Bundle/APK > Android App Bundle > create or choose a keystore, alias and passwords > release variant > Create.

7. **How long should the key be valid?**
   At least 25 years; for Play it must be valid until after 22 October 2033.

8. **What's the difference between versionCode and versionName?**
   versionCode is an integer that must increase with every upload (Play compares it); versionName is the string users see, like "1.0".

9. **You try to upload an update and Play rejects it. What's the most common reason?**
   The versionCode wasn't increased, or the bundle was signed with a different upload key.

10. **What is the current target API level rule, and does our app meet it?**
    Since 31 August 2026, new apps and updates must target API 36 (Android 16) or higher. Our `targetSdk` is 37, so yes.

11. **Can we publish with `applicationId = com.example.paper_tracker_project_487`?**
    No. Play Console refuses the `com.example` prefix. We'd change it to a unique ID like `com.ctis487.papertracker` before the first upload, and never change it afterwards.

12. **What store listing graphics are required?**
    A 512×512 PNG icon, a 1024×500 feature graphic, and at least 2 phone screenshots (2–8 allowed). Short description max 80 characters, title max 30.

13. **Our app collects no personal data. Do we still need a privacy policy and Data safety form?**
    Yes, both are required for every app. The privacy policy must be a public HTTPS web page, not a PDF.

14. **What does "collected" mean in the Data safety form? What would we declare?**
    Data sent off the device. Our library, read state and PDFs stay in Room and local storage, and we only download public data, so we'd declare no user data collected, with HTTPS in transit.

15. **What is the content rating and who issues it?**
    An age rating from the IARC questionnaire; regional authorities like ESRB, PEGI and USK issue ratings from it.

16. **Why does the target audience matter?**
    Choosing any age group under 13 puts the app under the stricter Families policy. We target 18+.

17. **Name the four release tracks and one fact about each.**
    Internal (up to 100 testers, minutes), closed (email lists or Google Groups), open (anyone can join from Play), production (everyone, full review).

18. **How long does review take?**
    Usually hours to a few days; up to 7 days or longer in some cases, especially for new accounts.

19. **What is a staged rollout?**
    Releasing an update to a percentage of users first (not possible on the first release), then increasing it if no problems appear.

20. **Where must the keystore never go?**
    Into Git. Our `.gitignore` excludes `*.jks`, `*.keystore` and `keystore.properties`. Losing it to the public would let others sign uploads as us.
