package com.example.portfolio

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.portfolio.databinding.FileItemBinding

class FileAdapter(
    private val files: List<Attachment>,
    private val onOpen: (Attachment) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<FileAdapter.FileHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileHolder {
        val binding = FileItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FileHolder(binding)
    }

    override fun onBindViewHolder(holder: FileHolder, position: Int) {
        holder.bind(files[position], onOpen, onDelete)
    }

    override fun getItemCount(): Int = files.size

    class FileHolder(private val binding: FileItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(file: Attachment, onOpen: (Attachment) -> Unit, onDelete: (Int) -> Unit) {
            binding.tvFileName.text = "${file.type}: ${file.name}"

            binding.tvFileName.setOnClickListener { onOpen(file) }

            binding.tvFileDelete.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) onDelete(pos)
            }
        }
    }
}