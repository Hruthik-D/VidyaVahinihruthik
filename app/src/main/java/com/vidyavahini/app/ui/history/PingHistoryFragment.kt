package com.vidyavahini.app.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.ValueEventListener
import com.vidyavahini.app.data.model.Ping
import com.vidyavahini.app.data.repository.FirebaseRepository
import com.vidyavahini.app.data.repository.UserPrefsRepository
import com.vidyavahini.app.databinding.FragmentPingHistoryBinding

/**
 * Displays today's ping history as a timeline.
 * Shows who pinged, which stop, and when.
 * Listens for real-time updates.
 */
class PingHistoryFragment : Fragment() {

    private var _binding: FragmentPingHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var userPrefs: UserPrefsRepository
    private val firebaseRepo = FirebaseRepository()
    private lateinit var adapter: PingHistoryAdapter
    private var pingListener: ValueEventListener? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPingHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPrefs = UserPrefsRepository(requireContext())

        setupRecyclerView()
        listenForPings()
    }

    private fun setupRecyclerView() {
        adapter = PingHistoryAdapter()
        binding.historyRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.historyRecycler.adapter = adapter
    }

    private fun listenForPings() {
        val routeId = userPrefs.getRouteId()
        if (routeId.isEmpty()) return

        pingListener = firebaseRepo.listenForPings(routeId) { pings ->
            if (!isAdded) return@listenForPings

            if (pings.isEmpty()) {
                binding.historyEmpty.visibility = View.VISIBLE
                binding.historyRecycler.visibility = View.GONE
            } else {
                binding.historyEmpty.visibility = View.GONE
                binding.historyRecycler.visibility = View.VISIBLE
                adapter.submitList(pings)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        val routeId = userPrefs.getRouteId()
        pingListener?.let { firebaseRepo.removePingListener(routeId, it) }
        _binding = null
    }
}
