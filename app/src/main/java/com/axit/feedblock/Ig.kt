package com.axit.feedblock

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Everything FeedBlock knows about Instagram's screen layout.
 *
 * Instagram identifies its views with resource IDs such as
 * "com.instagram.android:id/clips_tab". When an Instagram update renames one,
 * open FeedBlock -> "Capture Instagram screen", look at the IDs it lists,
 * and add the new name to the matching list below. Then push to GitHub and a new
 * APK gets built.
 */
object Ig {
    const val PKG = "com.instagram.android"

    // Bottom tab bar
    val FEED_TAB = listOf("feed_tab")
    val REELS_TAB = listOf("clips_tab")
    val SEARCH_TAB = listOf("search_tab")
    val TAB_BAR = listOf("tab_bar")

    // The full-screen, swipe-up Reels player (opened from the Reels tab,
    // from a reel in the feed, from DMs or from a profile).
    val REELS_VIEWER = listOf("clips_viewer_view_pager")

    // The search box at the top of the Search / Explore tab.
    val SEARCH_FIELD = listOf("action_bar_search_edit_text")

    private val ALL = FEED_TAB + REELS_TAB + SEARCH_TAB + TAB_BAR + REELS_VIEWER + SEARCH_FIELD

    class Screen(
        val reelsTabSelected: Boolean,
        val searchTabSelected: Boolean,
        val reelsViewerOpen: Boolean,
        /** Search box, if it is on screen. */
        val searchField: AccessibilityNodeInfo?,
        /** True while the person is typing or looking at search results. */
        val isSearching: Boolean,
        val feedTab: AccessibilityNodeInfo?,
        /** Top edge of the bottom tab bar, in screen pixels, if found. */
        val tabBarTop: Int?,
    ) {
        val label: String
            get() = when {
                reelsViewerOpen || reelsTabSelected -> "Reels"
                searchTabSelected && isSearching -> "Search (typing / results)"
                searchTabSelected && searchField != null -> "Explore grid"
                searchTabSelected -> "Search tab (other page)"
                else -> "Other Instagram screen"
            }
    }

    fun detect(root: AccessibilityNodeInfo, screenHeight: Int): Screen {
        val byId = HashMap<String, AccessibilityNodeInfo>()
        var firstEditText: AccessibilityNodeInfo? = null

        walk(root) { node, _ ->
            val full = node.viewIdResourceName
            if (full != null && full.startsWith("$PKG:id/")) {
                val short = full.substring(PKG.length + 4)
                if (short in ALL && short !in byId && node.isVisibleToUser) byId[short] = node
            }
            if (firstEditText == null && node.className?.toString() == "android.widget.EditText" && node.isVisibleToUser) {
                firstEditText = node
            }
        }

        fun first(names: List<String>) = names.firstNotNullOfOrNull { byId[it] }

        val reelsTab = first(REELS_TAB)
        val searchTab = first(SEARCH_TAB)
        val searchTabSelected = searchTab != null && isSelectedDeep(searchTab)

        // Prefer the known ID; otherwise accept an EditText near the top of the screen.
        var field = first(SEARCH_FIELD)
        if (field == null && searchTabSelected) {
            val e = firstEditText
            if (e != null) {
                val r = Rect().also { e.getBoundsInScreen(it) }
                if (r.top < screenHeight / 4) field = e
            }
        }

        val searching = field != null && (
            field.isFocused ||
                (!field.text.isNullOrBlank() && !field.isShowingHintText)
            )

        val tabBarTop = (first(TAB_BAR) ?: reelsTab ?: searchTab)?.let {
            Rect().also { r -> it.getBoundsInScreen(r) }.top
        }

        return Screen(
            reelsTabSelected = reelsTab != null && isSelectedDeep(reelsTab),
            searchTabSelected = searchTabSelected,
            reelsViewerOpen = first(REELS_VIEWER) != null,
            searchField = field,
            isSearching = searching,
            feedTab = first(FEED_TAB),
            tabBarTop = tabBarTop,
        )
    }

    /** Instagram sometimes marks the inner icon as selected instead of the tab itself. */
    private fun isSelectedDeep(node: AccessibilityNodeInfo, depth: Int = 0): Boolean {
        if (node.isSelected) return true
        if (depth >= 2) return false
        for (i in 0 until node.childCount) {
            val c = node.getChild(i) ?: continue
            if (isSelectedDeep(c, depth + 1)) return true
        }
        return false
    }

    /** Depth-first walk over the view tree, capped so a huge screen can't stall us. */
    fun walk(root: AccessibilityNodeInfo, limit: Int = 4000, visit: (AccessibilityNodeInfo, Int) -> Unit) {
        val stack = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        stack.addLast(root to 0)
        var count = 0
        while (stack.isNotEmpty() && count < limit) {
            val (node, depth) = stack.removeLast()
            count++
            visit(node, depth)
            for (i in node.childCount - 1 downTo 0) {
                node.getChild(i)?.let { stack.addLast(it to depth + 1) }
            }
        }
    }

    /** Text listing of the current Instagram screen's views, for fixing IDs after an update. */
    fun capture(root: AccessibilityNodeInfo): String {
        val sb = StringBuilder()
        sb.append("FeedBlock capture of ").append(root.packageName).append('\n')
        sb.append("Format: Class  id=<view id>  desc=<label>  [flags]\n\n")
        walk(root, limit = 2500) { n, depth ->
            sb.append("  ".repeat(minOf(depth, 30)))
            sb.append(n.className?.toString()?.substringAfterLast('.') ?: "?")
            val id = n.viewIdResourceName
            if (id != null) sb.append("  id=").append(id.removePrefix("$PKG:id/"))
            val desc = n.contentDescription
            if (!desc.isNullOrBlank()) sb.append("  desc=").append(desc.toString().take(30).replace('\n', ' '))
            val flags = buildList {
                if (n.isSelected) add("selected")
                if (n.isFocused) add("focused")
                if (n.isClickable) add("clickable")
                if (!n.isVisibleToUser) add("hidden")
            }
            if (flags.isNotEmpty()) sb.append("  [").append(flags.joinToString(",")).append(']')
            sb.append('\n')
        }
        return sb.toString()
    }
}
