package com.vidyavahini.app.ui.profile

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.vidyavahini.app.R
import com.vidyavahini.app.data.model.User
import com.vidyavahini.app.data.repository.FirebaseRepository
import com.vidyavahini.app.data.repository.UserPrefsRepository
import com.vidyavahini.app.databinding.FragmentProfileBinding
import com.vidyavahini.app.util.TimeUtils

/**
 * Profile screen showing user info, route info, safe-reach button, and logout.
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var userPrefs: UserPrefsRepository
    private val firebaseRepo = FirebaseRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPrefs = UserPrefsRepository(requireContext())

        displayUserInfo()
        setupEditProfile()
        setupSafeReach()
        setupUtilityButtons()
        setupChangeRoute()
        setupLogout()
    }

    private fun setupUtilityButtons() {
        binding.btnShareApp.setOnClickListener {
            val shareIntent = androidx.core.app.ShareCompat.IntentBuilder(requireContext())
                .setType("text/plain")
                .setText(getString(R.string.share_message))
                .setSubject("Join Vidya-Vahini")
                .intent
            startActivity(android.content.Intent.createChooser(shareIntent, "Share via"))
        }

        binding.btnHelp.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.Theme_VidyaVahini)
                .setTitle("Help & Support")
                .setMessage("• How to track? The app uses crowdsourced data. When you see a bus, press the 'Bus Is Here' button.\n\n• ETA incorrect? ETA depends on other students reporting. Encourage your friends to ping too!\n\n• Safe Reach? This sends a notification to your emergency contact through Firebase.")
                .setPositiveButton("Got it", null)
                .show()
        }
    }

    private fun displayUserInfo() {
        binding.profileNameEdit.setText(userPrefs.getUserName())
        binding.profilePhone.text = "📞 ${userPrefs.getUserPhone()}"
        binding.profileEmergencyEdit.setText(userPrefs.getUserEmergency())
        binding.profileRoute.text = userPrefs.getRouteName()
        binding.profileStop.text = "📍 ${userPrefs.getHomeStopName()}"

        // Check if already sent safe reach today
        val todayKey = TimeUtils.getTodayKey()
        if (userPrefs.getSafeReachDate() == todayKey) {
            showSafeReachConfirmed()
        }
    }

    private fun setupEditProfile() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val newName = binding.profileNameEdit.text.toString().trim()
                val newEmergency = binding.profileEmergencyEdit.text.toString().trim()
                
                val hasChanged = newName != userPrefs.getUserName() || 
                                 newEmergency != userPrefs.getUserEmergency()
                
                binding.btnSaveProfile.visibility = if (hasChanged && newName.isNotEmpty() && newEmergency.isNotEmpty()) 
                                                    View.VISIBLE else View.GONE
            }
        }

        binding.profileNameEdit.addTextChangedListener(textWatcher)
        binding.profileEmergencyEdit.addTextChangedListener(textWatcher)

        binding.btnSaveProfile.setOnClickListener {
            val newName = binding.profileNameEdit.text.toString().trim()
            val newEmergency = binding.profileEmergencyEdit.text.toString().trim()

            // Update local
            userPrefs.saveUser(
                userPrefs.getUserId(),
                newName,
                userPrefs.getUserPhone(),
                newEmergency
            )

            // Update Firebase
            val updatedUser = User(
                id = userPrefs.getUserId(),
                name = newName,
                phone = userPrefs.getUserPhone(),
                emergencyContact = newEmergency,
                routeId = userPrefs.getRouteId(),
                homeStopId = userPrefs.getHomeStopId()
            )
            firebaseRepo.registerUser(updatedUser) { success ->
                if (!isAdded) return@registerUser
                if (success) {
                    Toast.makeText(requireContext(), getString(R.string.profile_info_updated), Toast.LENGTH_SHORT).show()
                }
            }

            binding.btnSaveProfile.visibility = View.GONE
            binding.profileNameEdit.clearFocus()
            binding.profileEmergencyEdit.clearFocus()
        }
    }

    private fun setupSafeReach() {
        binding.btnSafeReach.setOnClickListener {
            val todayKey = TimeUtils.getTodayKey()

            // Check if already sent today
            if (userPrefs.getSafeReachDate() == todayKey) {
                Toast.makeText(requireContext(), getString(R.string.safe_reach_already), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Send safe reach
            firebaseRepo.sendSafeReach(
                userPrefs.getUserId(),
                userPrefs.getRouteId()
            ) { success ->
                if (!isAdded) return@sendSafeReach

                if (success) {
                    userPrefs.saveSafeReachDate(todayKey)
                    showSafeReachConfirmed()
                    Toast.makeText(requireContext(), getString(R.string.safe_reach_success), Toast.LENGTH_LONG).show()
                } else {
                    // Still save locally
                    userPrefs.saveSafeReachDate(todayKey)
                    showSafeReachConfirmed()
                    Toast.makeText(requireContext(), "Saved! Will sync when connected.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showSafeReachConfirmed() {
        binding.btnSafeReach.isEnabled = false
        binding.btnSafeReach.text = "✅ Reached Safely Today"
        binding.safeReachStatus.visibility = View.VISIBLE
        binding.safeReachText.text = "Safe reach confirmed for today"
    }

    private fun setupChangeRoute() {
        binding.btnChangeRoute.setOnClickListener {
            // Decrement active users on current route
            val currentRouteId = userPrefs.getRouteId()
            if (currentRouteId.isNotEmpty()) {
                firebaseRepo.decrementActiveUsers(currentRouteId)
            }

            // Clear route selection
            userPrefs.saveRoute("", "", "", "")

            // Navigate to route selection
            try {
                findNavController().navigate(R.id.routeSelectionFragment)
            } catch (_: Exception) {}
        }
    }

    private fun setupLogout() {
        binding.btnLogout.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.Theme_VidyaVahini)
                .setTitle("Reset Profile")
                .setMessage("This will clear all your data. You'll need to register again. Are you sure?")
                .setPositiveButton("Reset") { _, _ ->
                    // Decrement active users
                    val currentRouteId = userPrefs.getRouteId()
                    if (currentRouteId.isNotEmpty()) {
                        firebaseRepo.decrementActiveUsers(currentRouteId)
                    }

                    // Clear all data
                    userPrefs.clearAll()

                    // Navigate to splash
                    try {
                        findNavController().navigate(R.id.splashFragment)
                    } catch (_: Exception) {}
                }
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
