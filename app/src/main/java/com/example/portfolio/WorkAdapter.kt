package com.example.portfolio

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.portfolio.databinding.WorkItemBinding

class WorkAdapter: RecyclerView.Adapter<WorkAdapter.WorkHolder>() {
    val plantList = ArrayList<StudentWork>()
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
        holder.bind(plantList[position])
    }

    override fun getItemCount(): Int {
        return plantList.size
    }

    class WorkHolder(item: View): RecyclerView.ViewHolder(item) {
        val binding = WorkItemBinding.bind(item)
        fun bind(work: StudentWork) = with(binding){
            binding.tvTitle.text = work.title
            binding.tvType.text = work.type.displayName
        }
    }

    fun addPlant(work: StudentWork){
        plantList.add(work)
        notifyDataSetChanged()
    }
}