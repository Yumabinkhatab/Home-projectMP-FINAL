package com.example.appyuma.More

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appyuma.R
import com.example.appyuma.data.OppiPrefs
import com.example.appyuma.databinding.ItemModulBinding

class ModulAdapter(
    private val modulList: MutableList<ModulModel>,
    private val onItemClick: (ModulModel) -> Unit,
    private val onToggleSave: (ModulModel) -> Unit
) : RecyclerView.Adapter<ModulAdapter.ModulViewHolder>() {

    inner class ModulViewHolder(val binding: ItemModulBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ModulViewHolder {
        val binding = ItemModulBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ModulViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ModulViewHolder, position: Int) {
        val item = modulList[position]
        val ctx = holder.itemView.context
        val isSaved = OppiPrefs.isModuleSaved(ctx, item.name)
        with(holder.binding) {
            tvModulName.text = item.name
            tvModulInfo.text = if (isSaved) "${item.info} · Offline" else item.info
            btnBookmark.setImageResource(
                if (isSaved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark
            )
            Glide.with(ctx)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_book)
                .error(R.drawable.ic_book)
                .into(imgModul)
            root.setOnClickListener { onItemClick(item) }
            btnBookmark.setOnClickListener { onToggleSave(item) }
        }
    }

    override fun getItemCount(): Int = modulList.size
}
