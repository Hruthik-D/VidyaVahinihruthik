package com.vidyavahini.app.ui.routes

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.vidyavahini.app.R
import com.vidyavahini.app.data.model.Route
import com.vidyavahini.app.data.repository.FirebaseRepository
import com.vidyavahini.app.data.repository.UserPrefsRepository
import com.vidyavahini.app.databinding.FragmentRouteSelectionBinding

/**
 * Route selection screen.
 * Shows all available routes with search/filter.
 * When a route is selected, user picks their home stop from a dialog.
 */
class RouteSelectionFragment : Fragment() {

    private var _binding: FragmentRouteSelectionBinding? = null
    private val binding get() = _binding!!
    private lateinit var userPrefs: UserPrefsRepository
    private val firebaseRepo = FirebaseRepository()
    private lateinit var adapter: RouteAdapter
    private var allRoutes = listOf<Route>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRouteSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPrefs = UserPrefsRepository(requireContext())

        setupRecyclerView()
        setupSearch()
        loadRoutes()
    }

    private fun setupRecyclerView() {
        adapter = RouteAdapter { route ->
            onRouteSelected(route)
        }
        binding.routesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.routesRecycler.adapter = adapter
    }

    private fun setupSearch() {
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.lowercase() ?: ""
                val filtered = allRoutes.filter {
                    it.name.lowercase().contains(query)
                }
                adapter.submitList(filtered)
            }
        })
    }

    private fun loadRoutes() {
        firebaseRepo.getRoutes { routes ->
            if (!isAdded) return@getRoutes
            allRoutes = routes
            adapter.submitList(routes)
        }
    }

    private fun onRouteSelected(route: Route) {
        // Show a dialog to pick home stop
        val stopNames = route.stops.map { it.name }.toTypedArray()
        val stopIds = route.stops.map { it.id }

        androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.Theme_VidyaVahini)
            .setTitle("Select Your Stop")
            .setItems(stopNames) { _, which ->
                val selectedStop = route.stops[which]

                // Save locally
                userPrefs.saveRoute(
                    routeId = route.id,
                    routeName = route.name,
                    homeStopId = selectedStop.id,
                    homeStopName = selectedStop.name
                )

                // Update Firebase
                firebaseRepo.updateUserRoute(
                    userPrefs.getUserId(),
                    route.id,
                    selectedStop.id
                )
                firebaseRepo.incrementActiveUsers(route.id)

                context?.let {
                    Toast.makeText(
                        it,
                        "Route selected: ${route.name}\nYour stop: ${selectedStop.name}",
                        Toast.LENGTH_LONG
                    ).show()
                }

                // Navigate to dashboard
                try {
                    findNavController().navigate(R.id.action_routes_to_dashboard)
                } catch (_: Exception) {}
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
