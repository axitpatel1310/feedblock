package com.axit.feedblock

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File

class BlockerService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var checkPending = false
    private var lastActionAt = 0L
    private var lastToastAt = 0L

    private lateinit var prefs: Prefs
    private var wm: WindowManager? = null
    private var overlay: View? = null
    private val overlayRect = Rect()

    private val check = Runnable {
        checkPending = false
        try {
            evaluate()
        } catch (t: Throwable) {
            // Never let a surprise in Instagram's layout crash the service.
            hideOverlay()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = Prefs(this)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !::prefs.isInitialized) return
        val pkg = event.packageName?.toString()
        if (pkg == Ig.PKG || event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            scheduleCheck()
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        hideOverlay()
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    /** Coalesce bursts of events into one check every ~120 ms. */
    private fun scheduleCheck() {
        if (checkPending) return
        checkPending = true
        handler.postDelayed(check, 120)
    }

    private fun evaluate() {
        val root = rootInActiveWindow
        if (root == null || root.packageName?.toString() != Ig.PKG) {
            // Another app (or the notification shade) is in front.
            hideOverlay()
            return
        }

        if (prefs.captureRequested) {
            prefs.captureRequested = false
            File(filesDir, Prefs.CAPTURE_FILE).writeText(Ig.capture(root))
            toast("FeedBlock: screen captured. Open FeedBlock to see it.", force = true)
        }

        val screenHeight = resources.displayMetrics.heightPixels
        val s = Ig.detect(root, screenHeight)
        if (prefs.lastScreen != s.label) prefs.lastScreen = s.label

        when {
            prefs.blockReels && s.reelsTabSelected -> {
                hideOverlay()
                act("Reels blocked", BlockKind.REELS) { goHome(s.feedTab) }
            }

            prefs.blockReels && s.reelsViewerOpen -> {
                hideOverlay()
                act("Reels blocked", BlockKind.REELS) { performGlobalAction(GLOBAL_ACTION_BACK) }
            }

            prefs.blockExplore && s.searchTabSelected && prefs.blockWholeSearchTab -> {
                hideOverlay()
                act("Search tab blocked", BlockKind.EXPLORE) { goHome(s.feedTab) }
            }

            prefs.blockExplore && s.searchTabSelected && s.searchField != null && !s.isSearching -> {
                // Cover everything between the search box and the bottom tab bar.
                val field = Rect().also { s.searchField.getBoundsInScreen(it) }
                val top = maxOf(field.bottom, 0)
                val bottom = s.tabBarTop?.takeIf { it > top } ?: screenHeight
                val width = resources.displayMetrics.widthPixels
                showOverlay(Rect(0, top, width, bottom))
            }

            else -> hideOverlay()
        }
    }

    /** Run a blocking action, at most once per 900 ms so we never fight Instagram in a loop. */
    private fun act(message: String, kind: BlockKind, action: () -> Unit) {
        val now = SystemClock.uptimeMillis()
        if (now - lastActionAt < 900) return
        lastActionAt = now
        action()
        prefs.recordBlock(kind)
        toast(message)
        // Check again shortly, in case the first action didn't fully land.
        handler.postDelayed({ scheduleCheck() }, 1000)
    }

    /** Tap the Home tab; if it can't be found, press Back instead. */
    private fun goHome(feedTab: AccessibilityNodeInfo?) {
        var node = feedTab
        while (node != null && !node.isClickable) node = node.parent
        val clicked = node?.performAction(AccessibilityNodeInfo.ACTION_CLICK) ?: false
        if (!clicked) performGlobalAction(GLOBAL_ACTION_BACK)
    }

    private fun showOverlay(rect: Rect) {
        val manager = wm ?: return
        if (rect.height() < 50) {
            hideOverlay()
            return
        }
        if (overlay != null && rect == overlayRect) return

        val lp = WindowManager.LayoutParams(
            rect.width(),
            rect.height(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.OPAQUE,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = rect.left
            y = rect.top
            if (Build.VERSION.SDK_INT >= 28) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            if (Build.VERSION.SDK_INT >= 30) {
                fitInsetsTypes = 0
            }
        }

        val existing = overlay
        if (existing != null) {
            manager.updateViewLayout(existing, lp)
        } else {
            val view = buildOverlayView()
            manager.addView(view, lp)
            overlay = view
            prefs.recordBlock(BlockKind.EXPLORE)
        }
        overlayRect.set(rect)
    }

    private fun hideOverlay() {
        val v = overlay ?: return
        try {
            wm?.removeView(v)
        } catch (e: Exception) {
            // Already gone (e.g. service restarting); nothing to do.
        }
        overlay = null
        overlayRect.setEmpty()
    }

    private fun buildOverlayView(): View {
        fun sp(v: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics)
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(15, 17, 36))
            isClickable = true // swallow taps and swipes so the grid can't be used
            addView(android.widget.ImageView(context).apply {
                setImageResource(R.drawable.ic_logo)
                val px = (64 * resources.displayMetrics.density).toInt()
                layoutParams = LinearLayout.LayoutParams(px, px).apply { bottomMargin = px / 3 }
            })
            addView(TextView(context).apply {
                text = "Explore feed hidden"
                setTextColor(Color.rgb(233, 236, 255))
                setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(20f))
                gravity = Gravity.CENTER
            })
            addView(TextView(context).apply {
                text = "Tap the search bar above to look someone up."
                setTextColor(Color.rgb(163, 168, 207))
                setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(14f))
                gravity = Gravity.CENTER
                setPadding(40, 24, 40, 0)
            })
        }
    }

    private fun toast(message: String, force: Boolean = false) {
        val now = SystemClock.uptimeMillis()
        if (!force && now - lastToastAt < 4000) return
        lastToastAt = now
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
