package com.example.data.local

import android.content.Context
import android.content.SharedPreferences

interface SessionPreferences {
    fun getCurrentUserId(): Long?
    fun setCurrentUserId(userId: Long?)
    fun getDarkThemeOverride(): Boolean?
    fun setDarkThemeOverride(dark: Boolean?)
}

class SharedPreferencesSessionStore(context: Context) : SessionPreferences {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getCurrentUserId(): Long? {
        if (!prefs.contains(KEY_CURRENT_USER_ID)) return null
        val id = prefs.getLong(KEY_CURRENT_USER_ID, -1L)
        return id.takeIf { it > 0L }
    }

    override fun setCurrentUserId(userId: Long?) {
        prefs.edit().apply {
            if (userId == null) remove(KEY_CURRENT_USER_ID) else putLong(KEY_CURRENT_USER_ID, userId)
        }.apply()
    }

    override fun getDarkThemeOverride(): Boolean? {
        if (!prefs.contains(KEY_DARK_THEME_OVERRIDE)) return null
        return prefs.getBoolean(KEY_DARK_THEME_OVERRIDE, false)
    }

    override fun setDarkThemeOverride(dark: Boolean?) {
        prefs.edit().apply {
            if (dark == null) remove(KEY_DARK_THEME_OVERRIDE) else putBoolean(KEY_DARK_THEME_OVERRIDE, dark)
        }.apply()
    }

    private companion object {
        const val PREFS_NAME = "quiz_arena_session"
        const val KEY_CURRENT_USER_ID = "current_user_id"
        const val KEY_DARK_THEME_OVERRIDE = "dark_theme_override"
    }
}
