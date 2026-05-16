package com.vidyavahini.app.ui.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.vidyavahini.app.R
import com.vidyavahini.app.data.repository.FirebaseRepository
import com.vidyavahini.app.data.repository.UserPrefsRepository
import com.vidyavahini.app.databinding.FragmentSplashBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Splash screen with animated logo.
 * Auto-navigates to the appropriate screen based on registration state:
 * - Not registered → Register
 * - Registered, no route → Route Selection
 * - Registered with route → Dashboard
 */
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        animateLogo()
        navigateAfterDelay()
        
        // Seed database in background while showing splash
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                FirebaseRepository().seedRoutesIfNeeded()
            } catch (_: Exception) {}
        }
    }

    private fun animateLogo() {
        val scaleAnim = ScaleAnimation(
            0.5f, 1f, 0.5f, 1f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        ).apply { duration = 800 }

        val alphaAnim = AlphaAnimation(0f, 1f).apply { duration = 800 }

        val animSet = AnimationSet(true).apply {
            addAnimation(scaleAnim)
            addAnimation(alphaAnim)
        }

        binding.splashIcon.startAnimation(animSet)
        binding.splashTitle.startAnimation(AlphaAnimation(0f, 1f).apply {
            duration = 600
            startOffset = 400
        })
        binding.splashTagline.startAnimation(AlphaAnimation(0f, 1f).apply {
            duration = 600
            startOffset = 600
        })
    }

    private fun navigateAfterDelay() {
        viewLifecycleOwner.lifecycleScope.launch {
            delay(1000) // 1.0 second splash

            if (!isAdded || !viewLifecycleOwner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED)) return@launch

            val prefs = UserPrefsRepository(requireContext())

            val destinationAction = when {
                !prefs.isRegistered() -> R.id.action_splash_to_register
                !prefs.hasRoute() -> R.id.action_splash_to_routes
                else -> R.id.action_splash_to_dashboard
            }

            try {
                findNavController().navigate(destinationAction)
            } catch (_: Exception) {
                // Navigation already happened or fragment state already saved
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
