package com.example.appyuma.data

data class TopicItem(
    val subject: String,
    val icon: String,
    val title: String,
    val desc: String,
    val formula: String,
    val steps: List<String>,
    val videoTitle: String
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val subject: String = ""
)

data class BadgeItem(
    val icon: String,
    val title: String,
    val desc: String,
    val unlocked: Boolean
)

object OppiData {

    val subjects = listOf("Matematika", "Literasi", "Sains", "Persiapan UTBK")

    val topicsBySubject: Map<String, List<TopicItem>> = mapOf(
        "Matematika" to listOf(
            TopicItem(
                "Matematika", "🔢", "Bilangan",
                "Mempelajari bilangan bulat, pecahan, persen, FPB/KPK, serta sifat operasi hitung dasar.",
                "a/b + c/d = (ad + bc) / bd",
                listOf("Pahami urutan operasi: Kurung -> Pangkat -> Kali/Bagi -> Tambah/Kurang", "Samakan penyebut saat menjumlahkan pecahan", "Gunakan pohon faktor untuk mencari FPB dan KPK"),
                "Video 3 Menit: Trik Cepat Operasi Bilangan"
            ),
            TopicItem(
                "Matematika", "✖️", "Eksponen",
                "Memahami aturan pangkat positif, negatif, nol, dan penyederhanaan bentuk akar.",
                "a^m × a^n = a^(m+n)  |  a^0 = 1",
                listOf("Perkalian basis sama -> pangkat dijumlahkan", "Pembagian basis sama -> pangkat dikurangkan", "Pangkat negatif -> 1 / a^n"),
                "Video 4 Menit: Rahasia Sifat Eksponen & Akar"
            ),
            TopicItem(
                "Matematika", "📈", "Persamaan Linear",
                "Menyelesaikan persamaan linear satu dan dua variabel beserta soal cerita kontekstual.",
                "ax + b = c  →  x = (c - b) / a",
                listOf("Kumpulkan suku bervariabel di ruas kiri dan konstanta di ruas kanan", "Bagi kedua ruas dengan koefisien variabel", "Cek kembali nilai x dengan substitusi ke persamaan awal"),
                "Video 4 Menit: Langkah Cepat Persamaan Linear"
            ),
            TopicItem(
                "Matematika", "⚖️", "Pertidaksamaan",
                "Menentukan himpunan penyelesaian pertidaksamaan linear dan kuadrat.",
                "ax + b > c  (tanda berbalik jika dikali/dibagi negatif)",
                listOf("Pindahkan suku sejenis seperti persamaan biasa", "Balik arah tanda jika mengali atau membagi dengan bilangan negatif", "Gambarkan interval solusi pada garis bilangan"),
                "Video 4 Menit: Garis Bilangan Pertidaksamaan"
            ),
            TopicItem(
                "Matematika", "📊", "Fungsi",
                "Relasi, domain, kodomain, fungsi komposisi, dan fungsi invers.",
                "(f ∘ g)(x) = f(g(x))",
                listOf("Substitusikan nilai x ke rumus fungsi dari dalam ke luar", "Untuk invers, tukar variabel x dan y lalu selesaikan untuk y", "Pastikan domain tidak membuat penyebut bernilai nol"),
                "Video 5 Menit: Komposisi & Invers Fungsi"
            ),
            TopicItem(
                "Matematika", "📐", "Trigonometri",
                "Perbandingan sinus, kosinus, tangen pada segitiga siku-siku dan sudut istimewa.",
                "sin = depan/miring | cos = samping/miring | tan = depan/samping",
                listOf("Hafalkan sudut istimewa 0°, 30°, 45°, 60°, 90°", "Gunakan identitas sin²θ + cos²θ = 1", "Perhatikan tanda positif/negatif di tiap kuadran"),
                "Video 5 Menit: Jembatan Keledai Trigonometri"
            )
        ),
        "Literasi" to listOf(
            TopicItem(
                "Literasi", "💡", "Ide Pokok",
                "Menentukan kalimat utama dan gagasan pokok paragraf deduktif maupun induktif.",
                "Ide Pokok = Topik Utama + Penjelasan Inti Paragraf",
                listOf("Baca kalimat pertama dan terakhir paragraf terlebih dahulu", "Cari kata kunci yang paling sering diulang", "Bedakan kalimat utama dengan kalimat penjelas"),
                "Video 3 Menit: Menemukan Ide Pokok dalam 10 Detik"
            ),
            TopicItem(
                "Literasi", "✏️", "Kalimat Efektif",
                "Mengidentifikasi syarat kehematan, kepaduan, dan ketepatan kata sesuai EYD V.",
                "Syarat Efektif = Minimal S + P, Hemat Kata, dan Logis",
                listOf("Pastikan kalimat memiliki Subjek dan Predikat yang jelas", "Hilangkan kata bermakna ganda seperti 'para siswa-siswa'", "Gunakan kata baku sesuai KBBI dan EYD V"),
                "Video 4 Menit: Ciri Kalimat Efektif UTBK"
            ),
            TopicItem(
                "Literasi", "🗣️", "Teks Argumentasi",
                "Menganalisis klaim, bukti pendukung, dan kekuatan argumen dalam paragraf.",
                "Argumen Kuat = Klaim Jelas + Data/Fakta Valid",
                listOf("Identifikasi pendapat utama (klaim) penulis", "Periksa apakah bukti berupa data, riset, atau sekadar opini", "Evaluasi hubungan logis antara bukti dan simpulan"),
                "Video 4 Menit: Membedah Klaim & Bukti Teks"
            ),
            TopicItem(
                "Literasi", "📰", "Teks Eksposisi",
                "Memahami struktur tesis, rangkaian argumen, dan penegasan ulang.",
                "Struktur = Tesis → Argumentasi → Penegasan Ulang",
                listOf("Tesis berada di awal sebagai pernyataan sudut pandang", "Bagian isi memaparkan fakta pendukung objektif", "Penutup menegaskan kembali gagasan utama"),
                "Video 3 Menit: Pola Struktur Teks Eksposisi"
            ),
            TopicItem(
                "Literasi", "🧠", "Penalaran Teks",
                "Menarik simpulan logis berdasarkan premis dan data bacaan.",
                "Jika P → Q dan P benar, maka Q pasti benar",
                listOf("Jangan memakai asumsi di luar teks bacaan", "Perhatikan kata kuantor: semua, sebagian, tidak ada", "Uji tiap opsi terhadap premis yang diberikan"),
                "Video 5 Menit: Logika Deduktif & Silogisme"
            ),
            TopicItem(
                "Literasi", "📖", "Reading Comprehension",
                "Menentukan main idea, reference, dan inference dalam teks bahasa Inggris.",
                "Skimming (Ide Utama) + Scanning (Detail Spesifik)",
                listOf("Baca pertanyaan terlebih dulu sebelum membaca seluruh teks", "Cari sinonim atau parafrase untuk soal vocabulary in context", "Tarik inference hanya dari petunjuk tersirat dalam paragraf"),
                "Video 5 Menit: Strategi Reading UTBK Inggris"
            )
        ),
        "Sains" to listOf(
            TopicItem(
                "Sains", "📏", "Besaran & Satuan",
                "Mengenal besaran pokok, besaran turunan, konversi satuan SI, dan angka penting.",
                "7 Besaran Pokok SI: m, kg, s, A, K, mol, cd",
                listOf("Konversi satuan ke SI sebelum menghitung rumus fisika", "Kenali dimensi dasar [L], [M], [T]", "Hitung angka penting dari digit bukan nol pertama"),
                "Video 3 Menit: Besaran Pokok & Konversi SI"
            ),
            TopicItem(
                "Sains", "🚗", "Gerak Lurus",
                "Menghitung jarak, perpindahan, kecepatan, dan percepatan pada GLB dan GLBB.",
                "v = v₀ + a·t  |  s = v₀·t + ½·a·t²",
                listOf("GLB memiliki kecepatan konstan (a = 0)", "GLBB memiliki percepatan tetap (dipercepat atau diperlambat)", "Luas di bawah grafik v-t menyatakan jarak tempuh"),
                "Video 4 Menit: Grafik & Rumus GLB - GLBB"
            ),
            TopicItem(
                "Sains", "🍎", "Hukum Newton",
                "Menerapkan hukum inersia, F = m·a, serta gaya aksi-reaksi pada benda.",
                "ΣF = m × a",
                listOf("Hukum I (ΣF = 0): benda diam atau bergerak lurus beraturan", "Hukum II: percepatan sebanding gaya dan berbanding terbalik massa", "Hukum III: gaya aksi sama besar dan berlawanan arah dengan reaksi"),
                "Video 4 Menit: Memahami 3 Hukum Newton"
            ),
            TopicItem(
                "Sains", "🧬", "Sel",
                "Struktur membran sel, nukleus, dan fungsi organel pada sel hewan dan tumbuhan.",
                "Mitokondria = Energi (ATP) | Ribosom = Sintesis Protein",
                listOf("Sel tumbuhan punya dinding sel, kloroplas, dan vakuola besar", "Nukleus mengatur seluruh aktivitas genetik sel", "Membran sel bersifat selektif permeabel"),
                "Video 4 Menit: Organel Sel Hewan vs Tumbuhan"
            ),
            TopicItem(
                "Sains", "⚛️", "Struktur Atom",
                "Konfigurasi elektron, nomor atom, nomor massa, dan posisi unsur di tabel periodik.",
                "Nomor Atom (Z) = Proton = Elektron (atom netral)",
                listOf("Jumlah neutron = Nomor Massa (A) - Nomor Atom (Z)", "Elektron valensi menentukan golongan unsur", "Jumlah kulit elektron menentukan periode unsur"),
                "Video 4 Menit: Konfigurasi Elektron Cepat"
            ),
            TopicItem(
                "Sains", "🧪", "Reaksi Kimia",
                "Penyetaraan persamaan reaksi dan konsep mol dalam stoikiometri.",
                "n = massa / Mr  |  V(STP) = n × 22,4 L",
                listOf("Pastikan jumlah atom kiri sama dengan kanan saat menyetarakan", "Ubah massa atau volume diketahui ke dalam satuan mol", "Gunakan perbandingan koefisien reaksi untuk mencari mol zat lain"),
                "Video 5 Menit: Stoikiometri & Konsep Mol"
            )
        ),
        "Persiapan UTBK" to listOf(
            TopicItem(
                "Persiapan UTBK", "🧩", "Penalaran Umum",
                "Subtes TPS yang menguji logika deduktif, induktif, serta penalaran kuantitatif dasar.",
                "Pola Deret + Silogisme + Kesesuaian Simpulan",
                listOf("Cari selisih atau rasio antar suku pada deret angka", "Gunakan diagram sederhana untuk premis bersyarat", "Hindari terburu-buru memilih jawaban yang hanya mirip kata"),
                "Video 4 Menit: Bedah Soal TPS Penalaran Umum"
            ),
            TopicItem(
                "Persiapan UTBK", "🔣", "Pengetahuan Kuantitatif",
                "Soal aljabar, geometri, statistika dasar, dan tipe kecukupan data UTBK.",
                "Cek Pernyataan (1) sendiri → Cek (2) sendiri → Gabungkan",
                listOf("Uji angka sederhana untuk mengecek ketaksamaan aljabar", "Pada soal kecukupan data, fokus pada cukup/tidaknya informasi", "Hafalkan rumus luas bangun datar dan rata-rata gabungan"),
                "Video 5 Menit: Trik Kecukupan Data UTBK"
            ),
            TopicItem(
                "Persiapan UTBK", "📚", "Pengetahuan Umum",
                "Kedalaman kosakata, hubungan antar makna kata, dan pemahaman wacana umum.",
                "Sinonim · Antonim · Makna Kontekstual · Imbuhan",
                listOf("Pahami makna kata dari konteks kalimat di sekitarnya", "Perhatikan fungsi imbuhan me-, ber-, pe-, -an", "Kenali hubungan makna asosiatif dan denotatif"),
                "Video 3 Menit: Trik Subtes PPU UTBK"
            ),
            TopicItem(
                "Persiapan UTBK", "📝", "Pemahaman Bacaan",
                "Kemampuan memahami isi bacaan, kelengkapan kalimat, dan kaidah penulisan.",
                "Tanda Baca · Huruf Kapital · Koherensi Paragraf",
                listOf("Cek penggunaan koma sebelum konjungsi intrakalimat tertentu", "Pastikan judul dan nama geografis memakai huruf kapital benar", "Temukan kalimat sumbang yang menyimpang dari ide pokok"),
                "Video 4 Menit: Kaidah EYD V untuk PBM"
            ),
            TopicItem(
                "Persiapan UTBK", "🇮🇩", "Literasi B. Indonesia",
                "Analisis mendalam teks sastra, sains populer, dan sosial humaniora.",
                "Tentukan Tema → Fakta Pendukung → Simpulan Tersirat",
                listOf("Gunakan teknik membaca memindai kata kunci pertanyaan", "Bandingkan dua teks jika soal menanyakan hubungan antarwacana", "Perhatikan sikap penulis terhadap isu dalam bacaan"),
                "Video 4 Menit: Strategi Literasi Indonesia"
            ),
            TopicItem(
                "Persiapan UTBK", "🇬🇧", "Literasi B. Inggris",
                "Pemahaman teks akademik bahasa Inggris tingkat menengah hingga lanjut.",
                "Main Idea · Author's Tone · Inference · Reference",
                listOf("Identifikasi kata sifat bernada positif/negatif untuk author's tone", "Cek kalimat sebelum pronoun untuk soal reference", "Eliminasi opsi terlalu ekstrem seperti 'always' atau 'never'"),
                "Video 5 Menit: Taklukkan Literasi Inggris UTBK"
            )
        )
    )

