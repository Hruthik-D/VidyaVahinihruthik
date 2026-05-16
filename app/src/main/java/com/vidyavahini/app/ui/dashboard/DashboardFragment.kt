package com.vidyavahini.app.ui.dashboard

import java.util.Locale
import android.os.Bundle
import android.os.Vibrator
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.database.ValueEventListener
import com.vidyavahini.app.R
import com.vidyavahini.app.data.model.Breakdown
import com.vidyavahini.app.data.model.Ping
import com.vidyavahini.app.data.model.Stop
import com.vidyavahini.app.data.repository.FirebaseRepository
import com.vidyavahini.app.data.repository.UserPrefsRepository
import com.vidyavahini.app.databinding.FragmentDashboardBinding
import com.vidyavahini.app.ui.ping.PingBottomSheet
import com.vidyavahini.app.util.EtaCalculator
import com.vidyavahini.app.util.TimeUtils

/**
 * Main dashboard showing:
 * - ETA card with estimated arrival time
 * - Route line visualization
 * - Last ping information
 * - Ping and Breakdown buttons
 * - Active breakdown alerts
 *
 * Listens for real-time updates from Firebase.
 */
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var userPrefs: UserPrefsRepository
    private val firebaseRepo = FirebaseRepository()

    private var pingListener: ValueEventListener? = null
    private var breakdownListener: ValueEventListener? = null
    private var currentStops: List<Stop> = emptyList()
    private var currentPings: List<Ping> = emptyList()
    private var previousPingCount = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPrefs = UserPrefsRepository(requireContext())

        setupUI()
        loadRouteData()
        listenForPings()
        listenForBreakdowns()
    }

    private fun setupUI() {
        binding.dashboardRouteName.text = userPrefs.getRouteName()

        // Ping button
        binding.btnPing.setOnClickListener {
            if (currentStops.isNotEmpty()) {
                val bottomSheet = PingBottomSheet(currentStops) { selectedStop ->
                    sendPing(selectedStop)
                }
                bottomSheet.show(childFragmentManager, "ping_sheet")
            }
        }

        // Breakdown button → navigate to breakdown tab
        binding.btnBreakdown.setOnClickListener {
            // Navigate to breakdown fragment via bottom nav
            val activity = requireActivity() as? com.vidyavahini.app.MainActivity
            activity?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
                R.id.bottom_navigation
            )?.selectedItemId = R.id.breakdownFragment
        }

        // Show "no data" state initially
        showNoDataState()
    }

    private fun loadRouteData() {
        val routeId = userPrefs.getRouteId()
        if (routeId.isEmpty()) return

        firebaseRepo.getRoute(routeId) { route ->
            if (!isAdded || route == null) return@getRoute
            currentStops = route.stops

            // Update route line with initial state (no bus position)
            updateRouteLine(-1)
        }
    }

    private fun listenForPings() {
        val routeId = userPrefs.getRouteId()
        if (routeId.isEmpty()) return

        pingListener = firebaseRepo.listenForPings(routeId) { pings ->
            if (!isAdded) return@listenForPings
            currentPings = pings

            // Check for new pings (vibrate to alert)
            if (pings.size > previousPingCount && previousPingCount > 0) {
                vibrateDevice()
            }
            previousPingCount = pings.size

            if (pings.isNotEmpty()) {
                val latestPing = pings.first()

                // Update ETA
                updateEta(latestPing, pings.size)

                // Update last ping info
                updateLastPingInfo(latestPing)

                // Update route line
                val busStopIndex = currentStops.indexOfFirst { it.id == latestPing.stopId }
                updateRouteLine(busStopIndex)

                // Update active riders
                val trackingCount = pings.map { it.userId }.distinct().size
                binding.dashboardActiveRiders.text = getString(R.string.dashboard_active_riders, trackingCount)
            } else {
                showNoDataState()
            }
        }
    }

    private fun listenForBreakdowns() {
        val routeId = userPrefs.getRouteId()
        if (routeId.isEmpty()) return

        breakdownListener = firebaseRepo.listenForBreakdowns(routeId) { breakdowns ->
            if (!isAdded) return@listenForBreakdowns

            val activeBreakdowns = breakdowns.filter { !it.resolved }
            if (activeBreakdowns.isNotEmpty()) {
                binding.breakdownAlertBanner.visibility = View.VISIBLE
                binding.breakdownAlertText.text =
                    "⚠️ ${activeBreakdowns.first().description} — Reported by ${activeBreakdowns.first().userName}"
            } else {
                binding.breakdownAlertBanner.visibility = View.GONE
            }
        }
    }

    private fun sendPing(stop: Stop) {
        val routeId = userPrefs.getRouteId()
        val ping = Ping(
            userId = userPrefs.getUserId(),
            userName = userPrefs.getUserName(),
            stopId = stop.id,
            stopName = stop.name,
            timestamp = System.currentTimeMillis(),
            type = Ping.TYPE_BUS_SPOTTED
        )

        firebaseRepo.sendPing(routeId, ping) { success ->
            if (!isAdded) return@sendPing
            if (success) {
                Toast.makeText(requireContext(), getString(R.string.ping_success), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), getString(R.string.error_generic), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateEta(latestPing: Ping, totalPings: Int) {
        val homeStopId = userPrefs.getHomeStopId()
        val result = EtaCalculator.calculateEta(currentStops, homeStopId, latestPing, totalPings)

        when (result.status) {
            EtaCalculator.EtaStatus.ARRIVING -> {
                binding.etaValue.text = result.etaMinutes.toString()
                binding.etaUnit.text = "min"
                binding.etaLabel.text = getString(R.string.dashboard_eta_prefix)
                binding.distanceValue.text = String.format(Locale.getDefault(), "📍 Bus is approx %.1f km away", result.distanceKm)
                binding.distanceValue.visibility = View.VISIBLE
            }
            EtaCalculator.EtaStatus.SAME_STOP -> {
                binding.etaValue.text = "NOW"
                binding.etaUnit.text = ""
                binding.etaLabel.text = "Bus is at your stop!"
                binding.distanceValue.visibility = View.GONE
            }
            EtaCalculator.EtaStatus.PASSED -> {
                binding.etaValue.text = "—"
                binding.etaUnit.text = ""
                binding.etaLabel.text = getString(R.string.dashboard_eta_passed)
                binding.distanceValue.visibility = View.GONE
            }
            EtaCalculator.EtaStatus.NO_DATA,
            EtaCalculator.EtaStatus.BEFORE_USER -> {
                showNoDataState()
            }
        }
    }

    private fun updateLastPingInfo(ping: Ping) {
        val timeAgo = TimeUtils.getTimeAgo(ping.timestamp)
        binding.lastPingText.text = "Bus seen at ${ping.stopName} by ${ping.userName} • $timeAgo"
    }

    private fun updateRouteLine(busStopIndex: Int) {
        val userStopIndex = currentStops.indexOfFirst { it.id == userPrefs.getHomeStopId() }
        binding.routeLineView.setRouteData(currentStops, busStopIndex, userStopIndex)
    }

    private fun showNoDataState() {
        binding.etaValue.text = "—"
        binding.etaUnit.text = ""
        binding.etaLabel.text = getString(R.string.dashboard_no_updates)
        binding.lastPingText.text = getString(R.string.dashboard_be_first)
    }

    @Suppress("DEPRECATION")
    private fun vibrateDevice() {
        try {
            val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            vibrator?.vibrate(200)
        } catch (_: Exception) {}
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Remove listeners
        val routeId = userPrefs.getRouteId()
        pingListener?.let { firebaseRepo.removePingListener(routeId, it) }
        breakdownListener?.let { firebaseRepo.removeBreakdownListener(routeId, it) }
        _binding = null
    }
}
