package com.vidyavahini.app.data.model

/**
 * Represents a breakdown/issue report.
 */
data class Breakdown(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val description: String = "",
    val timestamp: Long = 0L,
    val resolved: Boolean = false
) {
    // No-arg constructor required for Firebase
    constructor() : this("", "", "", "", 0L, false)
}
