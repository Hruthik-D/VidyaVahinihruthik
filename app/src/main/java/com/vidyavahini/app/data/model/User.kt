package com.vidyavahini.app.data.model

/**
 * Represents a registered user of the app.
 */
data class User(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val emergencyContact: String = "",
    val routeId: String = "",
    val homeStopId: String = ""
) {
    // No-arg constructor required for Firebase
    constructor() : this("", "", "", "", "", "")
}
