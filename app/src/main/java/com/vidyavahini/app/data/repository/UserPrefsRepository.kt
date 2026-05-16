package com.vidyavahini.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.vidyavahini.app.util.Constants

/**
 * Repository for managing user preferences stored locally in SharedPreferences.
 * This provides offline access to user data without needing Firebase.
 */
class UserPrefsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)

    // ---- Registration ----

    fun isRegistered(): Boolean = prefs.getBoolean(Constants.PREF_IS_REGISTERED, false)

    fun hasRoute(): Boolean = prefs.getBoolean(Constants.PREF_HAS_ROUTE, false)

    fun saveUser(id: String, name: String, phone: String, emergency: String) {
        prefs.edit()
            .putString(Constants.PREF_USER_ID, id)
            .putString(Constants.PREF_USER_NAME, name)
            .putString(Constants.PREF_USER_PHONE, phone)
            .putString(Constants.PREF_USER_EMERGENCY, emergency)
            .putBoolean(Constants.PREF_IS_REGISTERED, true)
            .apply()
    }

    fun saveRoute(routeId: String, routeName: String, homeStopId: String, homeStopName: String) {
        prefs.edit()
            .putString(Constants.PREF_ROUTE_ID, routeId)
            .putString(Constants.PREF_ROUTE_NAME, routeName)
            .putString(Constants.PREF_HOME_STOP_ID, homeStopId)
            .putString(Constants.PREF_HOME_STOP_NAME, homeStopName)
            .putBoolean(Constants.PREF_HAS_ROUTE, true)
            .apply()
    }

    // ---- Getters ----

    fun getUserId(): String = prefs.getString(Constants.PREF_USER_ID, "") ?: ""
    fun getUserName(): String = prefs.getString(Constants.PREF_USER_NAME, "") ?: ""
    fun getUserPhone(): String = prefs.getString(Constants.PREF_USER_PHONE, "") ?: ""
    fun getUserEmergency(): String = prefs.getString(Constants.PREF_USER_EMERGENCY, "") ?: ""
    fun getRouteId(): String = prefs.getString(Constants.PREF_ROUTE_ID, "") ?: ""
    fun getRouteName(): String = prefs.getString(Constants.PREF_ROUTE_NAME, "") ?: ""
    fun getHomeStopId(): String = prefs.getString(Constants.PREF_HOME_STOP_ID, "") ?: ""
    fun getHomeStopName(): String = prefs.getString(Constants.PREF_HOME_STOP_NAME, "") ?: ""

    // ---- Safe Reach ----

    fun saveSafeReachDate(date: String) {
        prefs.edit().putString(Constants.PREF_SAFE_REACH_DATE, date).apply()
    }

    fun getSafeReachDate(): String = prefs.getString(Constants.PREF_SAFE_REACH_DATE, "") ?: ""

    // ---- Reset ----

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
