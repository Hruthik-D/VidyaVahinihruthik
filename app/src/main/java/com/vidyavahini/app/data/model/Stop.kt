package com.vidyavahini.app.data.model

/**
 * Represents a bus stop on a route.
 */
data class Stop(
    val id: String = "",
    val name: String = "",
    val distanceFromStart: Int = 0,    // in km
    val avgTimeFromPrev: Int = 0       // average minutes from previous stop
) {
    // No-arg constructor required for Firebase
    constructor() : this("", "", 0, 0)
}
