package com.spacekeyboard.keyboard

import android.content.Context

internal class CoachStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun seen(coach: Coach): Boolean = prefs.getBoolean(coach.key, false)

    fun markSeen(coach: Coach) {
        prefs.edit().putBoolean(coach.key, true).apply()
    }

    fun lastCustomizeTab(): CustomizeTab =
        CustomizeTab.entries.firstOrNull { it.name == prefs.getString(LAST_TAB, null) } ?: CustomizeTab.STYLE

    fun saveCustomizeTab(tab: CustomizeTab) {
        prefs.edit().putString(LAST_TAB, tab.name).apply()
    }

    private companion object {
        const val LAST_TAB = "customize_last_tab"
        const val NAME = "space_app"
    }
}
