package com.axit.feedblock

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("feedblock", Context.MODE_PRIVATE)

    var onboardingDone: Boolean
        get() = sp.getBoolean("onboarding_done", false)
        set(v) = sp.edit().putBoolean("onboarding_done", v).apply()

    var blockReels: Boolean
        get() = sp.getBoolean("block_reels", true)
        set(v) = sp.edit().putBoolean("block_reels", v).apply()

    var blockExplore: Boolean
        get() = sp.getBoolean("block_explore", true)
        set(v) = sp.edit().putBoolean("block_explore", v).apply()

    /** true = block the whole Search tab; false = hide only the Explore grid, keep search. */
    var blockWholeSearchTab: Boolean
        get() = sp.getBoolean("block_whole_search", false)
        set(v) = sp.edit().putBoolean("block_whole_search", v).apply()

    var captureRequested: Boolean
        get() = sp.getBoolean("capture_requested", false)
        set(v) = sp.edit().putBoolean("capture_requested", v).apply()

    var lastScreen: String
        get() = sp.getString("last_screen", "Not seen yet") ?: ""
        set(v) = sp.edit().putString("last_screen", v).apply()

    val totalBlocks: Int
        get() = sp.getInt("block_count", 0)

    val todayBlocks: Int
        get() = if (sp.getString("today_date", "") == today()) sp.getInt("today_count", 0) else 0

    /** Count one block (a reel closed, the Search tab blocked, or the Explore grid covered). */
    fun recordBlock() {
        val t = today()
        val todaySoFar = if (sp.getString("today_date", "") == t) sp.getInt("today_count", 0) else 0
        sp.edit()
            .putInt("block_count", totalBlocks + 1)
            .putString("today_date", t)
            .putInt("today_count", todaySoFar + 1)
            .apply()
    }

    private fun today(): String = LocalDate.now().toString()

    companion object {
        const val CAPTURE_FILE = "instagram_capture.txt"
    }
}