    fun allTopics(): List<TopicItem> = subjects.flatMap { topicsBySubject[it].orEmpty() }

    fun getTopicByTitle(title: String): TopicItem? =
        allTopics().firstOrNull { it.title.equals(title, ignoreCase = true) }

    fun isPetaTopic(title: String): Boolean = getTopicByTitle(title) != null

    val diagnosticQuestions = listOf(
        QuizQuestion(
            "Jika 2x + 6 = 14, berapakah nilai x?",
            listOf("2", "4", "6", "8"),
            1,
            "2x = 14 - 6 = 8, jadi x = 4.",
            "Matematika"
        ),
        QuizQuestion(
            "Hasil dari 2³ × 2² adalah ...",
            listOf("16", "24", "32", "64"),
            2,
            "2³ × 2² = 2^(3+2) = 2⁵ = 32.",
            "Matematika"
        ),
        QuizQuestion(
            "Kalimat utama yang terletak di awal paragraf disebut paragraf ...",
            listOf("Induktif", "Deduktif", "Campuran", "Naratif"),
            1,
            "Paragraf deduktif menempatkan gagasan utama pada kalimat awal.",
            "Literasi"
        ),
        QuizQuestion(
            "Benda bermassa 4 kg diberi gaya 20 N. Berapakah percepatannya?",
            listOf("2 m/s²", "4 m/s²", "5 m/s²", "8 m/s²"),
            2,
            "Berdasarkan Hukum II Newton: a = F / m = 20 / 4 = 5 m/s².",
            "Sains"
        ),
        QuizQuestion(
            "Lanjutan deret angka 3, 6, 12, 24, ... adalah ...",
            listOf("36", "42", "48", "54"),
            2,
            "Setiap suku dikali 2, sehingga 24 × 2 = 48.",
            "Persiapan UTBK"
        )
    )

