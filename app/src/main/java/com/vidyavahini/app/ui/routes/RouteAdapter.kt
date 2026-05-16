package com.vidyavahini.app.ui.routes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vidyavahini.app.data.model.Route
import com.vidyavahini.app.databinding.ItemRouteBinding

/**
 * RecyclerView adapter for displaying route cards.
 */
class RouteAdapter(
    private val onRouteClick: (Route) -> Unit
) : ListAdapter<Route, RouteAdapter.RouteViewHolder>(RouteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteViewHolder {
        val binding = ItemRouteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RouteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RouteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RouteViewHolder(
        private val binding: ItemRouteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(route: Route) {
            binding.routeName.text = route.name
            binding.routeStops.text = "${route.stops.size} stops"
            binding.routeDistance.text = "${route.totalDistance} km"
            binding.routeActiveUsers.text = "${route.activeUsers} active"

            binding.root.setOnClickListener {
                onRouteClick(route)
            }
        }
    }

    class RouteDiffCallback : DiffUtil.ItemCallback<Route>() {
        override fun areItemsTheSame(oldItem: Route, newItem: Route) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Route, newItem: Route) = oldItem == newItem
    }
}
