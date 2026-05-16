package com.vidyavahini.app.ui.breakdown

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.ValueEventListener
import com.vidyavahini.app.R
import com.vidyavahini.app.data.model.Breakdown
import com.vidyavahini.app.data.repository.FirebaseRepository
import com.vidyavahini.app.data.repository.UserPrefsRepository
import com.vidyavahini.app.databinding.FragmentBreakdownBinding

/**
 * Breakdown/alerts screen.
 * Allows reporting issues and viewing active alerts.
 * Listens for real-time breakdown updates.
 */
class BreakdownFragment : Fragment() {

    private var _binding: FragmentBreakdownBinding? = null
    private val binding get() = _binding!!
    private lateinit var userPrefs: UserPrefsRepository
    private val firebaseRepo = FirebaseRepository()
    private lateinit var adapter: BreakdownAdapter
    private var breakdownListener: ValueEventListener? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBreakdownBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPrefs = UserPrefsRepository(requireContext())

        setupRecyclerView()
        setupSubmitButton()
        listenForBreakdowns()
    }

    private fun setupRecyclerView() {
        adapter = BreakdownAdapter { breakdown ->
            // Resolve breakdown
            firebaseRepo.resolveBreakdown(userPrefs.getRouteId(), breakdown.id)
            Toast.makeText(requireContext(), "Marked as resolved ✅", Toast.LENGTH_SHORT).show()
        }
        binding.breakdownsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.breakdownsRecycler.adapter = adapter
    }

    private fun setupSubmitButton() {
        binding.btnSubmitBreakdown.setOnClickListener {
            val description = binding.inputBreakdown.text?.toString()?.trim() ?: ""

            if (description.isEmpty()) {
                binding.inputBreakdownLayout.error = "Please describe the issue"
                return@setOnClickListener
            }

            binding.inputBreakdownLayout.error = null

            val breakdown = Breakdown(
                userId = userPrefs.getUserId(),
                userName = userPrefs.getUserName(),
                description = description,
                timestamp = System.currentTimeMillis()
            )

            firebaseRepo.reportBreakdown(userPrefs.getRouteId(), breakdown) { success ->
                if (!isAdded) return@reportBreakdown
                if (success) {
                    Toast.makeText(requireContext(), getString(R.string.breakdown_success), Toast.LENGTH_LONG).show()
                    binding.inputBreakdown.text?.clear()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun listenForBreakdowns() {
        val routeId = userPrefs.getRouteId()
        if (routeId.isEmpty()) return

        breakdownListener = firebaseRepo.listenForBreakdowns(routeId) { breakdowns ->
            if (!isAdded) return@listenForBreakdowns

            val activeBreakdowns = breakdowns.filter { !it.resolved }

            if (activeBreakdowns.isEmpty()) {
                binding.noAlertsText.visibility = View.VISIBLE
                binding.breakdownsRecycler.visibility = View.GONE
            } else {
                binding.noAlertsText.visibility = View.GONE
                binding.breakdownsRecycler.visibility = View.VISIBLE
                adapter.submitList(activeBreakdowns)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        val routeId = userPrefs.getRouteId()
        breakdownListener?.let { firebaseRepo.removeBreakdownListener(routeId, it) }
        _binding = null
    }
}