    private val mathQuestions = listOf(
        QuizQuestion(
            "Jika 2x + 6 = 14, berapakah nilai x?",
            listOf("2", "4", "6", "8"),
            1,
            "2x = 14 - 6 = 8, jadi x = 4."
        ),
        QuizQuestion(
            "Nilai x yang memenuhi 3x - 5 = 16 adalah ...",
            listOf("5", "6", "7", "8"),
            2,
            "3x = 16 + 5 = 21, sehingga x = 21 / 3 = 7."
        ),
        QuizQuestion(
            "Hasil dari 5² × 5¹ adalah ...",
            listOf("25", "75", "125", "625"),
            2,
            "5² × 5¹ = 5^(2+1) = 5³ = 125."
        ),
        QuizQuestion(
            "Jika f(x) = 2x + 3, maka nilai f(5) adalah ...",
            listOf("10", "11", "13", "15"),
            2,
            "Substitusi x = 5: f(5) = 2(5) + 3 = 10 + 3 = 13."
        ),
        QuizQuestion(
            "Penyelesaian dari 4x - 2 < 10 adalah ...",
            listOf("x < 2", "x < 3", "x > 3", "x < 4"),
            1,
            "4x < 12, dibagi 4 menghasilkan x < 3."
        )
    )

    private val literasiQuestions = listOf(
        QuizQuestion(
            "Gagasan utama yang menjadi dasar pengembangan sebuah paragraf disebut ...",
            listOf("Kalimat penjelas", "Ide pokok", "Kata penghubung", "Ringkasan"),
            1,
            "Ide pokok adalah inti gagasan yang dijelaskan kalimat-kalimat lain."
        ),
        QuizQuestion(
            "Manakah penulisan kata baku yang benar sesuai KBBI?",
            listOf("Aktifitas", "Resiko", "Praktik", "Analisa"),
            2,
            "Bentuk baku yang benar adalah 'praktik' (bukan praktek)."
        ),
        QuizQuestion(
            "Kalimat 'Para siswa-siswa sedang belajar di perpustakaan' tidak efektif karena ...",
            listOf("Tidak punya subjek", "Pemborosan kata (pleonasme)", "Salah tanda baca", "Menggunakan bahasa asing"),
            1,
            "Kata 'para' sudah bermakna jamak sehingga cukup 'Para siswa'."
        ),
        QuizQuestion(
            "Bagian awal teks eksposisi yang memuat pendapat penulis disebut ...",
            listOf("Tesis", "Reorientasi", "Resolusi", "Koda"),
            0,
            "Struktur teks eksposisi dimulai dari tesis, lalu argumen, dan penegasan ulang."
        ),
        QuizQuestion(
            "Sinonim kata 'signifikan' dalam konteks bacaan ilmiah adalah ...",
            listOf("Sederhana", "Penting dan berarti", "Sementara", "Meragukan"),
            1,
            "'Signifikan' berarti penting atau memiliki pengaruh yang nyata."
        )
    )

