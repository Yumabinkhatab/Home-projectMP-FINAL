package com.example.appyuma.data

import java.util.Locale
import kotlin.math.abs

data class TutorReply(
    val answer: String,
    val simplerExplanation: String,
    val relatedTopic: String,
    val relatedSubject: String
)

object OppiTutorEngine {

    val quickPrompts = listOf(
        "Cara cari x di 3x - 5 = 10?",
        "Rumus GLBB & Hukum Newton",
        "Cara cepat cari Ide Pokok",
        "Sifat-sifat Eksponen",
        "Fungsi Organel Sel",
        "Tips UTBK Penalaran Umum"
    )

    fun reply(rawQuestion: String): TutorReply {
        val q = rawQuestion.trim()
        val lower = q.lowercase(Locale.US)

        // 1. Coba deteksi persamaan linear sederhana seperti "3x - 5 = 10" atau "2x + 6 = 14"
        solveLinearEquation(lower)?.let { return it }

        // 2. Cocokkan kata kunci materi SMA & UTBK
        return when {
            lower.contains("eksponen") || lower.contains("pangkat") || lower.contains("akar") -> TutorReply(
                answer = "Yuk langkah demi langkah untuk Eksponen:\n" +
                    "1. Perkalian basis sama: a^m × a^n = a^(m+n)\n" +
                    "2. Pembagian basis sama: a^m ÷ a^n = a^(m-n)\n" +
                    "3. Pangkat nol: a^0 = 1 (untuk a ≠ 0)\n" +
                    "4. Contoh: 2³ × 2² = 2^(3+2) = 2⁵ = 32.",
                simplerExplanation = "Analogi simpel: anggap pangkat sebagai 'jumlah pengulangan'. Kalau 2³ (tiga angka 2) dikali 2² (dua angka 2), total ada 5 angka 2 → 2⁵ = 32!",
                relatedTopic = "Eksponen",
                relatedSubject = "Matematika"
            )
            lower.contains("linear") || lower.contains("persamaan") || lower.contains("cari x") -> TutorReply(
                answer = "Yuk langkah demi langkah Persamaan Linear (ax + b = c):\n" +
                    "1. Pindahkan konstanta b ke ruas kanan (tanda + jadi −, atau − jadi +).\n" +
                    "2. Bagi hasil ruas kanan dengan koefisien a.\n" +
                    "3. Cek kembali dengan memasukkan nilai x ke persamaan awal.\n" +
                    "Tips: Kamu juga bisa langsung ketik soalnya, misalnya '3x - 5 = 10'!",
                simplerExplanation = "Bayangkan tanda '=' seperti timbangan seimbang. Apa pun yang kamu lakukan di kiri (tambah/kurang/bagi), lakukan hal yang sama di kanan sampai x sendirian!",
                relatedTopic = "Persamaan Linear",
                relatedSubject = "Matematika"
            )
            lower.contains("fungsi") || lower.contains("invers") || lower.contains("komposisi") -> TutorReply(
                answer = "Yuk langkah demi langkah materi Fungsi:\n" +
                    "1. Substitusi: untuk mencari f(5) dari f(x) = 2x + 3, ganti semua x dengan 5 → 2(5) + 3 = 13.\n" +
                    "2. Komposisi (f ∘ g)(x) = f(g(x)) → kerjakan dari dalam ke luar.\n" +
                    "3. Invers: ubah f(x) jadi y, tukar x dan y, lalu selesaikan untuk y.",
                simplerExplanation = "Anggap fungsi seperti mesin jus: x adalah buah yang masuk, rumus f(x) adalah proses blendernya, dan hasilnya adalah jus yang keluar!",
                relatedTopic = "Fungsi",
                relatedSubject = "Matematika"
            )
            lower.contains("trigonometri") || lower.contains("sin") || lower.contains("cos") || lower.contains("tan") -> TutorReply(
                answer = "Yuk ingat jembatan keledai Trigonometri:\n" +
                    "1. sin = Depan / Miring (DeMi)\n" +
                    "2. cos = Samping / Miring (SaMi)\n" +
                    "3. tan = Depan / Samping (DeSa)\n" +
                    "4. Identitas utama: sin²θ + cos²θ = 1.",
                simplerExplanation = "Cukup hafalkan 3 kata sakti: SIN-DeMi, COS-SaMi, TAN-DeSa, lalu hafalkan sudut istimewa 0°, 30°, 45°, 60°, 90°!",
                relatedTopic = "Trigonometri",
                relatedSubject = "Matematika"
            )
            lower.contains("ide pokok") || lower.contains("paragraf") || lower.contains("deduktif") || lower.contains("kalimat efektif") -> TutorReply(
                answer = "Yuk langkah demi langkah mencari Ide Pokok:\n" +
                    "1. Baca kalimat pertama dan kalimat terakhir paragraf dulu.\n" +
                    "2. Jika kalimat utama di awal → paragraf Deduktif; di akhir → Induktif.\n" +
                    "3. Cari kata kunci yang paling sering diulang di kalimat penjelas.\n" +
                    "4. Hindari opsi yang terlalu sempit (hanya contoh) atau terlalu luas.",
                simplerExplanation = "Tanyakan ke dirimu setelah membaca 1 paragraf: 'Kalau paragraf ini diringkas jadi 1 kalimat saja, intinya ngomongin apa?' Itulah ide pokoknya!",
                relatedTopic = "Ide Pokok",
                relatedSubject = "Literasi"
            )
            lower.contains("newton") || lower.contains("glbb") || lower.contains("glb") || lower.contains("gerak") || lower.contains("fisika") -> TutorReply(
                answer = "Yuk langkah demi langkah Fisika Gerak & Newton:\n" +
                    "1. GLB (kecepatan tetap): s = v × t\n" +
                    "2. GLBB (percepatan tetap): v = v₀ + a·t dan s = v₀·t + ½·a·t²\n" +
                    "3. Hukum II Newton: ΣF = m × a → percepatan a = F / m.\n" +
                    "4. Pastikan satuan sudah SI (meter, kilogram, sekon) sebelum menghitung.",
                simplerExplanation = "Ingat segitiga F = m × a: makin berat massa (m), makin susah didorong sehingga percepatan (a) makin kecil untuk gaya (F) yang sama!",
                relatedTopic = "Hukum Newton",
                relatedSubject = "Sains"
            )
            lower.contains("sel") || lower.contains("organel") || lower.contains("mitokondria") || lower.contains("biologi") -> TutorReply(
                answer = "Yuk kenali fungsi Organel Sel yang paling sering keluar:\n" +
                    "1. Mitokondria → pusat energi (respirasi menghasilkan ATP).\n" +
                    "2. Ribosom → tempat sintesis protein.\n" +
                    "3. Nukleus → pengatur seluruh aktivitas & materi genetik.\n" +
                    "4. Kloroplas & Dinding Sel → khusus ada di sel tumbuhan.",
                simplerExplanation = "Bayangkan sel seperti sebuah kota: Nukleus = balai kota, Mitokondria = pembangkit listrik, Ribosom = pabrik protein, Membran sel = gerbang tol!",
                relatedTopic = "Sel",
                relatedSubject = "Sains"
            )
            lower.contains("atom") || lower.contains("kimia") || lower.contains("mol") || lower.contains("stoikiometri") -> TutorReply(
                answer = "Yuk langkah cepat Kimia Dasar:\n" +
                    "1. Atom netral: Jumlah Proton = Elektron = Nomor Atom (Z).\n" +
                    "2. Jumlah Neutron = Nomor Massa (A) − Nomor Atom (Z).\n" +
                    "3. Konsep Mol: n = massa (gram) / Mr.\n" +
                    "4. Volume gas STP: V = n × 22,4 liter.",
                simplerExplanation = "Dalam stoikiometri, 'mol' adalah jembatan utama. Apa pun data soalnya (gram atau liter), ubah dulu ke mol, baru pakai perbandingan koefisien reaksi!",
                relatedTopic = "Struktur Atom",
                relatedSubject = "Sains"
            )
            lower.contains("utbk") || lower.contains("penalaran") || lower.contains("silogisme") || lower.contains("deret") -> TutorReply(
                answer = "Yuk strategi cepat UTBK Penalaran Umum:\n" +
                    "1. Soal deret angka: cek pola selisih (+ / −) dulu, baru cek rasio (× / ÷) atau pola lompat 2.\n" +
                    "2. Soal silogisme: jika Semua A adalah B, dan X adalah A → maka X pasti B.\n" +
                    "3. Jangan gunakan asumsi pribadi di luar premis bacaan.\n" +
                    "4. Terapkan metode 2 putaran: selesaikan soal mudah dalam ≤ 60 detik.",
                simplerExplanation = "Kunci TPS UTBK bukan hafalan, tapi ketelitian membaca pola. Kalau 60 detik masih buntu, tandai dulu dan lanjut ke soal berikutnya!",
                relatedTopic = "Penalaran Umum",
                relatedSubject = "Persiapan UTBK"
            )
            lower.contains("ekonomi") || lower.contains("akuntansi") || lower.contains("sejarah") || lower.contains("sosiologi") -> TutorReply(
                answer = "Ringkasan cepat konsep IPS SMA:\n" +
                    "1. Akuntansi: Harta = Utang + Modal.\n" +
                    "2. Hukum Permintaan: Harga naik → jumlah diminta turun.\n" +
                    "3. Sosiologi: mobilitas vertikal (naik/turun status) vs horizontal (setara).\n" +
                    "4. Sejarah: pahami urutan kronologi sebab-akibat peristiwa, bukan sekadar hafal tahun.",
                simplerExplanation = "Untuk IPS, buat peta konsep 3 kata kunci per bab di menu Catatan Belajar agar lebih mudah diingat saat ujian!",
                relatedTopic = "Rangkuman Ekonomi & Akuntansi Dasar",
                relatedSubject = "IPS"
            )
            else -> TutorReply(
                answer = "Pertanyaan bagus! Untuk memahami \"$q\", coba ikuti 3 langkah belajar ala Oppi:\n" +
                    "1. Identifikasi kata kunci atau rumus utama pada topiknya.\n" +
                    "2. Uraikan informasi yang diketahui dan yang ditanyakan satu per satu.\n" +
                    "3. Uji pemahamanmu lewat kuis singkat 5 soal!\n\n" +
                    "Kamu bisa tanya spesifik seperti '3x - 5 = 10', 'Rumus GLBB', 'Ide Pokok', 'Eksponen', 'Organel Sel', atau 'Tips UTBK'.",
                simplerExplanation = "Coba ketuk salah satu topik cepat di atas atau ketik langsung soal persamaan seperti '2x + 6 = 14', nanti Oppi bantu hitung langkah demi langkah!",
                relatedTopic = "Persamaan Linear",
                relatedSubject = "Matematika"
            )
        }
    }

