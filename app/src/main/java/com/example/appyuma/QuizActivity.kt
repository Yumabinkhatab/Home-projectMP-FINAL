package com.example.appyuma

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.appyuma.data.OppiData
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.data.QuizQuestion
import com.example.appyuma.data.api.OppiRetrofitClient
import com.example.appyuma.databinding.ActivityQuizBinding
import kotlinx.coroutines.launch
import java.util.Locale

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private lateinit var questions: List<QuizQuestion>
    private var topicTitle = "Persamaan Linear"
    private var subjectName = "Matematika"
    private var currentIndex = 0
    private var correctCount = 0
    private var earnedXp = 0
    private var answered = false
    private var isRetake = false
    private var timer: CountDownTimer? = null
    private val labels = listOf("A", "B", "C", "D")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        topicTitle = intent.getStringExtra(EXTRA_TOPIC) ?: "Persamaan Linear"
        subjectName = intent.getStringExtra(EXTRA_SUBJECT) ?: "Matematika"
        questions = OppiData.getQuizQuestions(topicTitle, subjectName)
        isRetake = OppiPrefs.isTopicXpClaimed(this, topicTitle)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Kuis · $topicTitle"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        val cards = listOf(binding.cardA, binding.cardB, binding.cardC, binding.cardD)
        cards.forEachIndexed { idx, card ->
            card.setOnClickListener {
                if (!answered) checkAnswer(idx)
            }
        }

        binding.btnNextQuestion.setOnClickListener {
            currentIndex++
            if (currentIndex < questions.size) {
                showQuestion()
            } else {
                showSummary()
            }
        }

        binding.btnOpenProgress.setOnClickListener {
            val intent = Intent(this, BaseActivity::class.java).apply {
                putExtra(BaseActivity.EXTRA_START_TAB, R.id.progres)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        binding.btnSummaryDone.setOnClickListener {
            finish()
        }

        showQuestion()
    }

    private fun showQuestion() {
        answered = false
        val q = questions[currentIndex]

        binding.tvQuestionCounter.text = "Soal ${currentIndex + 1} dari ${questions.size}"
        binding.pbQuiz.progress = ((currentIndex + 1) * 100) / questions.size
        binding.tvQuestion.text = q.question
        binding.cardFeedback.visibility = View.GONE
        binding.btnNextQuestion.isEnabled = false
        binding.btnNextQuestion.text =
            if (currentIndex == questions.size - 1) "LIHAT HASIL" else "SOAL BERIKUTNYA"

        val cards = listOf(binding.cardA, binding.cardB, binding.cardC, binding.cardD)
        val texts = listOf(binding.tvOptA, binding.tvOptB, binding.tvOptC, binding.tvOptD)

        cards.forEachIndexed { idx, card ->
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.oppi_card))
            card.strokeColor = ContextCompat.getColor(this, R.color.oppi_border)
            texts[idx].text = "${labels[idx]}. ${q.options[idx]}"
        }

        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()
        timer = object : CountDownTimer(45000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val sec = millisUntilFinished / 1000
                binding.tvTimer.text = String.format(Locale.US, "⏱ 0:%02d", sec)
            }

            override fun onFinish() {
                binding.tvTimer.text = "⏱ 0:00"
                if (!answered) checkAnswer(-1)
            }
        }.start()
    }

    private fun checkAnswer(chosenIndex: Int) {
        answered = true
        timer?.cancel()

        val q = questions[currentIndex]
        val cards = listOf(binding.cardA, binding.cardB, binding.cardC, binding.cardD)
        val isCorrect = chosenIndex == q.correctIndex

        cards[q.correctIndex].setCardBackgroundColor(ContextCompat.getColor(this, R.color.oppi_mint))
        cards[q.correctIndex].strokeColor = ContextCompat.getColor(this, R.color.oppi_green)

        if (isCorrect) {
            correctCount++
            if (!isRetake) {
                earnedXp += 10
                OppiPrefs.addXp(this, 10)
            }
            binding.cardFeedback.setCardBackgroundColor(ContextCompat.getColor(this, R.color.oppi_mint))
            binding.cardFeedback.strokeColor = ContextCompat.getColor(this, R.color.oppi_green)
            binding.tvFeedbackTitle.text = if (isRetake) "Benar! (Mode Latihan)" else "Benar! +10 XP"
        } else {
            if (chosenIndex in cards.indices) {
                cards[chosenIndex].setCardBackgroundColor(ContextCompat.getColor(this, R.color.oppi_cream))
                cards[chosenIndex].strokeColor = ContextCompat.getColor(this, R.color.oppi_red)
            }
            binding.cardFeedback.setCardBackgroundColor(ContextCompat.getColor(this, R.color.oppi_cream))
            binding.cardFeedback.strokeColor = ContextCompat.getColor(this, R.color.oppi_orange)
            binding.tvFeedbackTitle.text = if (chosenIndex == -1) "Waktu Habis!" else "Belum Tepat"
        }

        binding.tvFeedbackDesc.text = q.explanation
        binding.cardFeedback.visibility = View.VISIBLE
        binding.btnNextQuestion.isEnabled = true
    }

    private fun showSummary() {
        timer?.cancel()
        val accuracy = (correctCount * 100) / questions.size
        val passed = accuracy >= 60
        val isPeta = OppiData.isPetaTopic(topicTitle)

        if (isPeta) {
            OppiPrefs.saveTopicAccuracy(this, topicTitle, accuracy)
            if (passed) {
                OppiPrefs.markTopicCompleted(this, topicTitle)
            }
        }
        if (passed && !isRetake) {
            OppiPrefs.markTopicXpClaimed(this, topicTitle)
        }
        OppiPrefs.recordStudyActivity(this, incrementLesson = true)

        lifecycleScope.launch {
            try {
                OppiRetrofitClient.syncCurrentUserLeaderboard(this@QuizActivity)
            } catch (_: Exception) {
                // Sinkronisasi background bersifat opsional bila offline
            }
        }

        binding.layoutQuiz.visibility = View.GONE
        binding.layoutSummary.visibility = View.VISIBLE
        binding.tvSummaryEmoji.text = if (passed) "🏆" else "💪"
        binding.tvSummaryTitle.text = if (passed) "Kerja Bagus!" else "Yuk Latihan Lagi!"
        binding.tvSummaryScore.text = "$correctCount dari ${questions.size} Benar ($accuracy%)"
        val xpLabel = if (isRetake) "Mode Latihan (XP sudah diklaim)" else "+$earnedXp XP"
        binding.tvSummaryXp.text = "⚡ $xpLabel · 🔥 Streak ${OppiPrefs.getStreak(this)} hari"
        binding.tvSummaryUnlock.text = when {
            isPeta && passed -> "✓ Topik $topicTitle selesai! Topik berikutnya di Peta Belajar kini telah terbuka."
            isPeta -> "Raih minimal 60% untuk menyelesaikan topik $topicTitle dan membuka topik berikutnya."
            passed -> "✓ Latihan modul $topicTitle selesai! Akurasimu sangat baik."
            else -> "Yuk baca ulang ringkasan materi lalu coba latihan sekali lagi!"
        }
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_TOPIC = "extra_topic"
        const val EXTRA_SUBJECT = "extra_subject"

        fun createIntent(context: Context, topic: String, subject: String): Intent {
            return Intent(context, QuizActivity::class.java).apply {
                putExtra(EXTRA_TOPIC, topic)
                putExtra(EXTRA_SUBJECT, subject)
            }
        }
    }
}