    private val sainsQuestions = listOf(
        QuizQuestion(
            "Satuan SI untuk besaran pokok massa adalah ...",
            listOf("Gram", "Kilogram", "Newton", "Meter"),
            1,
            "Satuan Internasional (SI) untuk massa adalah kilogram (kg)."
        ),
        QuizQuestion(
            "Mobil melaju konstan 20 m/s selama 10 detik. Jarak tempuhnya adalah ...",
            listOf("100 m", "150 m", "200 m", "250 m"),
            2,
            "Pada GLB, s = v × t = 20 × 10 = 200 meter."
        ),
        QuizQuestion(
            "Gaya yang dibutuhkan untuk mempercepat benda 3 kg sebesar 4 m/s² adalah ...",
            listOf("7 N", "10 N", "12 N", "16 N"),
            2,
            "Hukum II Newton: F = m × a = 3 × 4 = 12 N."
        ),
        QuizQuestion(
            "Organel sel yang berfungsi sebagai pusat penghasil energi (ATP) adalah ...",
            listOf("Ribosom", "Mitokondria", "Lisosom", "Badan Golgi"),
            1,
            "Mitokondria melakukan respirasi seluler untuk menghasilkan ATP."
        ),
        QuizQuestion(
            "Atom netral dengan nomor atom 11 memiliki jumlah elektron sebanyak ...",
            listOf("10", "11", "12", "22"),
            1,
            "Pada atom netral, jumlah elektron sama dengan nomor atom (proton) = 11."
        )
    )

