package com.axit.feedblock

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("feedblock", Context.MODE_PRIVATE)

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

    var blockCount: Int
        get() = sp.getInt("block_count", 0)
        set(v) = sp.edit().putInt("block_count", v).apply()

    var lastScreen: String
        get() = sp.getString("last_screen", "Not seen yet") ?: ""
        set(v) = sp.edit().putString("last_screen", v).apply()

    companion object {
        const val CAPTURE_FILE = "instagram_capture.txt"
    }
}
