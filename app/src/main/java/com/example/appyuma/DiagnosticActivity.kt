package com.example.appyuma

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appyuma.data.OppiData
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.databinding.ActivityDiagnosticBinding

class DiagnosticActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDiagnosticBinding
    private val questions = OppiData.diagnosticQuestions
    private var currentIndex = 0
    private var selectedIndex = -1
    private var correctCount = 0
    private val labels = listOf("A", "B", "C", "D")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDiagnosticBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Tes Awal Diagnostik"

        val optionCards = listOf(binding.cardOptA, binding.cardOptB, binding.cardOptC, binding.cardOptD)
        optionCards.forEachIndexed { idx, card ->
            card.setOnClickListener {
                selectedIndex = idx
                updateSelectionUi()
                binding.btnDiagNext.isEnabled = true
            }
        }

        binding.btnDiagNext.setOnClickListener {
            if (selectedIndex == questions[currentIndex].correctIndex) {
                correctCount++
            }
            currentIndex++
            if (currentIndex < questions.size) {
                showQuestion()
            } else {
                showResult()
            }
        }

        binding.btnFinishDiag.setOnClickListener {
            val intent = Intent(this, BaseActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        showQuestion()
    }

    private fun showQuestion() {
        selectedIndex = -1
        binding.btnDiagNext.isEnabled = false
        val q = questions[currentIndex]

        binding.tvDiagHeader.text = "Tes Awal · Soal ${currentIndex + 1} dari ${questions.size}"
        binding.pbDiag.progress = ((currentIndex + 1) * 100) / questions.size
        binding.tvDiagSubject.text = q.subject
        binding.tvDiagQuestion.text = q.question

        val optionTexts = listOf(binding.tvOptA, binding.tvOptB, binding.tvOptC, binding.tvOptD)
        q.options.forEachIndexed { idx, opt ->
            optionTexts[idx].text = "${labels[idx]}. $opt"
        }

        binding.btnDiagNext.text = if (currentIndex == questions.size - 1) "Lihat Hasil Tes Awal" else "Lanjut"
        updateSelectionUi()
    }

    private fun updateSelectionUi() {
        val cards = listOf(binding.cardOptA, binding.cardOptB, binding.cardOptC, binding.cardOptD)
        cards.forEachIndexed { idx, card ->
            val selected = idx == selectedIndex
            card.setCardBackgroundColor(
                ContextCompat.getColor(this, if (selected) R.color.oppi_lavender else R.color.oppi_card)
            )
            card.strokeColor = ContextCompat.getColor(
                this, if (selected) R.color.oppi_primary else R.color.oppi_border
            )
        }
    }

    private fun showResult() {
        val level = when {
            correctCount >= 4 -> "Level Siap UTBK"
            correctCount >= 2 -> "Level Menengah"
            else -> "Level Dasar"
        }

        OppiPrefs.ensureDefaults(this)
        OppiPrefs.setDiagnosticDone(this, true, level)
        OppiPrefs.addXp(this, 20)
        OppiPrefs.recordStudyActivity(this, incrementLesson = false)

        if (correctCount >= 4) {
            OppiPrefs.markTopicCompleted(this, "Penalaran Umum")
        }

        binding.layoutQuestions.visibility = View.GONE
        binding.layoutResult.visibility = View.VISIBLE
        binding.tvResultLevel.text = level
        binding.tvResultScore.text = "Skor $correctCount dari ${questions.size} · +20 XP Bonus"
        binding.tvResultRecommendation.text =
            "Peta Belajarmu telah disesuaikan!\n• Level penempatan: $level\n• Lencana 🎯 Langkah Awal terbuka!\n• Mulai dari topik aktif pertamamu di Beranda atau Peta Belajar."
    }
}
