package com.vidyavahini.app.ui.ping

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.vidyavahini.app.R
import com.vidyavahini.app.data.model.Stop
import com.vidyavahini.app.databinding.BottomSheetPingBinding

/**
 * Bottom sheet dialog for selecting which stop the bus was spotted at.
 * Shows a list of stops with radio-style selection.
 */
class PingBottomSheet(
    private val stops: List<Stop>,
    private val onStopSelected: (Stop) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetPingBinding? = null
    private val binding get() = _binding!!
    private var selectedStop: Stop? = null

    override fun getTheme(): Int = R.style.Theme_VidyaVahini

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetPingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = StopAdapter(stops) { stop ->
            selectedStop = stop
            binding.btnSendPing.isEnabled = true
        }

        binding.stopsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.stopsRecycler.adapter = adapter

        binding.btnSendPing.setOnClickListener {
            selectedStop?.let { stop ->
                onStopSelected(stop)
                dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
