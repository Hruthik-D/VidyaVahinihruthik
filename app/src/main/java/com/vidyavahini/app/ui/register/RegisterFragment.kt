package com.vidyavahini.app.ui.register

import android.os.Bundle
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
import com.vidyavahini.app.databinding.FragmentRegisterBinding
import java.util.*

/**
 * Registration screen for new users.
 * Collects name, phone, and emergency contact.
 * Saves to both local SharedPreferences and Firebase.
 */
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var userPrefs: UserPrefsRepository
    private val firebaseRepo = FirebaseRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPrefs = UserPrefsRepository(requireContext())

        binding.btnGetStarted.setOnClickListener {
            attemptRegistration()
        }
    }

    private fun attemptRegistration() {
        val name = binding.inputName.text?.toString()?.trim() ?: ""
        val phone = binding.inputPhone.text?.toString()?.trim() ?: ""
        val emergency = binding.inputEmergency.text?.toString()?.trim() ?: ""

        // Validate
        var hasError = false

        if (name.isEmpty()) {
            binding.inputNameLayout.error = getString(R.string.error_name_required)
            hasError = true
        } else {
            binding.inputNameLayout.error = null
        }

        if (phone.isEmpty()) {
            binding.inputPhoneLayout.error = getString(R.string.error_phone_required)
            hasError = true
        } else if (phone.length != 10) {
            binding.inputPhoneLayout.error = getString(R.string.error_phone_invalid)
            hasError = true
        } else {
            binding.inputPhoneLayout.error = null
        }

        if (emergency.isEmpty()) {
            binding.inputEmergencyLayout.error = getString(R.string.error_emergency_required)
            hasError = true
        } else {
            binding.inputEmergencyLayout.error = null
        }

        if (hasError) return

        // Generate unique user ID
        val userId = "user_${UUID.randomUUID().toString().substring(0, 8)}"

        // Save locally
        userPrefs.saveUser(userId, name, phone, emergency)

        // Save to Firebase
        val user = User(
            id = userId,
            name = name,
            phone = phone,
            emergencyContact = emergency
        )
        firebaseRepo.registerUser(user) { success ->
            if (!isAdded) return@registerUser
            if (!success) {
                // Still proceed — local data is saved, Firebase will sync later
                Toast.makeText(
                    requireContext(),
                    "Saved offline. Will sync when connected.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Navigate to route selection
        try {
            findNavController().navigate(R.id.action_register_to_routes)
        } catch (_: Exception) {}
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
