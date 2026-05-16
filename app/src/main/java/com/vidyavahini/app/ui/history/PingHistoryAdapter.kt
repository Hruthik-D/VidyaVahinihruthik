package com.vidyavahini.app.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vidyavahini.app.data.model.Ping
import com.vidyavahini.app.databinding.ItemPingHistoryBinding
import com.vidyavahini.app.util.TimeUtils

/**
 * Adapter for the ping history timeline list.
 */
class PingHistoryAdapter : ListAdapter<Ping, PingHistoryAdapter.PingViewHolder>(PingDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PingViewHolder {
        val binding = ItemPingHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PingViewHolder(
        private val binding: ItemPingHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(ping: Ping) {
            binding.pingDescription.text = "${ping.userName} spotted bus at ${ping.stopName}"
            binding.pingTime.text = TimeUtils.formatTime(ping.timestamp) + " • " + TimeUtils.getTimeAgo(ping.timestamp)

            when (ping.type) {
                Ping.TYPE_BUS_SPOTTED -> {
                    binding.pingTypeBadge.text = "🚌 Spotted"
                }
                Ping.TYPE_BREAKDOWN -> {
                    binding.pingTypeBadge.text = "⚠️ Alert"
                }
            }
        }
    }

    class PingDiffCallback : DiffUtil.ItemCallback<Ping>() {
        override fun areItemsTheSame(oldItem: Ping, newItem: Ping) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Ping, newItem: Ping) = oldItem == newItem
    }
}
