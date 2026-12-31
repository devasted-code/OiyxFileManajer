package com.oiyx.filemanager.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.oiyx.filemanager.R
import com.oiyx.filemanager.databinding.ItemFileBinding
import com.oiyx.filemanager.model.FileItem

class FileAdapter(
    private val onItemClick: (FileItem) -> Unit,
    private val onItemLongClick: (FileItem) -> Unit
) : ListAdapter<FileItem, FileAdapter.FileViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val binding = ItemFileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FileViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FileViewHolder(private val binding: ItemFileBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FileItem) {
            binding.tvName.text = item.name
            binding.tvInfo.text = item.info

            val iconRes = when {
                item.name == ".." -> android.R.drawable.ic_menu_revert
                item.isDirectory -> android.R.drawable.ic_menu_agenda
                item.name.endsWith(".apk", true) -> android.R.drawable.ic_menu_manage
                item.name.endsWith(".jpg", true) || item.name.endsWith(".png", true) ||
                        item.name.endsWith(".jpeg", true) || item.name.endsWith(".webp", true) ->
                    android.R.drawable.ic_menu_gallery
                item.name.endsWith(".mp3", true) || item.name.endsWith(".wav", true) ->
                    android.R.drawable.ic_lock_silent_mode_off
                item.name.endsWith(".mp4", true) || item.name.endsWith(".mkv", true) ->
                    android.R.drawable.ic_media_play
                item.name.endsWith(".txt", true) || item.name.endsWith(".log", true) ||
                        item.name.endsWith(".md", true) -> android.R.drawable.ic_menu_edit
                else -> android.R.drawable.ic_menu_save
            }
            binding.ivIcon.setImageResource(iconRes)

            binding.root.setOnClickListener { onItemClick(item) }
            binding.root.setOnLongClickListener {
                onItemLongClick(item)
                true
            }
            binding.ivMore.setOnClickListener { onItemLongClick(item) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<FileItem>() {
        override fun areItemsTheSame(old: FileItem, new: FileItem) = old.file.absolutePath == new.file.absolutePath
        override fun areContentsTheSame(old: FileItem, new: FileItem) = old == new
    }
}
