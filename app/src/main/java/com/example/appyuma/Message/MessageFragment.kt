package com.example.appyuma.Message

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appyuma.Message.tutorial.TutorialMessageActivity
import com.example.appyuma.R
import com.example.appyuma.data.AppDatabase
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.data.api.OppiRetrofitClient
import com.example.appyuma.data.entity.ChatMessageEntity
import com.example.appyuma.databinding.FragmentMessageBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private val chatItems = mutableListOf<ChatMessageEntity>()
    private val leaderItems = mutableListOf<LeaderboardEntry>()
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var leaderboardAdapter: LeaderboardAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Studi Bareng"
            subtitle = null
            setDisplayHomeAsUpEnabled(false)
            setDisplayShowHomeEnabled(false)
        }

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.message_toolbar_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_tutorial -> {
                        startActivity(Intent(requireContext(), TutorialMessageActivity::class.java))
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        db = AppDatabase.getInstance(requireContext())

        chatAdapter = ChatAdapter(chatItems)
        binding.rvChat.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        binding.rvChat.adapter = chatAdapter

        leaderboardAdapter = LeaderboardAdapter(leaderItems)
        binding.rvLeaderboard.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLeaderboard.adapter = leaderboardAdapter

        binding.chipGroupStudi.setOnCheckedStateChangeListener { _, checkedIds ->
            val showChat = checkedIds.firstOrNull() != R.id.chipLeaderboard
            binding.layoutChat.visibility = if (showChat) View.VISIBLE else View.GONE
            binding.layoutLeaderboard.visibility = if (showChat) View.GONE else View.VISIBLE
            if (showChat) loadMessages() else loadLeaderboard()
        }

        binding.btnSendChat.setOnClickListener {
            sendMessage()
        }

        binding.btnInviteFriend.setOnClickListener {
            shareInvite()
        }

        updateChallengeCard()
        loadMessages()
    }

    override fun onResume() {
        super.onResume()
        updateChallengeCard()
        if (binding.layoutLeaderboard.visibility == View.VISIBLE) {
            loadLeaderboard()
        } else {
            loadMessages()
        }
    }

    private fun updateChallengeCard() {
        val streak = OppiPrefs.getStreak(requireContext())
        val progress = streak.coerceAtMost(5)
        binding.pbChallenge.progress = progress
        binding.tvChallengeSub.text = if (streak >= 5) {
            "✓ Tercapai! Lencana Konsisten 🏅 sudah terbuka ($streak hari streak)"
        } else {
            "Hadiah lencana Konsisten 🏅 · Progres $progress/5 hari"
        }
    }

    private fun shareInvite() {
        val ctx = requireContext()
        val name = OppiPrefs.getUsername(ctx)
        val xp = OppiPrefs.getXp(ctx)
        val streak = OppiPrefs.getStreak(ctx)
        val shareText = "Yuk belajar UTBK bareng aku di Oppi! 🚀\n" +
            "Aku ($name) sudah kumpulkan $xp XP dengan streak $streak hari 🔥.\n" +
            "Gabung grup Studi Bareng dan adu skor mingguan!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Ajak Studi Bareng di Oppi")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, "Ajak teman lewat..."))
    }

    private fun loadMessages() {
        val ctx = requireContext()
        val myName = OppiPrefs.getUsername(ctx)
        val offline = OppiPrefs.isOfflineMode(ctx)

        viewLifecycleOwner.lifecycleScope.launch {
            if (!offline) {
                try {
                    val remote = OppiRetrofitClient.service.getChatMessages(OppiRetrofitClient.API_KEY)
                    if (_binding == null) return@launch
                    binding.tvSyncStatus.text = "☁️ Terhubung Supabase · Diskusi langsung"
                    if (remote.isNotEmpty()) {
                        val mapped = remote.map {
                            ChatMessageEntity(
                                id = it.id.toInt(),
                                senderName = if (it.senderName.equals(myName, ignoreCase = true)) "$myName (Kamu)" else it.senderName,
                                messageText = it.messageText,
                                time = it.timeLabel,
                                isMine = it.senderName.equals(myName, ignoreCase = true)
                            )
                        }
                        chatItems.clear()
                        chatItems.addAll(mapped)
                        chatAdapter.notifyDataSetChanged()
                        binding.rvChat.scrollToPosition(chatItems.size - 1)
                        return@launch
                    }
                } catch (_: Exception) {
                    // Fallback otomatis ke Room lokal jika offline atau tabel cloud belum dibuat
                }
            }

            if (_binding == null) return@launch
            binding.tvSyncStatus.text = if (offline) {
                "📴 Mode Offline · Tersimpan lokal (Room)"
            } else {
                "💾 Mode Lokal (Room) · Siap sinkronisasi"
            }

            val dao = db.chatMessageDao()
            if (dao.count() == 0) {
                dao.insertAll(
                    listOf(
                        ChatMessageEntity(senderName = "Alya", messageText = "Udah coba latihan Persamaan Linear nomor 5?", time = "09:15", isMine = false),
                        ChatMessageEntity(senderName = "Budi", messageText = "Yuk Studi Bareng Fisika jam 7 malam!", time = "09:30", isMine = false),
                        ChatMessageEntity(senderName = "Citra", messageText = "Jangan lupa kuis harian biar streak terjaga ya!", time = "10:02", isMine = false),
                        ChatMessageEntity(senderName = "Dika", messageText = "Aku baru dapet +50 XP dari kuis Matematika!", time = "10:45", isMine = false)
                    )
                )
            }
            val all = dao.getAll()
            if (_binding == null) return@launch
            chatItems.clear()
            chatItems.addAll(all)
            chatAdapter.notifyDataSetChanged()
            if (chatItems.isNotEmpty()) {
                binding.rvChat.scrollToPosition(chatItems.size - 1)
            }
        }
    }

    private fun sendMessage() {
        val text = binding.etChatInput.text.toString().trim()
        if (text.isEmpty()) return
        val ctx = requireContext()
        val time = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        val myName = OppiPrefs.getUsername(ctx)
        val offline = OppiPrefs.isOfflineMode(ctx)
        binding.etChatInput.setText("")

        viewLifecycleOwner.lifecycleScope.launch {
            // Simpan selalu ke Room lokal agar tidak pernah hilang
            db.chatMessageDao().insert(
                ChatMessageEntity(
                    senderName = "$myName (Kamu)",
                    messageText = text,
                    time = time,
                    isMine = true
                )
            )

            // Kirim ke Supabase REST API jika online
            if (!offline) {
                try {
                    OppiRetrofitClient.service.postChatMessage(
                        OppiRetrofitClient.API_KEY,
                        mapOf(
                            "sender_name" to myName,
                            "message_text" to text,
                            "time_label" to time
                        )
                    )
                } catch (_: Exception) {
                    // Tetap aman di Room lokal
                }
            }
            if (_binding != null) loadMessages()
        }
    }

    private fun loadLeaderboard() {
        val ctx = requireContext()
        val myName = OppiPrefs.getUsername(ctx)
        val myXp = OppiPrefs.getXp(ctx)
        val myStreak = OppiPrefs.getStreak(ctx)
        val offline = OppiPrefs.isOfflineMode(ctx)

        viewLifecycleOwner.lifecycleScope.launch {
            if (!offline) {
                try {
                    OppiRetrofitClient.syncCurrentUserLeaderboard(ctx)
                    val remote = OppiRetrofitClient.service.getLeaderboard(OppiRetrofitClient.API_KEY)
                    if (_binding == null) return@launch
                    binding.tvSyncStatus.text = "☁️ Terhubung Supabase · Peringkat langsung"
                    if (remote.isNotEmpty()) {
                        val mapped = remote.map {
                            val isMe = it.username.equals(myName, ignoreCase = true)
                            LeaderboardEntry(
                                name = if (isMe) "${it.username} (Kamu)" else it.username,
                                xp = it.xp,
                                subtitle = "🔥 ${it.streak} hari streak",
                                isCurrentUser = isMe
                            )
                        }
                        leaderItems.clear()
                        leaderItems.addAll(mapped)
                        leaderboardAdapter.notifyDataSetChanged()
                        return@launch
                    }
                } catch (_: Exception) {
                    // Fallback otomatis ke leaderboard lokal
                }
            }

            if (_binding == null) return@launch
            binding.tvSyncStatus.text = if (offline) {
                "📴 Mode Offline · Peringkat lokal"
            } else {
                "💾 Peringkat lokal · Siap sinkronisasi"
            }

            val raw = listOf(
                LeaderboardEntry("Alya Putri", 260, "🔥 6 hari streak"),
                LeaderboardEntry("Budi Santoso", 210, "🔥 5 hari streak"),
                LeaderboardEntry("Citra Lestari", 180, "🔥 4 hari streak"),
                LeaderboardEntry("Dika Pratama", 140, "🔥 3 hari streak"),
                LeaderboardEntry("Eka Wijaya", 95, "🔥 2 hari streak"),
                LeaderboardEntry("Fajar Nugroho", 60, "🔥 1 hari streak"),
                LeaderboardEntry("$myName (Kamu)", myXp, "🔥 $myStreak hari streak", isCurrentUser = true)
            ).sortedByDescending { it.xp }

            leaderItems.clear()
            leaderItems.addAll(raw)
            leaderboardAdapter.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        binding.rvChat.adapter = null
        binding.rvLeaderboard.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
