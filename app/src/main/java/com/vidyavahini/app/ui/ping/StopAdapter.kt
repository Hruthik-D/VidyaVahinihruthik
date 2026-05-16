package com.vidyavahini.app.ui.ping

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vidyavahini.app.R
import com.vidyavahini.app.data.model.Stop
import com.vidyavahini.app.databinding.ItemStopBinding

/**
 * Adapter for the stop selection list in the Ping bottom sheet.
 * Shows radio-style selection indicators.
 */
class StopAdapter(
    private val stops: List<Stop>,
    private val onStopClick: (Stop) -> Unit
) : RecyclerView.Adapter<StopAdapter.StopViewHolder>() {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StopViewHolder {
        val binding = ItemStopBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StopViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StopViewHolder, position: Int) {
        holder.bind(stops[position], position == selectedPosition)
    }

    override fun getItemCount() = stops.size

    inner class StopViewHolder(
        private val binding: ItemStopBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(stop: Stop, isSelected: Boolean) {
            binding.stopName.text = stop.name

            // Update radio indicator
            binding.stopRadio.setBackgroundResource(
                if (isSelected) R.drawable.bg_stop_radio_selected
                else R.drawable.bg_stop_radio
            )

            binding.root.setOnClickListener {
                val previousSelected = selectedPosition
                selectedPosition = adapterPosition
                notifyItemChanged(previousSelected)
                notifyItemChanged(selectedPosition)
                onStopClick(stop)
            }
        }
    }
}
