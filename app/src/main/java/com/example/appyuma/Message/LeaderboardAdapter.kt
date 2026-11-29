package com.example.appyuma.Message

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.appyuma.R
import com.example.appyuma.databinding.ItemLeaderboardBinding

data class LeaderboardEntry(
    val name: String,
    val xp: Int,
    val subtitle: String,
    val isCurrentUser: Boolean = false
)

class LeaderboardAdapter(
    private val items: List<LeaderboardEntry>
) : RecyclerView.Adapter<LeaderboardAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemLeaderboardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLeaderboardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        val rank = when (position) {
            0 -> "🥇"
            1 -> "🥈"
            2 -> "🥉"
            else -> "#${position + 1}"
        }
        with(holder.binding) {
            tvRankBadge.text = rank
            tvLeaderName.text = item.name
            tvLeaderSub.text = item.subtitle
            tvLeaderXp.text = "⚡ ${item.xp} XP"
            if (item.isCurrentUser) {
                cardRankRow.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.oppi_lavender))
                cardRankRow.strokeColor = ContextCompat.getColor(ctx, R.color.oppi_primary)
            } else {
                cardRankRow.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.oppi_card))
                cardRankRow.strokeColor = ContextCompat.getColor(ctx, R.color.oppi_border)
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
