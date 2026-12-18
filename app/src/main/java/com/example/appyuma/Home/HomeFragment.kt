package com.example.appyuma.Home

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
import com.example.appyuma.DetailActivity
import com.example.appyuma.Message.tutorial.TutorialMessageActivity
import com.example.appyuma.ProfileActivity
import com.example.appyuma.QuizActivity
import com.example.appyuma.R
import com.example.appyuma.TanyaOppiActivity
import com.example.appyuma.WebViewActivity
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.data.TopicItem
import com.example.appyuma.databinding.FragmentHomeBinding
import java.util.Calendar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var activeTopic: TopicItem? = null
    private var remedialTopic: TopicItem? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Beranda"
            subtitle = null
            setDisplayHomeAsUpEnabled(false)
            setDisplayShowHomeEnabled(false)
        }

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.home_toolbar_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_profile_home -> {
                        startActivity(Intent(requireContext(), ProfileActivity::class.java))
                        true
                    }
                    R.id.action_tutorial_home -> {
                        startActivity(Intent(requireContext(), TutorialMessageActivity::class.java))
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        binding.layoutGreeting.setOnClickListener {
            startActivity(Intent(requireContext(), ProfileActivity::class.java))
        }

        binding.btnViewDetail.setOnClickListener {
            activeTopic?.let { openTopicDetail(it) }
        }

        binding.cvProjectCard.setOnClickListener {
            activeTopic?.let { openTopicDetail(it) }
        }

        binding.btnQuickQuiz.setOnClickListener {
            activeTopic?.let {
                startActivity(QuizActivity.createIntent(requireContext(), it.title, it.subject))
            }
        }

        binding.cvTanyaOppi.setOnClickListener {
            startActivity(Intent(requireContext(), TanyaOppiActivity::class.java))
        }

        binding.cvSnpmbPortal.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        binding.cvTips.setOnClickListener {
            remedialTopic?.let { openTopicDetail(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshHome()
    }

    private fun refreshHome() {
        val ctx = requireContext()
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 4..10 -> "Selamat pagi"
            in 11..14 -> "Selamat siang"
            in 15..18 -> "Selamat sore"
            else -> "Selamat malam"
        }

        binding.tvGreetingSub.text = greeting
        binding.tvWelcomeUser.text = "Halo, ${OppiPrefs.getUsername(ctx)}"
        binding.tvXpBadge.text = "⚡ ${OppiPrefs.getXp(ctx)} XP"
        binding.tvStreak.text = "🔥 ${OppiPrefs.getStreak(ctx)}"

        val dailyDone = OppiPrefs.getDailyDone(ctx)
        val dailyTarget = OppiPrefs.DAILY_TARGET
        val dailyPct = ((dailyDone * 100) / dailyTarget).coerceAtMost(100)
        binding.tvTargetValue.text = "$dailyDone dari $dailyTarget Pelajaran"
        binding.tvTargetPercent.text = "$dailyPct%"
        binding.pbTarget.progress = dailyPct

        val next = OppiPrefs.getNextActiveTopic(ctx)
        activeTopic = next
        val mastery = OppiPrefs.getSubjectMastery(ctx, next.subject)
        binding.tvActiveTopicIcon.text = next.icon
        binding.tvProjectTitle.text = next.title
        binding.tvProjectDesc.text = "${next.subject} · 5 menit · Penguasaan $mastery%"
        binding.pbLesson.progress = mastery

        val (suggestionText, suggestedTopic) = OppiPrefs.getRemedialSuggestion(ctx)
        remedialTopic = suggestedTopic
        binding.tvTips.text = "Saran Oppi: $suggestionText"
    }

    private fun openTopicDetail(topic: TopicItem) {
        val intent = DetailActivity.createIntent(
            context = requireContext(),
            title = topic.title,
            subtitle = "${topic.subject} · Micro-lesson 5 menit",
            category = "${topic.subject} · Aktif",
            description = topic.desc,
            points = "Poin Penting Materi:\n" + topic.steps.joinToString("\n") { "• $it" },
            isLesson = true,
            subject = topic.subject
        )
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
