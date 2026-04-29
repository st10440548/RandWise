package com.randwise.app.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

/**
 * Manages the logged-in session by storing the user ID in SharedPreferences.
 * This is a simple, offline-only session — no tokens required.
 * Author: RandWise
 */
object SessionManager {

    private const val TAG = "SessionManager"
    private const val PREFS_NAME = "randwise_session"
    private const val KEY_USER_ID = "user_id"
    private const val NO_USER = -1L

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Save userId after successful login */
    fun saveUserId(context: Context, userId: Long) {
        prefs(context).edit().putLong(KEY_USER_ID, userId).apply()
        Log.d(TAG, "Session saved for userId=$userId")
    }

    /** Returns the logged-in user's ID, or -1 if no session exists */
    fun getUserId(context: Context): Long =
        prefs(context).getLong(KEY_USER_ID, NO_USER)

    /** Returns true if a user is currently logged in */
    fun isLoggedIn(context: Context): Boolean = getUserId(context) != NO_USER

    /** Clear the session on logout */
    fun clearSession(context: Context) {
        prefs(context).edit().remove(KEY_USER_ID).apply()
        Log.d(TAG, "Session cleared")
    }
}
