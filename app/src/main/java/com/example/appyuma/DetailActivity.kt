package com.example.appyuma

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appyuma.Note.NoteFormActivity
import com.example.appyuma.data.OppiData
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val isLesson = intent.getBooleanExtra(EXTRA_IS_LESSON, false)
        val detailTitle = intent.getStringExtra(EXTRA_TITLE) ?: "Oppi: Teman Belajar Adaptif"
        val detailSubtitle = intent.getStringExtra(EXTRA_SUBTITLE) ?: "Untuk pelajar SMA/SMK & persiapan UTBK"
        val detailCategory = intent.getStringExtra(EXTRA_CATEGORY) ?: "Pendidikan Digital (EdTech)"
        val detailSubject = intent.getStringExtra(EXTRA_SUBJECT) ?: detailCategory.substringBefore(" ·")
        val detailDescription = intent.getStringExtra(EXTRA_DESCRIPTION)
            ?: "Oppi adalah teman belajar adaptif: tes awal membentuk Peta Belajar personal, materi micro-lesson 5 menit, kuis dengan XP & streak, Tanya Oppi (tutor langkah demi langkah), serta Studi Bareng online tersinkronisasi Supabase. Hemat kuota dengan mode offline."
        val detailPoints = intent.getStringExtra(EXTRA_POINTS)
            ?: "Fitur Inti:\n• Tes diagnostik & Peta Belajar adaptif\n• Micro-lesson 5 menit & kuis interaktif ber-timer\n• Tanya Oppi: tutor langkah demi langkah\n• Studi Bareng & Leaderboard online (Supabase REST API)\n• Dasbor Progres, Pengingat Harian & Catatan Belajar (Room)"

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = if (isLesson) "Micro-Lesson" else "Tentang Oppi"
            subtitle = detailTitle
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        binding.tvCategory.text = detailCategory
        binding.tvDetailTitle.text = detailTitle
        binding.tvDetailSubtitle.text = detailSubtitle
        binding.tvDetailDescription.text = detailDescription
        binding.tvFeature.text = detailPoints

        val topic = OppiData.getTopicByTitle(detailTitle)
        if (isLesson) {
            val videoTitle = topic?.videoTitle ?: "Video 4 Menit: Ringkasan Visual $detailTitle"
            val formula = topic?.formula ?: "Pahami Konsep → Contoh Soal → Latihan 5 Menit"
            val steps = topic?.steps ?: listOf(
                "Baca ringkasan konsep inti selama 2 menit",
                "Catat poin kunci ke Catatan Belajar pribadimu",
                "Kerjakan kuis 5 soal untuk meraih +50 XP"
            )

            binding.cvVideoCard.visibility = View.VISIBLE
            binding.cvInfographic.visibility = View.VISIBLE
            binding.btnStartQuiz.visibility = View.VISIBLE
            binding.btnCreateNote.visibility = View.VISIBLE
            binding.btnSaveOffline.visibility = View.VISIBLE

            binding.tvVideoTitle.text = videoTitle
            binding.tvFormula.text = formula
            binding.tvInfographicSteps.text = steps.mapIndexed { i, step ->
                "${i + 1}. $step"
            }.joinToString("\n\n")

            binding.cvVideoCard.setOnClickListener {
                val modeInfo = if (OppiPrefs.isOfflineMode(this)) {
                    "Mode Offline aktif — menampilkan ringkasan visual hemat kuota."
                } else {
                    "Ringkasan visual micro-lesson siap dipelajari!"
                }
                AlertDialog.Builder(this)
                    .setTitle(videoTitle)
                    .setMessage(
                        "$modeInfo\n\nRumus / Kunci Utama:\n$formula\n\nAlur Visual:\n" +
                            steps.mapIndexed { i, s -> "Langkah ${i + 1}: $s" }.joinToString("\n")
                    )
                    .setPositiveButton("Mengerti", null)
                    .show()
            }

            updateOfflineButton(detailTitle)
            binding.btnSaveOffline.setOnClickListener {
                val saved = OppiPrefs.toggleSavedModule(this, detailTitle)
                updateOfflineButton(detailTitle)
                val msg = if (saved) "Disimpan untuk dibaca offline" else "Dihapus dari daftar offline"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }

            binding.btnStartQuiz.setOnClickListener {
                startActivity(QuizActivity.createIntent(this, detailTitle, detailSubject))
            }
        } else {
            binding.cvVideoCard.visibility = View.GONE
            binding.cvInfographic.visibility = View.GONE
            binding.btnStartQuiz.visibility = View.GONE
            binding.btnCreateNote.visibility = View.GONE
            binding.btnSaveOffline.visibility = View.GONE
        }

        binding.btnCreateNote.setOnClickListener {
            val noteIntent = Intent(this, NoteFormActivity::class.java).apply {
                putExtra(NoteFormActivity.EXTRA_NOTE_TITLE, "Catatan: $detailTitle")
            }
            startActivity(noteIntent)
        }

        binding.btnBackBottom.setOnClickListener {
            finish()
        }
    }

    private fun updateOfflineButton(title: String) {
        val saved = OppiPrefs.isModuleSaved(this, title)
        binding.btnSaveOffline.text = if (saved) "✅ Tersimpan" else "📥 Simpan Offline"
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_DESCRIPTION = "extra_description"
        const val EXTRA_POINTS = "extra_points"
        const val EXTRA_IS_LESSON = "extra_is_lesson"
        const val EXTRA_SUBJECT = "extra_subject"

        fun createIntent(
            context: Context,
            title: String,
            subtitle: String,
            category: String,
            description: String,
            points: String,
            isLesson: Boolean = true,
            subject: String = category.substringBefore(" ·")
        ): Intent {
            return Intent(context, DetailActivity::class.java).apply {
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_SUBTITLE, subtitle)
                putExtra(EXTRA_CATEGORY, category)
                putExtra(EXTRA_DESCRIPTION, description)
                putExtra(EXTRA_POINTS, points)
                putExtra(EXTRA_IS_LESSON, isLesson)
                putExtra(EXTRA_SUBJECT, subject)
            }
        }
    }
}
