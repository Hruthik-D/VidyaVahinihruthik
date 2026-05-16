package com.vidyavahini.app.data.repository

import com.vidyavahini.app.data.model.Route
import com.vidyavahini.app.data.model.Stop

/**
 * Provides cached/offline route data as a fallback when Firebase is unavailable.
 * Also used for initial display before Firebase responds.
 */
object RouteRepository {

    /**
     * Get default route data (used as fallback).
     */
    fun getDefaultRoutes(): List<Route> {
        return listOf(
            Route(
                id = "route_1",
                name = "Rampur → Govt. Engineering College",
                totalDistance = 18,
                activeUsers = 0,
                stops = listOf(
                    Stop("r1_s1", "Rampur Bus Stand", 0, 0),
                    Stop("r1_s2", "Old Bridge", 3, 8),
                    Stop("r1_s3", "Shankar Mandir", 6, 7),
                    Stop("r1_s4", "Lakshmi Chowk", 10, 10),
                    Stop("r1_s5", "Railway Crossing", 14, 9),
                    Stop("r1_s6", "GEC Main Gate", 18, 12)
                )
            ),
            Route(
                id = "route_2",
                name = "Devipura → District Science College",
                totalDistance = 12,
                activeUsers = 0,
                stops = listOf(
                    Stop("r2_s1", "Devipura Chauraha", 0, 0),
                    Stop("r2_s2", "Panchayat Bhawan", 2, 6),
                    Stop("r2_s3", "Neem Tree Stop", 5, 8),
                    Stop("r2_s4", "Hospital Road", 9, 10),
                    Stop("r2_s5", "DSC Campus", 12, 7)
                )
            ),
            Route(
                id = "route_3",
                name = "Nandgaon → Polytechnic Institute",
                totalDistance = 22,
                activeUsers = 0,
                stops = listOf(
                    Stop("r3_s1", "Nandgaon Bus Depot", 0, 0),
                    Stop("r3_s2", "Kisan Mandi", 3, 7),
                    Stop("r3_s3", "Durga Mandir", 6, 6),
                    Stop("r3_s4", "Petrol Pump", 10, 9),
                    Stop("r3_s5", "Sugar Mill", 14, 8),
                    Stop("r3_s6", "NH Crossing", 18, 10),
                    Stop("r3_s7", "Polytechnic Gate", 22, 11)
                )
            ),
            Route(
                id = "route_4",
                name = "Khairpur → Women's Arts College",
                totalDistance = 15,
                activeUsers = 0,
                stops = listOf(
                    Stop("r4_s1", "Khairpur Stand", 0, 0),
                    Stop("r4_s2", "Bajrang Chowk", 3, 7),
                    Stop("r4_s3", "Sabzi Mandi", 7, 9),
                    Stop("r4_s4", "Collectorate", 11, 10),
                    Stop("r4_s5", "WAC Main Gate", 15, 8)
                )
            )
        )
    }
}
