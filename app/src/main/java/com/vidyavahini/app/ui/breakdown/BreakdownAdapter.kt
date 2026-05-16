package com.vidyavahini.app.ui.breakdown

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vidyavahini.app.data.model.Breakdown
import com.vidyavahini.app.databinding.ItemBreakdownBinding
import com.vidyavahini.app.util.TimeUtils

/**
 * Adapter for active breakdown alerts list.
 */
class BreakdownAdapter(
    private val onResolveClick: (Breakdown) -> Unit
) : ListAdapter<Breakdown, BreakdownAdapter.BreakdownViewHolder>(BreakdownDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BreakdownViewHolder {
        val binding = ItemBreakdownBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BreakdownViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BreakdownViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BreakdownViewHolder(
        private val binding: ItemBreakdownBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(breakdown: Breakdown) {
            binding.breakdownDesc.text = breakdown.description
            binding.breakdownReporter.text = "Reported by ${breakdown.userName} • ${TimeUtils.getTimeAgo(breakdown.timestamp)}"

            binding.btnResolve.setOnClickListener {
                onResolveClick(breakdown)
            }
        }
    }

    class BreakdownDiffCallback : DiffUtil.ItemCallback<Breakdown>() {
        override fun areItemsTheSame(oldItem: Breakdown, newItem: Breakdown) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Breakdown, newItem: Breakdown) = oldItem == newItem
    }
}
