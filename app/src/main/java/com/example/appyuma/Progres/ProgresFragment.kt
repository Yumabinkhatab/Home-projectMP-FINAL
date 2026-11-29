package com.example.appyuma.Progres

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.appyuma.QuizActivity
import com.example.appyuma.R
import com.example.appyuma.data.OppiData
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.data.TopicItem
import com.example.appyuma.databinding.FragmentProgresBinding
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.LinearProgressIndicator

class ProgresFragment : Fragment() {

    private var _binding: FragmentProgresBinding? = null
    private val binding get() = _binding!!
    private var remedialTopic: TopicItem? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProgresBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Progres Belajar"
            subtitle = null
            setDisplayHomeAsUpEnabled(false)
            setDisplayShowHomeEnabled(false)
        }

        binding.btnStartRemedial.setOnClickListener {
            remedialTopic?.let {
                startActivity(QuizActivity.createIntent(requireContext(), it.title, it.subject))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }

    private fun refreshDashboard() {
        val ctx = requireContext()
        val xp = OppiPrefs.getXp(ctx)
        val streak = OppiPrefs.getStreak(ctx)
        binding.tvProgresSubtitle.text = "Mingguan · ⚡ $xp XP · 🔥 $streak Streak"

        renderWeeklyChart()
        renderSubjectMastery()
        renderBadges()

        val (text, topic) = OppiPrefs.getRemedialSuggestion(ctx)
        remedialTopic = topic
        binding.tvSaranText.text = text
    }

    private fun renderWeeklyChart() {
        val ctx = requireContext()
        val container = binding.layoutBarChart
        container.removeAllViews()

        val days = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
        val values = OppiPrefs.getWeeklyXp(ctx)
        val maxVal = maxOf(values.maxOrNull() ?: 50, 50)
        val todayIndex = OppiPrefs.getTodayDayIndex()
        val dp = resources.displayMetrics.density

        values.forEachIndexed { idx, value ->
            val col = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            }

            val tvVal = TextView(ctx).apply {
                text = value.toString()
                textSize = 10f
                setTextColor(ContextCompat.getColor(ctx, R.color.oppi_text_secondary))
                gravity = Gravity.CENTER
            }

            val barHeightPx = ((value.toFloat() / maxVal) * 95 * dp).toInt().coerceAtLeast((10 * dp).toInt())
            val bar = MaterialCardView(ctx).apply {
                radius = 8 * dp
                cardElevation = 0f
                strokeWidth = 0
                setCardBackgroundColor(
                    ContextCompat.getColor(
                        ctx,
                        if (idx == todayIndex) R.color.oppi_primary else R.color.oppi_lavender
                    )
                )
                layoutParams = LinearLayout.LayoutParams((22 * dp).toInt(), barHeightPx).apply {
                    topMargin = (4 * dp).toInt()
                    bottomMargin = (6 * dp).toInt()
                }
            }

            val tvDay = TextView(ctx).apply {
                text = days[idx]
                textSize = 11f
                setTextColor(
                    ContextCompat.getColor(
                        ctx,
                        if (idx == todayIndex) R.color.oppi_primary else R.color.oppi_text_secondary
                    )
                )
                gravity = Gravity.CENTER
            }

            col.addView(tvVal)
            col.addView(bar)
            col.addView(tvDay)
            container.addView(col)
        }
    }

    private fun renderSubjectMastery() {
        val ctx = requireContext()
        val container = binding.layoutMasteryList
        container.removeAllViews()
        val dp = resources.displayMetrics.density

        for (subject in OppiData.subjects) {
            val pct = OppiPrefs.getSubjectMastery(ctx, subject)
            val card = MaterialCardView(ctx).apply {
                radius = 18 * dp
                cardElevation = 0f
                setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.oppi_card))
                strokeWidth = (1 * dp).toInt()
                strokeColor = ContextCompat.getColor(ctx, R.color.oppi_border)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = (10 * dp).toInt()
                }
            }

            val inner = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setPadding((16 * dp).toInt(), (14 * dp).toInt(), (16 * dp).toInt(), (14 * dp).toInt())
            }

            val titleRow = TextView(ctx).apply {
                text = "$subject: $pct%"
                textSize = 14f
                setTextColor(ContextCompat.getColor(ctx, R.color.oppi_text_primary))
            }

            val bar = LinearProgressIndicator(ctx).apply {
                max = 100
                progress = pct
                trackCornerRadius = (4 * dp).toInt()
                trackThickness = (8 * dp).toInt()
                trackColor = ContextCompat.getColor(ctx, R.color.oppi_lavender_soft)
                setIndicatorColor(
                    ContextCompat.getColor(
                        ctx,
                        if (pct >= 60) R.color.oppi_primary else R.color.oppi_yellow
                    )
                )
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (8 * dp).toInt()
                }
            }

            inner.addView(titleRow)
            inner.addView(bar)
            card.addView(inner)
            container.addView(card)
        }
    }

    private fun renderBadges() {
        val ctx = requireContext()
        val container = binding.layoutProgresBadges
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
                alpha = if (badge.unlocked) 1f else 0.6f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = (8 * dp).toInt()
                }
            }

            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding((14 * dp).toInt(), (12 * dp).toInt(), (14 * dp).toInt(), (12 * dp).toInt())
            }

            val tvIcon = TextView(ctx).apply {
                text = badge.icon
                textSize = 22f
            }

            val col = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = (12 * dp).toInt()
                }
            }

            val tvTitle = TextView(ctx).apply {
                text = badge.title
                textSize = 14f
                setTextColor(ContextCompat.getColor(ctx, R.color.oppi_text_primary))
            }

            val tvDesc = TextView(ctx).apply {
                text = badge.desc
                textSize = 12f
                setTextColor(ContextCompat.getColor(ctx, R.color.oppi_text_secondary))
            }

            val tvStatus = TextView(ctx).apply {
                text = if (badge.unlocked) "✓ Terbuka" else "🔒"
                textSize = 12f
                setTextColor(
                    ContextCompat.getColor(
                        ctx,
                        if (badge.unlocked) R.color.oppi_green else R.color.oppi_gray
                    )
                )
            }

            col.addView(tvTitle)
            col.addView(tvDesc)
            row.addView(tvIcon)
            row.addView(col)
            row.addView(tvStatus)
            card.addView(row)
            container.addView(card)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
