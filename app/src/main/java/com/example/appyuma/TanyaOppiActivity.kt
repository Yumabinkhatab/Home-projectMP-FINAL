package com.example.appyuma

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appyuma.Message.ChatAdapter
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.data.OppiTutorEngine
import com.example.appyuma.data.TutorReply
import com.example.appyuma.data.entity.ChatMessageEntity
import com.example.appyuma.databinding.ActivityTanyaOppiBinding
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TanyaOppiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTanyaOppiBinding
    private val messages = mutableListOf<ChatMessageEntity>()
    private lateinit var adapter: ChatAdapter
    private var lastReply: TutorReply? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityTanyaOppiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Tanya Oppi 💬"
            subtitle = "Tutor AI · selalu siap bantu langkah demi langkah"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        adapter = ChatAdapter(messages)
        binding.rvTutorChat.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.rvTutorChat.adapter = adapter

        setupQuickPrompts()
        addOppiWelcome()

        binding.btnSendTutor.setOnClickListener {
            val text = binding.etTutorInput.text.toString().trim()
            if (text.isNotEmpty()) {
                binding.etTutorInput.setText("")
                askOppi(text)
            }
        }

        binding.btnTryPractice.setOnClickListener {
            val r = lastReply ?: return@setOnClickListener
            startActivity(QuizActivity.createIntent(this, r.relatedTopic, r.relatedSubject))
        }

        binding.btnExplainAgain.setOnClickListener {
            val r = lastReply ?: return@setOnClickListener
            appendMessage(
                sender = "${OppiPrefs.getUsername(this)} (Kamu)",
                text = "Jelaskan lagi lebih sederhana dong!",
                isMine = true
            )
            appendMessage(
                sender = "Oppi Tutor 💡",
                text = r.simplerExplanation,
                isMine = false
            )
        }
    }

    private fun setupQuickPrompts() {
        for (prompt in OppiTutorEngine.quickPrompts) {
            val chip = Chip(this).apply {
                text = prompt
                isCheckable = false
                setChipBackgroundColorResource(R.color.oppi_lavender)
                setTextColor(ContextCompat.getColor(this@TanyaOppiActivity, R.color.oppi_primary))
                chipStrokeWidth = 0f
                setOnClickListener { askOppi(prompt) }
            }
            binding.chipGroupPrompts.addView(chip)
        }
    }

    private fun addOppiWelcome() {
        val name = OppiPrefs.getUsername(this)
        appendMessage(
            sender = "Oppi Tutor 💡",
            text = "Halo $name! Bingung soal Matematika, Literasi, Sains, atau UTBK? Ketik pertanyaanmu (misal '3x - 5 = 10') atau pilih topik cepat di atas ya!",
            isMine = false
        )
    }

    private fun askOppi(question: String) {
        appendMessage(
            sender = "${OppiPrefs.getUsername(this)} (Kamu)",
            text = question,
            isMine = true
        )

        val reply = OppiTutorEngine.reply(question)
        lastReply = reply
        appendMessage(
            sender = "Oppi Tutor 💡",
            text = reply.answer,
            isMine = false
        )
        binding.layoutTutorActions.visibility = View.VISIBLE
    }

    private fun appendMessage(sender: String, text: String, isMine: Boolean) {
        val time = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        messages.add(
            ChatMessageEntity(
                senderName = sender,
                messageText = text,
                time = time,
                isMine = isMine
            )
        )
        adapter.notifyItemInserted(messages.size - 1)
        binding.rvTutorChat.scrollToPosition(messages.size - 1)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
