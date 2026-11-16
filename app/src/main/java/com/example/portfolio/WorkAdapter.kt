package com.example.portfolio

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.portfolio.databinding.WorkItemBinding

class WorkAdapter(private val workList: List<StudentWork>, val listener: Listener): RecyclerView.Adapter<WorkAdapter.WorkHolder>() {
    // надувает разметку, незаполненные объекты просто хранятся в памяти
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WorkHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.work_item, parent, false)
        return WorkHolder(view)
    }

    override fun onBindViewHolder(
        holder: WorkHolder,
        position: Int
    ) {
        holder.bind(workList[position], listener)
    }

    override fun getItemCount(): Int {
        return workList.size
    }

    class WorkHolder(item: View): RecyclerView.ViewHolder(item) {
        val binding = WorkItemBinding.bind(item)

        fun bind(work: StudentWork, listener: Listener){
            binding.tvTitle.text = work.title
            binding.tvType.text = work.type.displayName

            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onClick(pos)
                }
            }

            itemView.setOnLongClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onLongClick(pos, itemView)
                }
                true
            }
        }
    }

    interface Listener{
        fun onClick(position: Int)
        fun onLongClick(position: Int, view: View)
    }
}