package com.example.appyuma.Home

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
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
import com.google.android.material.card.MaterialCardView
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

        binding.cvTips.setOnClickListener {
            remedialTopic?.let { openTopicDetail(it) }
        }

        binding.btnOpenSnpmb.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        binding.cvSnpmbPortal.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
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
        binding.tvTargetValue.text = "$dailyDone dari $dailyTarget Pelajaran"
        binding.pbTarget.progress = ((dailyDone * 100) / dailyTarget).coerceAtMost(100)

        val next = OppiPrefs.getNextActiveTopic(ctx)
        activeTopic = next
        val mastery = OppiPrefs.getSubjectMastery(ctx, next.subject)
        binding.tvActiveTopicIcon.text = next.icon
        binding.tvProjectTitle.text = next.title
        binding.tvProjectDesc.text = "${next.subject} · 5 menit · Penguasaan $mastery%"
        binding.pbLesson.progress = mastery

        val (suggestionText, suggestedTopic) = OppiPrefs.getRemedialSuggestion(ctx)
        remedialTopic = suggestedTopic
        binding.tvTips.text = "$suggestionText (ketuk untuk mulai)"

        renderBadges()
    }

    private fun renderBadges() {
        val ctx = requireContext()
        val container = binding.layoutBadgesRow
        container.removeAllViews()
        val dp = resources.displayMetrics.density

        for (badge in OppiPrefs.getBadges(ctx)) {
            val card = MaterialCardView(ctx).apply {
                radius = 16 * dp
                cardElevation = 0f
                setCardBackgroundColor(
                    ContextCompat.getColor(
                        ctx,
                        if (badge.unlocked) R.color.oppi_mint else R.color.oppi_card
                    )
                )
                strokeWidth = (1 * dp).toInt()
                strokeColor = ContextCompat.getColor(
                    ctx,
                    if (badge.unlocked) R.color.oppi_green else R.color.oppi_border
                )
                alpha = if (badge.unlocked) 1f else 0.55f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = (10 * dp).toInt()
                }
            }

            val tv = TextView(ctx).apply {
                text = "${badge.icon} ${badge.title}"
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(ctx, R.color.oppi_text_primary))
                setPadding((12 * dp).toInt(), (8 * dp).toInt(), (12 * dp).toInt(), (8 * dp).toInt())
            }
            card.addView(tv)
            container.addView(card)
        }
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
