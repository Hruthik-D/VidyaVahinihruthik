package com.vidyavahini.app.data.repository

import com.google.firebase.database.*
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import com.vidyavahini.app.data.model.*
import com.vidyavahini.app.util.Constants
import com.vidyavahini.app.util.TimeUtils

/**
 * Repository for all Firebase Realtime Database operations.
 * Handles routes, pings, breakdowns, users, and safe-reach notifications.
 */
class FirebaseRepository {

    private val database: FirebaseDatabase = Firebase.database
    private val routesRef = database.getReference(Constants.FB_ROUTES)
    private val pingsRef = database.getReference(Constants.FB_PINGS)
    private val breakdownsRef = database.getReference(Constants.FB_BREAKDOWNS)
    private val usersRef = database.getReference(Constants.FB_USERS)
    private val safeReachRef = database.getReference(Constants.FB_SAFE_REACH)

    // ========================
    // ROUTES
    // ========================

    /**
     * Get all available routes.
     */
    fun getRoutes(callback: (List<Route>) -> Unit) {
        routesRef.keepSynced(true)
        routesRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val routes = mutableListOf<Route>()
                for (child in snapshot.children) {
                    val id = child.key ?: continue
                    val name = child.child("name").getValue(String::class.java) ?: ""
                    val totalDistance = child.child("totalDistance").getValue(Int::class.java) ?: 0
                    val activeUsers = child.child("activeUsers").getValue(Int::class.java) ?: 0

                    val stops = mutableListOf<Stop>()
                    for (stopSnap in child.child("stops").children) {
                        val stop = stopSnap.getValue(Stop::class.java)
                        if (stop != null) stops.add(stop)
                    }

                    routes.add(Route(id, name, stops, totalDistance, activeUsers))
                }
                callback(routes)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(emptyList())
            }
        })
    }

    /**
     * Get a specific route by ID.
     */
    fun getRoute(routeId: String, callback: (Route?) -> Unit) {
        routesRef.child(routeId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val id = snapshot.key ?: return callback(null)
                val name = snapshot.child("name").getValue(String::class.java) ?: ""
                val totalDistance = snapshot.child("totalDistance").getValue(Int::class.java) ?: 0
                val activeUsers = snapshot.child("activeUsers").getValue(Int::class.java) ?: 0

                val stops = mutableListOf<Stop>()
                for (stopSnap in snapshot.child("stops").children) {
                    val stop = stopSnap.getValue(Stop::class.java)
                    if (stop != null) stops.add(stop)
                }

                callback(Route(id, name, stops, totalDistance, activeUsers))
            }

            override fun onCancelled(error: DatabaseError) {
                callback(null)
            }
        })
    }

    /**
     * Increment active users count for a route.
     */
    fun incrementActiveUsers(routeId: String) {
        routesRef.child(routeId).child("activeUsers")
            .runTransaction(object : Transaction.Handler {
                override fun doTransaction(data: MutableData): Transaction.Result {
                    val current = data.getValue(Int::class.java) ?: 0
                    data.value = current + 1
                    return Transaction.success(data)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?
                ) {}
            })
    }

    /**
     * Decrement active users count for a route.
     */
    fun decrementActiveUsers(routeId: String) {
        routesRef.child(routeId).child("activeUsers")
            .runTransaction(object : Transaction.Handler {
                override fun doTransaction(data: MutableData): Transaction.Result {
                    val current = data.getValue(Int::class.java) ?: 0
                    data.value = maxOf(0, current - 1)
                    return Transaction.success(data)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?
                ) {}
            })
    }

    // ========================
    // PINGS
    // ========================

    /**
     * Send a bus ping to notify other students.
     */
    fun sendPing(routeId: String, ping: Ping, callback: (Boolean) -> Unit) {
        val todayKey = TimeUtils.getTodayKey()
        val pingRef = pingsRef.child(routeId).child(todayKey).push()
        val pingWithId = ping.copy(id = pingRef.key ?: "")

        pingRef.setValue(pingWithId)
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener { callback(false) }
    }

    /**
     * Listen for real-time ping updates on a route (today only).
     */
    fun listenForPings(
        routeId: String,
        callback: (List<Ping>) -> Unit
    ): ValueEventListener {
        val todayKey = TimeUtils.getTodayKey()
        val ref = pingsRef.child(routeId).child(todayKey)
        // Removed keepSynced to reduce memory pressure on low-end emulators

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val pings = mutableListOf<Ping>()
                for (child in snapshot.children) {
                    val ping = child.getValue(Ping::class.java)
                    if (ping != null) pings.add(ping)
                }
                // Sort by timestamp descending (newest first)
                pings.sortByDescending { it.timestamp }
                callback(pings)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(emptyList())
            }
        }

        pingsRef.child(routeId).child(todayKey).addValueEventListener(listener)
        return listener
    }

    /**
     * Remove ping listener.
     */
    fun removePingListener(routeId: String, listener: ValueEventListener) {
        val todayKey = TimeUtils.getTodayKey()
        pingsRef.child(routeId).child(todayKey).removeEventListener(listener)
    }

    // ========================
    // BREAKDOWNS
    // ========================

    /**
     * Report a breakdown/issue.
     */
    fun reportBreakdown(routeId: String, breakdown: Breakdown, callback: (Boolean) -> Unit) {
        val todayKey = TimeUtils.getTodayKey()
        val breakdownRef = breakdownsRef.child(routeId).child(todayKey).push()
        val breakdownWithId = breakdown.copy(id = breakdownRef.key ?: "")

        breakdownRef.setValue(breakdownWithId)
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener { callback(false) }
    }

    /**
     * Listen for breakdown updates on a route (today only).
     */
    fun listenForBreakdowns(
        routeId: String,
        callback: (List<Breakdown>) -> Unit
    ): ValueEventListener {
        val todayKey = TimeUtils.getTodayKey()
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val breakdowns = mutableListOf<Breakdown>()
                for (child in snapshot.children) {
                    val breakdown = child.getValue(Breakdown::class.java)
                    if (breakdown != null) breakdowns.add(breakdown)
                }
                breakdowns.sortByDescending { it.timestamp }
                callback(breakdowns)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(emptyList())
            }
        }

        breakdownsRef.child(routeId).child(todayKey).addValueEventListener(listener)
        return listener
    }

    /**
     * Remove breakdown listener.
     */
    fun removeBreakdownListener(routeId: String, listener: ValueEventListener) {
        val todayKey = TimeUtils.getTodayKey()
        breakdownsRef.child(routeId).child(todayKey).removeEventListener(listener)
    }

    /**
     * Mark a breakdown as resolved.
     */
    fun resolveBreakdown(routeId: String, breakdownId: String) {
        val todayKey = TimeUtils.getTodayKey()
        breakdownsRef.child(routeId).child(todayKey).orderByChild("id").equalTo(breakdownId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (child in snapshot.children) {
                        child.ref.child("resolved").setValue(true)
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // ========================
    // USERS
    // ========================

    /**
     * Register a user in Firebase.
     */
    fun registerUser(user: User, callback: (Boolean) -> Unit) {
        usersRef.child(user.id).setValue(user)
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener { callback(false) }
    }

    /**
     * Update user's selected route.
     */
    fun updateUserRoute(userId: String, routeId: String, homeStopId: String) {
        usersRef.child(userId).child("routeId").setValue(routeId)
        usersRef.child(userId).child("homeStopId").setValue(homeStopId)
    }

    // ========================
    // SAFE REACH
    // ========================

    /**
     * Send a safe reach notification.
     */
    fun sendSafeReach(userId: String, routeId: String, callback: (Boolean) -> Unit) {
        val todayKey = TimeUtils.getTodayKey()
        val data = mapOf(
            "timestamp" to ServerValue.TIMESTAMP,
            "routeId" to routeId,
            "date" to todayKey
        )

        safeReachRef.child(userId).child(todayKey).setValue(data)
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener { callback(false) }
    }

    // ========================
    // SEED DATA
    // ========================

    /**
     * Seed initial route data if not already present.
     */
    fun seedRoutesIfNeeded() {
        routesRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists() || !snapshot.hasChildren()) {
                    seedRoutes()
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun seedRoutes() {
        val routes = mapOf(
            "route_1" to mapOf(
                "name" to "Rampur → Govt. Engineering College",
                "totalDistance" to 18,
                "activeUsers" to 0,
                "stops" to listOf(
                    mapOf("id" to "r1_s1", "name" to "Rampur Bus Stand", "distanceFromStart" to 0, "avgTimeFromPrev" to 0),
                    mapOf("id" to "r1_s2", "name" to "Old Bridge", "distanceFromStart" to 3, "avgTimeFromPrev" to 8),
                    mapOf("id" to "r1_s3", "name" to "Shankar Mandir", "distanceFromStart" to 6, "avgTimeFromPrev" to 7),
                    mapOf("id" to "r1_s4", "name" to "Lakshmi Chowk", "distanceFromStart" to 10, "avgTimeFromPrev" to 10),
                    mapOf("id" to "r1_s5", "name" to "Railway Crossing", "distanceFromStart" to 14, "avgTimeFromPrev" to 9),
                    mapOf("id" to "r1_s6", "name" to "GEC Main Gate", "distanceFromStart" to 18, "avgTimeFromPrev" to 12)
                )
            ),
            "route_2" to mapOf(
                "name" to "Devipura → District Science College",
                "totalDistance" to 12,
                "activeUsers" to 0,
                "stops" to listOf(
                    mapOf("id" to "r2_s1", "name" to "Devipura Chauraha", "distanceFromStart" to 0, "avgTimeFromPrev" to 0),
                    mapOf("id" to "r2_s2", "name" to "Panchayat Bhawan", "distanceFromStart" to 2, "avgTimeFromPrev" to 6),
                    mapOf("id" to "r2_s3", "name" to "Neem Tree Stop", "distanceFromStart" to 5, "avgTimeFromPrev" to 8),
                    mapOf("id" to "r2_s4", "name" to "Hospital Road", "distanceFromStart" to 9, "avgTimeFromPrev" to 10),
                    mapOf("id" to "r2_s5", "name" to "DSC Campus", "distanceFromStart" to 12, "avgTimeFromPrev" to 7)
                )
            ),
            "route_3" to mapOf(
                "name" to "Nandgaon → Polytechnic Institute",
                "totalDistance" to 22,
                "activeUsers" to 0,
                "stops" to listOf(
                    mapOf("id" to "r3_s1", "name" to "Nandgaon Bus Depot", "distanceFromStart" to 0, "avgTimeFromPrev" to 0),
                    mapOf("id" to "r3_s2", "name" to "Kisan Mandi", "distanceFromStart" to 3, "avgTimeFromPrev" to 7),
                    mapOf("id" to "r3_s3", "name" to "Durga Mandir", "distanceFromStart" to 6, "avgTimeFromPrev" to 6),
                    mapOf("id" to "r3_s4", "name" to "Petrol Pump", "distanceFromStart" to 10, "avgTimeFromPrev" to 9),
                    mapOf("id" to "r3_s5", "name" to "Sugar Mill", "distanceFromStart" to 14, "avgTimeFromPrev" to 8),
                    mapOf("id" to "r3_s6", "name" to "NH Crossing", "distanceFromStart" to 18, "avgTimeFromPrev" to 10),
                    mapOf("id" to "r3_s7", "name" to "Polytechnic Gate", "distanceFromStart" to 22, "avgTimeFromPrev" to 11)
                )
            ),
            "route_4" to mapOf(
                "name" to "Khairpur → Women's Arts College",
                "totalDistance" to 15,
                "activeUsers" to 0,
                "stops" to listOf(
                    mapOf("id" to "r4_s1", "name" to "Khairpur Stand", "distanceFromStart" to 0, "avgTimeFromPrev" to 0),
                    mapOf("id" to "r4_s2", "name" to "Bajrang Chowk", "distanceFromStart" to 3, "avgTimeFromPrev" to 7),
                    mapOf("id" to "r4_s3", "name" to "Sabzi Mandi", "distanceFromStart" to 7, "avgTimeFromPrev" to 9),
                    mapOf("id" to "r4_s4", "name" to "Collectorate", "distanceFromStart" to 11, "avgTimeFromPrev" to 10),
                    mapOf("id" to "r4_s5", "name" to "WAC Main Gate", "distanceFromStart" to 15, "avgTimeFromPrev" to 8)
                )
            )
        )

        routesRef.setValue(routes)
    }
}
