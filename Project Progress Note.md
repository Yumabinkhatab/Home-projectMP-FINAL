# Project Progress Note — `AppYumaV2` (**Oppi — EdTech Android App**)

> **Purpose of this file:** Self-contained project progress & technical handoff for continuing work on **Oppi** on **any device / new Antigravity session** without needing prior chat history. Read this file first before inspecting or editing code.

---

## 1. Critical Rules for the Next AI Agent

1. **Workspace & Path Portability**: Do **not** assume the previous machine's path (`C:\Users\New\...`). Use workspace-relative paths. On a new device, verify `local.properties` points to the local Android SDK before running Gradle.
2. **Code Style & Beginner Friendliness**:
   * Keep Kotlin and XML **simple, readable, and beginner-friendly** (no over-engineering like Hilt/Clean Architecture/MVI unless the user asks).
   * **ZERO AI-style comments** in `.kt` or `.xml` files (the user explicitly audited and cleaned all comments; only Android Studio's default template comments in `res/xml/backup_rules.xml` and `data_extraction_rules.xml` exist).
   * Maintain `Theme.AppYuma` visual consistency (`Outfit` + `Inter` fonts, `oppi_*` colors, clean non-cluttered Material 3 cards).
3. **Git & Security Rules**:
   * **Never** commit `local.properties`, keystores, or `sb_secret` / `service_role` keys.
   * Only push when the user asks. When committing, use **short, natural, casual Indonesian commit messages** (e.g., `rapihin kode, hapus comment sama icon ga kepake`, `ganti icon aplikasi jadi logo oppi`).
4. **Communication & Report Preference**:
   * Reply concisely in **Indonesian** (matching the user's tone).
   * If asked to write university reports (*Laporan Praktikum / Laporan Akhir*), use formal Indonesian ready to paste into Microsoft Word (`Times New Roman`, 16pt/14pt/12pt, Justified) and always cite explicit file paths and line ranges for code screenshots.
5. **Project Separation**:
   * **This repo (`Home-projectMP-FINAL` / `AppYumaV2`)**: Home Project **Oppi** (Kelompok 19).
   * **Separate class lab repo (`AndroidMobile_Prak` / `YumaTIA`)**: Do not mix files or package names between them.

---

## 2. Project Identity & Academic Metadata

* **App Name**: **Oppi** (*Teman Belajar Adaptif — Pelajar SMA/SMK & Persiapan UTBK-SNBT*)
* **Course**: Mobile Programming — Teknik Informatika, Politeknik Caltex Riau (TA 2026 / 2027)
* **Group**: Kelompok 19 — Kelas `3 TI A`
  * **Yuma Wisesa Jigme** (`2455301199`)
  * **M. Fitra Azizi** (`2355301103`)
* **Lecturers / ILB**:
  * Puja Hanifah S.S.T., M.MSI.
  * Irgi Yoga Pangestu, S.TR.KOM
* **Git Repository**: `https://github.com/Yumabinkhatab/Home-projectMP-FINAL.git` (default branch: `main`)
* **Latest Verified Commit**: `74f2818` (*ganti icon aplikasi jadi logo oppi*) — clean working tree, synced with `origin/main`, `assembleDebug` passing with 0 errors.

---

## 3. Environment, Toolchain & New-Device Setup

### Cloning & Building on a New Device
```bash
git clone https://github.com/Yumabinkhatab/Home-projectMP-FINAL.git
```
* Open in **Android Studio** (JDK 11+ required) so `local.properties` is auto-generated for the new machine's Android SDK.
* Verify build:
  * Windows: `.\gradlew.bat assembleDebug`
  * macOS / Linux: `./gradlew assembleDebug`
* Output APK path: `app/build/outputs/apk/debug/app-debug.apk`

### Toolchain & Build Specs (`build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`)
* **Namespace**: `com.example.appyuma`
* **Application ID**: `com.example.appyumav2`
* **AGP**: `9.3.3` (**built-in Kotlin** — do **not** add `org.jetbrains.kotlin.android` plugin!)
* **Gradle**: `9.5.0`
* **KSP**: `2.3.14`
* **SDK**: `compileSdk = 37`, `targetSdk = 37`, `minSdk = 29`, `JavaVersion.VERSION_11`
* **ViewBinding**: Enabled (`viewBinding = true`)
* **Key Dependencies**:
  * `androidx.room:room-runtime:2.8.5`, `room-ktx:2.8.5`, `ksp(room-compiler:2.8.5)`
  * `com.squareup.retrofit2:retrofit:2.11.0`, `converter-gson:2.11.0`
  * `com.github.bumptech.glide:glide:4.16.0`
  * `androidx.viewpager2:viewpager2:1.1.0`, `com.tbuonomo:dotsindicator:5.1.0`
  * `androidx.recyclerview:recyclerview:1.3.2`, `androidx.cardview:cardview:1.0.0`
* **Manifest Permissions**: `INTERNET`, `POST_NOTIFICATIONS`.

---

## 4. Complete Codebase Map (Relative to `app/src/main/`)

### Activities (`java/com/example/appyuma/`)
| File | Layout | Responsibility |
| :--- | :--- | :--- |
| `SplashScreenActivity.kt` | `activity_splash_screen.xml` | 2s delay; routes via `isLogin`, `isDiagnosticDone`, `tutorial_seen`. |
| `Message/tutorial/TutorialMessageActivity.kt` | `activity_tutorial_message.xml` | 3-page onboarding (`Tutorial1..3Fragment` + `TutorialFragmentAdapter` + `DotsIndicator`). |
| `LoginActivity.kt` | `activity_login.xml` | Local login via `OppiPrefs.loginUser`; routes to `DiagnosticActivity` or `BaseActivity`. |
| `RegisterActivity.kt` | `activity_register.xml` | Sign-up with class `ChipGroup` (Kelas 10/11/12), password ≥ 4 chars + confirm. |
| `DiagnosticActivity.kt` | `activity_diagnostic.xml` | **Portrait-locked.** 5-question placement test → sets level, `+20 XP`, unlocks `Langkah Awal` badge. |
| `BaseActivity.kt` | `activity_base.xml` | Hosts 5-tab `BottomNavigationView` (`Beranda`, `Peta`, `Progres`, `Studi`, `Lainnya`) + IME hide/show logic. |
| `DetailActivity.kt` | `activity_detail.xml` | Dynamic Micro-Lesson reader (visual video summary dialog, formula/steps infographic, offline bookmark, Start Quiz, Create Note) + *Tentang Oppi* mode. |
| `QuizActivity.kt` | `activity_quiz.xml` | **Portrait-locked.** 5-question MCQ quiz with 45s `CountDownTimer`, instant explanation, anti-XP-farming retake mode, topic unlock (≥ 60%), and background Supabase leaderboard sync. |
| `TanyaOppiActivity.kt` | `activity_tanya_oppi.xml` | Interactive AI-style tutor chat (`OppiTutorEngine`), quick prompt chips, `"🎯 Ya, coba soal"` → `QuizActivity`, `"💡 Jelaskan lagi"`, IME insets. |
| `ProfileActivity.kt` | `activity_profile.xml` | User stats, daily reminder (`AlarmManager` + `TimePickerDialog` + Test Notif), Offline Mode toggle, saved modules list, retake diagnostic, logout. |
| `WebViewActivity.kt` | `activity_web_view.xml` | Embedded official SNPMB UTBK portal (`https://snpmb.id/`). |
| `Note/NoteFormActivity.kt` | `activity_note_form.xml` | Add/Edit Room Note form (supports pre-filled title from `DetailActivity`), IME insets. |

### Fragments & Adapters
* `Home/HomeFragment.kt` (`fragment_home.xml`) — Clean 3-zone Beranda: (1) Greeting + XP/Streak pills + compact horizontal Target Harian card; (2) Hero `Lanjutkan belajar` card; (3) 2-column `Akses cepat` (`Tanya Oppi` & `Portal SNPMB`) + compact 1-strip `Saran Oppi`. *(Badges live in Progres tab to avoid clutter.)*
* `PetaBelajar/PetaBelajarFragment.kt` (`fragment_peta_belajar.xml`) — 4-subject `ChipGroup` + 2×3 `GridLayout` with dynamic topic status (`Selesai`, `Sedang belajar`, `Terkunci`).
* `Progres/ProgresFragment.kt` (`fragment_progres.xml`) — Weekly XP bar chart (`Sen–Min`), 4-subject mastery bars, 6 badges, remedial quiz shortcut.
* `Message/MessageFragment.kt` (`fragment_message.xml`) + `ChatAdapter.kt` + `LeaderboardAdapter.kt` — **Studi Bareng**: Chat Grup (Supabase + Room fallback), Leaderboard Mingguan (Supabase + local fallback), 5-day Challenge card (`Konsisten` badge), and `Ajak` share button (`Intent.ACTION_SEND`).
* `More/MoreFragment.kt` (`fragment_more.xml`) + `MoreTabsAdapter.kt`:
  * `TabModulFragment.kt` + `ModulAdapter.kt` + `ModulModel.kt` (12 reading modules in 2-col grid + offline filter)
  * `TabMateriFragment.kt` (10 SMA/UTBK subjects via `SimpleAdapter`)
  * `TabTipsFragment.kt` (tips + shortcuts to Profile, Tentang Oppi, Onboarding)
  * `Note/FragmentNote.kt` + `NoteAdapter.kt` (Room CRUD + dynamic tab badge count)

### Data, API & Reminder Layer (`data/` & `reminder/`)
* `data/OppiPrefs.kt` — SharedPreferences manager (`user_pref`).
* `data/OppiData.kt` — 24 Peta Belajar topics + 6 quiz banks (Diagnostic, Matematika, Literasi, Sains, UTBK, IPS).
* `data/OppiTutorEngine.kt` — Step-by-step tutor engine + live regex solver for linear equations (`ax ± b = c`).
* `data/AppDatabase.kt` + `data/entity/{NoteEntity,ChatMessageEntity}.kt` + `data/dao/{NoteDao,ChatMessageDao}.kt` — Room DB v2 (`app_database`).
* `data/api/{OppiApiModels,OppiApiService,OppiRetrofitClient}.kt` — Retrofit + Gson client for Supabase `mobile` schema.
* `reminder/{ReminderHelper,StudyReminderReceiver}.kt` — `AlarmManager` (`setInexactRepeating`) + `NotificationCompat`.

---

## 5. Backend Configuration (Supabase REST API)

* **Supabase Project**: `mobile-prak-yuma` (`https://piaztuligvtmcbwecitu.supabase.co`)
* **Base URL**: `https://piaztuligvtmcbwecitu.supabase.co/rest/v1/`
* **Publishable API Key**: `sb_publishable_nhAVDLy7IY9Zc7yPqDzXIA_LsleOaO9`
* **Schema**: `mobile` (Exposed in Data API settings; RLS intentionally disabled for class demo; `GRANT` applied to `anon` & `authenticated`).
* **Headers**:
  * `GET`: `Accept-Profile: mobile` + `apikey`
  * `POST` / `PATCH` / `DELETE`: `Content-Profile: mobile` + `apikey`
* **Tables**:
  * `mobile.oppi_chat` (`id`, `sender_name`, `message_text`, `time_label`, `created_at`)
  * `mobile.oppi_leaderboard` (`id`, `username` UNIQUE, `xp`, `streak`, `updated_at`)
* **Offline Resilience Rule**: Every Retrofit call in `MessageFragment` and `QuizActivity` **must** remain wrapped in `try/catch` with automatic fallback to Room/local data, and skip network requests when `OppiPrefs.isOfflineMode(context)` is `true`.

---

## 6. Architecture Invariants & Gotchas (Do Not Break!)

1. **Per-User Progress Scoping (`OppiPrefs.kt`)**:
   * Progress keys (`xp`, `streak`, `completed_topics`, `xp_claimed_topics`, `acc_*`, `week_xp_*`, `daily_done`, `daily_date`, `last_study_date`, `saved_modules`, `oppi_seeded`) are prefixed via `userKey(context, key)` → `"u_${username.lowercase()}_$key"`. Keep all new user stats scoped the same way so registering a new user starts fresh.
2. **Unique Topic Titles (`OppiData.kt`)**:
   * Literasi's 5th topic is **`"Penalaran Teks"`**, while Persiapan UTBK's 1st topic is **`"Penalaran Umum"`**. Never duplicate topic titles across subjects because `OppiPrefs` keys completion/accuracy by `topicTitle`.
   * Only call `OppiPrefs.markTopicCompleted()` when `OppiData.isPetaTopic(topicTitle)` is `true` so reading-module quizzes do not corrupt Peta Belajar progress/badges.
3. **Anti-XP-Farming & Portrait Lock (`QuizActivity.kt`, `AndroidManifest.xml`)**:
   * First pass awards `+10 XP`/correct answer and records the topic in `xp_claimed_topics`. Retakes run in *Mode Latihan* (still updates accuracy for remedial progress, no duplicate XP).
   * `QuizActivity` and `DiagnosticActivity` have `android:screenOrientation="portrait"` so rotation never resets an active quiz.
4. **Edge-to-Edge Status Bar & IME Insets (API 35–37)**:
   * `res/values/themes.xml` sets `android:statusBarColor = @color/oppi_yellow` and `android:windowLightStatusBar = true` so dark status bar icons stay readable.
   * `BaseActivity` checks `WindowInsetsCompat.Type.ime()` (hiding `bottomNavView` while typing), and `TanyaOppiActivity` / `NoteFormActivity` apply `systemBars() or ime()` bottom padding so the soft keyboard never covers text inputs.
5. **Visual Design Tokens**:
   * Fonts: `@font/outfit_bold` / `@font/outfit_semibold` (headings, buttons, numbers), `@font/inter` (body default in theme).
   * Colors (`res/values/colors.xml`): `oppi_primary` (`#4A6CF7`), `oppi_primary_dark` (`#3651D4`), `oppi_yellow` (`#FFB547`), `oppi_green` (`#2DD4A0`), `oppi_orange` (`#FF8A3D`), `oppi_red` (`#F05252`), `oppi_bg` (`#F6F7FB`), `oppi_card` (`#FFFFFF`), `oppi_text_primary` (`#1B1F3B`).
   * Adaptive launcher icon (`ic_launcher_background.xml` + `ic_launcher_foreground.xml`): Blue gradient `#5B7BFF → #3651D4`, white ring `"o"` + golden spark `#FFB547` inside the `66dp` safe zone of `108dp × 108dp`.

---

## 7. Current Status & Potential Next Enhancements

* **Status**: **Feature-complete & demo-ready.** All core flows, Tanya Oppi, Supabase REST API Studi Bareng, Room Notes CRUD, Notifications, Offline Mode, clean Beranda UI, custom Oppi app icon, and `README.md` are verified and pushed to GitHub.
* **Intentionally Lightweight / Optional Future Upgrades** (only build if user requests):
  1. Real video player (`ExoPlayer` / YouTube embed) inside `DetailActivity` (currently uses a lightweight visual summary dialog).
  2. Real LLM API integration for `TanyaOppiActivity` (currently uses fast offline `OppiTutorEngine` with live linear-equation solver).
  3. Cloud sync for User Accounts / Notes / Progress via Supabase Auth + RLS (currently intentionally local `SharedPreferences` + Room with RLS disabled on demo tables `oppi_chat` & `oppi_leaderboard`).
  4. Multi-device real-time polling/WebSocket for `oppi_chat` (currently refreshes on tab switch, `onResume()`, and after sending a message).
