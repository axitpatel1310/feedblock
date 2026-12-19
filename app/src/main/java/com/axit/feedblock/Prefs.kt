package com.axit.feedblock

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

enum class BlockKind { REELS, EXPLORE }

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

    val totalBlocks: Int get() = sp.getInt("block_count", 0)
    val reelsBlocks: Int get() = sp.getInt("reels_count", 0)
    val exploreBlocks: Int get() = sp.getInt("explore_count", 0)
    val todayBlocks: Int get() = dayCounts()[today()] ?: 0

    /** Block counts for the last [days] days, oldest first, today last. */
    fun lastDays(days: Int = 7): List<Int> {
        val map = dayCounts()
        val now = LocalDate.now()
        return (days - 1 downTo 0).map { map[now.minusDays(it.toLong()).toString()] ?: 0 }
    }

    /** Count one block: a reel closed, the Search tab blocked, or the Explore grid covered. */
    fun recordBlock(kind: BlockKind) {
        val map = dayCounts().toMutableMap()
        val t = today()
        map[t] = (map[t] ?: 0) + 1
        val keep = LocalDate.now().minusDays(30).toString()
        val serialized = map.filterKeys { it >= keep }.entries.joinToString(";") { "${it.key}=${it.value}" }
        val kindKey = if (kind == BlockKind.REELS) "reels_count" else "explore_count"
        sp.edit()
            .putInt("block_count", totalBlocks + 1)
            .putInt(kindKey, sp.getInt(kindKey, 0) + 1)
            .putString("day_counts", serialized)
            .apply()
    }

    private fun dayCounts(): Map<String, Int> =
        (sp.getString("day_counts", "") ?: "")
            .split(';')
            .mapNotNull { part ->
                val i = part.indexOf('=')
                if (i <= 0) null else part.substring(i + 1).toIntOrNull()?.let { part.substring(0, i) to it }
            }
            .toMap()

    private fun today(): String = LocalDate.now().toString()

    companion object {
        const val CAPTURE_FILE = "instagram_capture.txt"
    }
}
