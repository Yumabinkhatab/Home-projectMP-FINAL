# Oppi — Teman Belajar Adaptif

Aplikasi mobile **EdTech** berbasis Android (Kotlin + XML + View Binding) untuk pelajar SMA/SMK dan persiapan UTBK-SNBT. Proyek ini dikembangkan sebagai **Home Project** mata kuliah **Mobile Programming**.

> *"oppi"* (Bahasa Finlandia) berarti belajar / ilmu — *Belajar jadi lebih dekat.*

---

## Identitas Kelompok

* **Kelompok**: 19
* **Anggota**:
  * Yuma Wisesa Jigme (`2455301199`)
  * M. Fitra Azizi (`2355301103`)
* **Kelas**: 3 TI A
* **Program Studi**: Teknik Informatika — Politeknik Caltex Riau (TA 2026 / 2027)
* **Dosen / ILB**:
  * Puja Hanifah S.S.T., M.MSI.
  * Irgi Yoga Pangestu, S.TR.KOM

---

## Alur Aplikasi

```text
Splash -> Onboarding -> Masuk / Daftar -> Tes Awal Diagnostik -> Beranda
  ├── Peta Belajar -> Micro-Lesson -> Kuis Interaktif -> Hasil & XP -> Progres
  ├── Tanya Oppi (Tutor Langkah demi Langkah)
  ├── Studi Bareng (Chat Grup & Leaderboard Online via Supabase)
  ├── Lainnya (Modul Baca, Daftar Materi, Tips, Catatan Belajar Room)
  └── Profil & Pengaturan (Pengingat Harian, Mode Offline, Logout)
```

---

## Fitur Utama

* **Splash Screen & Onboarding**: Layar pengenalan 3 halaman menggunakan `ViewPager2` dan `DotsIndicator`, dengan status sesi tersimpan di `SharedPreferences`.
* **Masuk, Daftar Akun & Tes Awal Diagnostik**: Pendaftaran akun dengan pilihan jenjang kelas, penyimpanan progres per pengguna, serta tes diagnostik awal untuk menentukan level penempatan dan membuka lencana awal.
* **Beranda**: Sapaan dinamis, indikator XP & streak, target belajar harian, kartu *Lanjutkan Belajar*, akses cepat **Tanya Oppi** & **Portal Resmi SNPMB (`WebView`)**, serta saran remedial otomatis.
* **Peta Belajar Adaptif**: Filter kategori mata pelajaran (`Matematika`, `Literasi`, `Sains`, `Persiapan UTBK`) dengan `ChipGroup` dan petak topik `GridLayout` 2×3 yang otomatis terbuka setelah lulus kuis topik sebelumnya.
* **Micro-Lesson & Kuis Interaktif**: Ringkasan konsep, infografis langkah, simpan offline, serta kuis pilihan ganda A–D ber-timer 45 detik per soal dengan pembahasan instan, perolehan XP, dan mode latihan ulang.
* **Tanya Oppi**: Tutor interaktif langkah demi langkah yang dilengkapi solver persamaan linear sederhana, pertanyaan cepat, tombol *Jelaskan lagi*, dan pintasan ke latihan soal.
* **Dasbor Progres Belajar**: Grafik batang (*bar chart*) XP mingguan, persentase penguasaan per mata pelajaran, koleksi lencana (*badges*), dan rekomendasi remedial.
* **Studi Bareng (Supabase REST API + Room Fallback)**: Chat diskusi grup dan *leaderboard* mingguan yang tersinkronisasi ke **Supabase (`schema mobile`: `oppi_chat` & `oppi_leaderboard`)** menggunakan **Retrofit + Gson**, lengkap dengan fallback lokal (**Room Database**), tantangan streak 5 hari, dan tombol *Ajak Teman*.
* **Menu Lainnya & Catatan Belajar (Room CRUD)**: Katalog 12 modul baca dengan filter offline (`Glide`), daftar 10 materi SMA/UTBK, tips belajar, serta CRUD Catatan Belajar berbasis **Room / SQLite** dengan badge jumlah catatan dinamis.
* **Profil & Pengingat Belajar Harian**: Penjadwalan notifikasi belajar harian menggunakan `AlarmManager` & `TimePickerDialog`, tombol tes notifikasi, toggle mode offline, dan ulangi tes diagnostik.

---

## Teknologi yang Digunakan

* **Bahasa & UI**: Kotlin, XML Layout, View Binding, Material 3, Font `Outfit` & `Inter`
* **Navigasi & Komponen**: `BottomNavigationView`, `ViewPager2`, `TabLayout`, `DotsIndicator`, `RecyclerView`, `GridLayout`, `ChipGroup`, `WebView`
* **Penyimpanan Lokal**: `Room Database` (`NoteEntity`, `ChatMessageEntity`) & `SharedPreferences`
* **Jaringan & Backend**: `Retrofit 2.11.0`, `Gson Converter`, dan **Supabase PostgreSQL Data REST API** (`schema mobile`)
* **Media & Utilitas**: `Glide 4.16.0`, `AlarmManager` + `NotificationCompat`, Kotlin Coroutines (`lifecycleScope`)

---

## Struktur Proyek

```text
app/src/main/java/com/example/appyuma/
├── Home/               # HomeFragment (Beranda)
├── PetaBelajar/        # PetaBelajarFragment (Peta Belajar 4 mapel)
├── Progres/            # ProgresFragment (Bar chart mingguan, penguasaan, lencana)
├── Message/            # Studi Bareng (Chat, Leaderboard) & tutorial/ (Onboarding)
├── More/               # TabLayout Lainnya (Modul, Materi, Tips, Catatan)
├── Note/               # CRUD Catatan Belajar (Room Database)
├── data/
│   ├── api/            # OppiApiModels, OppiApiService, OppiRetrofitClient
│   ├── dao/            # NoteDao, ChatMessageDao
│   ├── entity/         # NoteEntity, ChatMessageEntity
│   ├── AppDatabase.kt
│   ├── OppiData.kt
│   ├── OppiPrefs.kt
│   └── OppiTutorEngine.kt
├── reminder/           # ReminderHelper & StudyReminderReceiver
└── *Activity.kt        # Splash, Login, Register, Diagnostic, Base, Detail, Quiz, TanyaOppi, Profile, WebView
```

---

## Cara Menjalankan Proyek

1. Clone repositori ini lalu buka foldernya di **Android Studio**:
   ```bash
   git clone https://github.com/Yumabinkhatab/Home-projectMP-FINAL.git
   ```
2. Pastikan **Gradle Sync** selesai dengan **JDK 11+** (`minSdk = 29`, `compileSdk = 37`).
3. Jalankan aplikasi pada emulator Android (disarankan API 34–37) atau perangkat fisik.
4. Untuk fitur online **Studi Bareng**, aplikasi terhubung ke endpoint Supabase pada `data/api/OppiRetrofitClient.kt` (`mobile.oppi_chat` & `mobile.oppi_leaderboard`). Jika perangkat dalam mode offline, aplikasi otomatis menggunakan penyimpanan lokal (**Room**).