    private val utbkQuestions = listOf(
        QuizQuestion(
            "Semua pelajar rajin membaca. Budi adalah pelajar. Simpulan yang tepat adalah ...",
            listOf("Budi tidak rajin membaca", "Budi rajin membaca", "Sebagian pelajar adalah Budi", "Tidak dapat disimpulkan"),
            1,
            "Dengan silogisme deduktif, karena Budi pelajar maka Budi rajin membaca."
        ),
        QuizQuestion(
            "Lanjutan pola bilangan 2, 5, 9, 14, 20, ... adalah ...",
            listOf("25", "26", "27", "28"),
            2,
            "Selisih bertambah +3, +4, +5, +6, maka berikutnya +7 -> 20 + 7 = 27."
        ),
        QuizQuestion(
            "Jika harga baju Rp100.000 mendapat diskon 20%, harga bayarnya adalah ...",
            listOf("Rp75.000", "Rp80.000", "Rp85.000", "Rp90.000"),
            1,
            "Diskon = 20% × 100.000 = 20.000, jadi harga bayar Rp80.000."
        ),
        QuizQuestion(
            "In reading comprehension, 'skimming' is best used to find ...",
            listOf("Exact dates", "Main idea of the passage", "Grammar errors", "Word spelling"),
            1,
            "Skimming helps you quickly grasp the general/main idea of a text."
        ),
        QuizQuestion(
            "Rata-rata nilai 4 siswa adalah 80. Jika 1 siswa baru bernilai 90 masuk, rata-rata menjadi ...",
            listOf("81", "82", "84", "85"),
            1,
            "Total = (4 × 80) + 90 = 410. Rata-rata = 410 / 5 = 82."
        )
    )

