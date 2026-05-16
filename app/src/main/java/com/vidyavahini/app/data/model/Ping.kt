package com.vidyavahini.app.data.model

/**
 * Represents a bus ping — when a student spots the bus at a stop.
 */
data class Ping(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val stopId: String = "",
    val stopName: String = "",
    val timestamp: Long = 0L,
    val type: String = TYPE_BUS_SPOTTED   // "bus_spotted" or "breakdown"
) {
    // No-arg constructor required for Firebase
    constructor() : this("", "", "", "", "", 0L, TYPE_BUS_SPOTTED)

    companion object {
        const val TYPE_BUS_SPOTTED = "bus_spotted"
        const val TYPE_BREAKDOWN = "breakdown"
    }
}
