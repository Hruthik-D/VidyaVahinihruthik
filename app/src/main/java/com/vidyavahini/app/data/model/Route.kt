package com.vidyavahini.app.data.model

/**
 * Represents a bus route with its stops.
 */
data class Route(
    val id: String = "",
    val name: String = "",
    val stops: List<Stop> = emptyList(),
    val totalDistance: Int = 0,         // in km
    val activeUsers: Int = 0
) {
    // No-arg constructor required for Firebase
    constructor() : this("", "", emptyList(), 0, 0)
}