    private val ipsQuestions = listOf(
        QuizQuestion(
            "Persamaan dasar akuntansi yang benar adalah ...",
            listOf("Harta = Utang - Modal", "Harta = Utang + Modal", "Modal = Harta + Utang", "Utang = Harta + Modal"),
            1,
            "Persamaan dasar akuntansi menyatakan Aset (Harta) = Kewajiban (Utang) + Ekuitas (Modal)."
        ),
        QuizQuestion(
            "Jika harga suatu barang naik sementara faktor lain tetap, maka jumlah barang yang diminta cenderung ...",
            listOf("Meningkat", "Menurun", "Tetap sama", "Tidak terpengaruh"),
            1,
            "Sesuai Hukum Permintaan: harga berbanding terbalik dengan jumlah barang yang diminta."
        ),
        QuizQuestion(
            "Peristiwa Rengasdengklok pada 16 Agustus 1945 bertujuan untuk ...",
            listOf("Menyusun UUD 1945", "Mendesak segera diproklamasikannya kemerdekaan", "Membentuk BPUPKI", "Menghadapi sekutu di Surabaya"),
            1,
            "Golongan muda mengamankan Soekarno-Hatta agar proklamasi segera dilaksanakan tanpa pengaruh Jepang."
        ),
        QuizQuestion(
            "Lapisan atmosfer tempat terjadinya fenomena cuaca seperti hujan dan angin adalah ...",
            listOf("Stratosfer", "Mesosfer", "Troposfer", "Termosfer"),
            2,
            "Troposfer adalah lapisan atmosfer terbawah tempat berlangsungnya gejala cuaca."
        ),
        QuizQuestion(
            "Perpindahan status sosial seseorang dari staf biasa menjadi manajer disebut mobilitas sosial ...",
            listOf("Horizontal", "Vertikal naik (social climbing)", "Vertikal turun (social sinking)", "Geografis"),
            1,
            "Kenaikan kedudukan ke strata lebih tinggi disebut mobilitas vertikal naik (social climbing)."
        )
    )

    fun getQuizQuestions(topicTitle: String, subject: String): List<QuizQuestion> {
        val exactTopic = getTopicByTitle(topicTitle)
        val combined = "${exactTopic?.subject ?: subject} $topicTitle"
        return when {
            combined.contains("Ekonomi", ignoreCase = true) ||
                combined.contains("Sejarah", ignoreCase = true) ||
                combined.contains("Geografi", ignoreCase = true) ||
                combined.contains("Sosiologi", ignoreCase = true) ||
                combined.contains("IPS", ignoreCase = true) -> ipsQuestions
            combined.contains("UTBK", ignoreCase = true) ||
                combined.contains("Manajemen Waktu", ignoreCase = true) ||
                combined.contains("Penalaran Umum", ignoreCase = true) ||
                combined.contains("Pengetahuan Kuantitatif", ignoreCase = true) ||
                combined.contains("Pengetahuan Umum", ignoreCase = true) ||
                combined.contains("Pemahaman Bacaan", ignoreCase = true) -> utbkQuestions
            combined.contains("Literasi", ignoreCase = true) ||
                combined.contains("Reading", ignoreCase = true) ||
                combined.contains("Ide Pokok", ignoreCase = true) ||
                combined.contains("Kalimat", ignoreCase = true) ||
                combined.contains("Teks", ignoreCase = true) -> literasiQuestions
            combined.contains("Sains", ignoreCase = true) ||
                combined.contains("Fisika", ignoreCase = true) ||
                combined.contains("Biologi", ignoreCase = true) ||
                combined.contains("Kimia", ignoreCase = true) -> sainsQuestions
            else -> mathQuestions
        }
    }
}
