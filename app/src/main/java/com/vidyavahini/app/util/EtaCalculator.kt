package com.vidyavahini.app.util

import com.vidyavahini.app.data.model.Ping
import com.vidyavahini.app.data.model.Stop

/**
 * Calculates Estimated Time of Arrival based on crowdsourced pings.
 *
 * Algorithm:
 * 1. Get the last ping (bus's last known stop + timestamp)
 * 2. Get the user's home stop
 * 3. Sum the avgTimeFromPrev for all stops between last-known and user's stop
 * 4. Subtract elapsed time since the ping
 * 5. Result = estimated minutes until bus arrives at user's stop
 */
object EtaCalculator {

    data class EtaResult(
        val etaMinutes: Int,
        val distanceKm: Double = 0.0,
        val status: EtaStatus,
        val lastPing: Ping? = null,
        val confidence: String = ""
    )

    enum class EtaStatus {
        ARRIVING,       // ETA is valid and positive
        PASSED,         // Bus likely passed the user's stop
        NO_DATA,        // No pings today
        SAME_STOP,      // Bus is at the user's stop
        BEFORE_USER     // Bus hasn't reached the route yet (unlikely)
    }

    /**
     * Calculate ETA for a user's home stop based on the latest ping.
     *
     * @param stops List of all stops on the route (ordered)
     * @param homeStopId The user's home stop ID
     * @param lastPing The most recent ping on this route
     * @param totalPingsToday Total number of pings today (for confidence)
     * @return EtaResult with minutes and status
     */
    fun calculateEta(
        stops: List<Stop>,
        homeStopId: String,
        lastPing: Ping?,
        totalPingsToday: Int = 0
    ): EtaResult {
        // No ping data
        if (lastPing == null) {
            return EtaResult(
                etaMinutes = -1,
                status = EtaStatus.NO_DATA
            )
        }

        // Find indices
        val pingStopIndex = stops.indexOfFirst { it.id == lastPing.stopId }
        val homeStopIndex = stops.indexOfFirst { it.id == homeStopId }

        // Invalid stop IDs
        if (pingStopIndex == -1 || homeStopIndex == -1) {
            return EtaResult(
                etaMinutes = -1,
                status = EtaStatus.NO_DATA,
                lastPing = lastPing
            )
        }

        // Bus is at the user's stop
        if (pingStopIndex == homeStopIndex) {
            return EtaResult(
                etaMinutes = 0,
                status = EtaStatus.SAME_STOP,
                lastPing = lastPing
            )
        }

        // Bus has passed the user's stop
        if (pingStopIndex > homeStopIndex) {
            return EtaResult(
                etaMinutes = -1,
                status = EtaStatus.PASSED,
                lastPing = lastPing
            )
        }

        // Calculate travel time and distance from ping stop to home stop
        var travelTimeMinutes = 0
        val distanceKm = (stops[homeStopIndex].distanceFromStart - stops[pingStopIndex].distanceFromStart).toDouble()
        
        for (i in (pingStopIndex + 1)..homeStopIndex) {
            travelTimeMinutes += stops[i].avgTimeFromPrev
        }

        // Subtract elapsed time since the ping
        val elapsedMinutes = ((System.currentTimeMillis() - lastPing.timestamp) / 60000).toInt()
        val etaMinutes = travelTimeMinutes - elapsedMinutes

        // Determine confidence based on ping count
        val confidence = when {
            totalPingsToday >= 5 -> "High confidence"
            totalPingsToday >= 2 -> "Moderate confidence"
            else -> "Low confidence"
        }

        return if (etaMinutes > 0) {
            EtaResult(
                etaMinutes = etaMinutes,
                distanceKm = if (distanceKm > 0) distanceKm else 0.0,
                status = EtaStatus.ARRIVING,
                lastPing = lastPing,
                confidence = confidence
            )
        } else {
            EtaResult(
                etaMinutes = 0,
                distanceKm = 0.0,
                status = EtaStatus.PASSED,
                lastPing = lastPing,
                confidence = confidence
            )
        }
    }
}
