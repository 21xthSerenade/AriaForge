package com.serenade.ariaforge

import android.content.Context
import android.content.SharedPreferences

enum class AccentChoice { Blue, Indigo, Emerald, Mono }

/** Stage 1 local preferences. No account, no password, no gate of any kind. */
class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("ariaforge", Context.MODE_PRIVATE)

    var welcomed: Boolean
        get() = sp.getBoolean("welcomed", false)
        set(value) = sp.edit().putBoolean("welcomed", value).apply()

    var username: String
        get() = sp.getString("username", "") ?: ""
        set(value) = sp.edit().putString("username", value).apply()

    var photoUri: String
        get() = sp.getString("photo_uri", "") ?: ""
        set(value) = sp.edit().putString("photo_uri", value).apply()

    var accent: AccentChoice
        get() = runCatching {
            AccentChoice.valueOf(sp.getString("accent", "Blue") ?: "Blue")
        }.getOrDefault(AccentChoice.Blue)
        set(value) = sp.edit().putString("accent", value.name).apply()

    /** Glassmorphism is off by default, per spec. */
    var glass: Boolean
        get() = sp.getBoolean("glass", false)
        set(value) = sp.edit().putBoolean("glass", value).apply()

    fun bool(key: String, def: Boolean = false): Boolean = sp.getBoolean(key, def)
    fun setBool(key: String, value: Boolean) = sp.edit().putBoolean(key, value).apply()
    fun str(key: String, def: String = ""): String = sp.getString(key, def) ?: def
    fun setStr(key: String, value: String) = sp.edit().putString(key, value).apply()
    fun int(key: String, def: Int = 0): Int = sp.getInt(key, def)
    fun setInt(key: String, value: Int) = sp.edit().putInt(key, value).apply()

    /** Dashboard name; Skip on welcome leaves the Researcher placeholder. */
    val displayName: String get() = username.ifBlank { "Researcher" }
}
