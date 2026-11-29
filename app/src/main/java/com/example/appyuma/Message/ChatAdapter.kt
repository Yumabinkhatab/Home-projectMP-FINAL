package com.example.appyuma.Message

import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.appyuma.R
import com.example.appyuma.data.entity.ChatMessageEntity
import com.example.appyuma.databinding.ItemChatBinding

class ChatAdapter(
    private val items: List<ChatMessageEntity>
) : RecyclerView.Adapter<ChatAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemChatBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            tvChatSender.text = item.senderName
            tvChatText.text = item.messageText
            tvChatTime.text = item.time

            if (item.isMine) {
                chatRowRoot.gravity = Gravity.END
                cardChatBubble.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.oppi_primary))
                cardChatBubble.strokeWidth = 0
                tvChatSender.setTextColor(ContextCompat.getColor(ctx, R.color.oppi_cream))
                tvChatText.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                tvChatTime.setTextColor(ContextCompat.getColor(ctx, R.color.oppi_lavender))
            } else {
                chatRowRoot.gravity = Gravity.START
                cardChatBubble.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.oppi_card))
                cardChatBubble.strokeWidth = 2
                tvChatSender.setTextColor(ContextCompat.getColor(ctx, R.color.oppi_primary))
                tvChatText.setTextColor(ContextCompat.getColor(ctx, R.color.oppi_text_primary))
                tvChatTime.setTextColor(ContextCompat.getColor(ctx, R.color.oppi_gray))
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
