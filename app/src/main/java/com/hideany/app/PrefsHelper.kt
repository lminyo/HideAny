package com.hideany.app

import android.content.Context
import android.content.SharedPreferences

object PrefsHelper {
    private const val PREF_NAME = "hideany_prefs"
    
    // Make sure we create a world-readable preference file
    @Suppress("DEPRECATION")
    fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_WORLD_READABLE)
    }

    fun isAppEnabled(context: Context, packageName: String): Boolean {
        return getPrefs(context).getBoolean(packageName, false)
    }

    fun setAppEnabled(context: Context, packageName: String, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(packageName, enabled).apply()
    }

    fun isHideMainWindowEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean("global_hide_main_window", false)
    }

    fun setHideMainWindowEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean("global_hide_main_window", enabled).apply()
    }

    fun isSelfPipEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean("global_self_pip", false)
    }

    fun setSelfPipEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean("global_self_pip", enabled).apply()
    }
}
