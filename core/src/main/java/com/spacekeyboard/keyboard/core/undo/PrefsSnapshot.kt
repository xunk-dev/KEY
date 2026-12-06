package com.spacekeyboard.keyboard.core.undo

import android.content.SharedPreferences

object PrefsSnapshot {
    fun export(prefs: SharedPreferences): Map<String, Any> =
        prefs.all.mapNotNull { (key, value) -> copyOf(value)?.let { key to it } }.toMap()

    fun restore(prefs: SharedPreferences, values: Map<String, Any>) {
        val editor = prefs.edit().clear()
        values.forEach { (key, value) -> put(editor, key, value) }
        editor.apply()
    }

    private fun copyOf(value: Any?): Any? = when (value) {
        is Boolean, is Int, is Long, is Float, is String -> value
        is Set<*> -> value.filterIsInstance<String>().toSet()
        else -> null
    }

    private fun put(editor: SharedPreferences.Editor, key: String, value: Any) {
        when (value) {
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is Float -> editor.putFloat(key, value)
            is String -> editor.putString(key, value)
            is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
        }
    }
}