    private fun solveLinearEquation(lower: String): TutorReply? {
        // Cocokkan pola seperti: "3x - 5 = 10", "2x+6=14", "x + 4 = 9"
        val regex = Regex("""(-?\d*)\s*x\s*([+-])\s*(\d+)\s*=\s*(-?\d+)""")
        val match = regex.find(lower) ?: return null

        val aStr = match.groupValues[1]
        val a = when (aStr) {
            "", "+" -> 1
            "-" -> -1
            else -> aStr.toIntOrNull() ?: return null
        }
        if (a == 0) return null

        val sign = match.groupValues[2]
        val bVal = match.groupValues[3].toIntOrNull() ?: return null
        val c = match.groupValues[4].toIntOrNull() ?: return null

        val rhs = if (sign == "+") c - bVal else c + bVal
        val moveText = if (sign == "+") "Pindahkan +$bVal ke kanan menjadi −$bVal" else "Pindahkan −$bVal ke kanan menjadi +$bVal"

        val xDisplay = if (rhs % a == 0) {
            (rhs / a).toString()
        } else {
            String.format(Locale.US, "%.2f", rhs.toDouble() / a.toDouble())
        }

        val eqPretty = "${if (a == 1) "" else a}x $sign $bVal = $c"
        val aAbs = abs(a)

        return TutorReply(
            answer = "Yuk langkah demi langkah untuk $eqPretty:\n" +
                "1. $moveText → ${a}x = $rhs\n" +
                "2. Bagi kedua ruas dengan $a → x = $rhs / $a\n" +
                "3. Jadi, nilai x = $xDisplay ✓\n\n" +
                "Mau coba soal latihan serupa?",
            simplerExplanation = "Cara paling gampang mengingatnya: lawan dari '−' adalah '+', dan lawan dari 'kali ($aAbs)' adalah 'bagi ($aAbs)'. Jadi kita balik operasinya satu per satu sampai x tinggal sendiri = $xDisplay!",
            relatedTopic = "Persamaan Linear",
            relatedSubject = "Matematika"
        )
    }
}
