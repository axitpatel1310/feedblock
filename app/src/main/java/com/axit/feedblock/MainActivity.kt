package com.axit.feedblock

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import java.io.File

class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var serviceStatus: TextView
    private lateinit var enableButton: Button
    private lateinit var restrictedHint: TextView
    private lateinit var stats: TextView
    private lateinit var captureText: TextView
    private lateinit var shareButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        setContentView(buildUi())
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun buildUi(): View {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(32))
        }

        col.addView(TextView(this).apply {
            text = "FeedBlock"
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
        })
        col.addView(TextView(this).apply {
            text = "Blocks Instagram Reels and the Explore feed. Everything else in Instagram keeps working."
            textSize = 15f
            setPadding(0, dp(4), 0, dp(16))
        })

        // --- Service status
        col.addView(header("1. Turn it on"))
        serviceStatus = TextView(this).apply { textSize = 16f }
        col.addView(serviceStatus)
        enableButton = Button(this).apply {
            text = "Open Accessibility settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        col.addView(enableButton)
        restrictedHint = TextView(this).apply {
            text = "Greyed out or \"Restricted setting\"? Tap below, then ⋮ (top right) → " +
                "\"Allow restricted settings\", and try again."
            textSize = 13f
            setTextColor(Color.DKGRAY)
        }
        col.addView(restrictedHint)
        col.addView(Button(this).apply {
            text = "Open FeedBlock app info"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")),
                )
            }
        })

        // --- What to block
        col.addView(header("2. What to block"))
        col.addView(Switch(this).apply {
            text = "Block Reels"
            textSize = 16f
            isChecked = prefs.blockReels
            setOnCheckedChangeListener { _, on -> prefs.blockReels = on }
        })
        val exploreSwitch = Switch(this).apply {
            text = "Block the Explore feed"
            textSize = 16f
            isChecked = prefs.blockExplore
        }
        col.addView(exploreSwitch)

        val group = RadioGroup(this).apply { setPadding(dp(16), 0, 0, 0) }
        val keepSearch = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Hide only the Explore grid (search still works)"
        }
        val wholeTab = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Block the whole Search tab"
        }
        group.addView(keepSearch)
        group.addView(wholeTab)
        group.check(if (prefs.blockWholeSearchTab) wholeTab.id else keepSearch.id)
        group.setOnCheckedChangeListener { _, checkedId -> prefs.blockWholeSearchTab = checkedId == wholeTab.id }
        col.addView(group)

        fun syncGroup(on: Boolean) {
            for (i in 0 until group.childCount) group.getChildAt(i).isEnabled = on
        }
        syncGroup(exploreSwitch.isChecked)
        exploreSwitch.setOnCheckedChangeListener { _, on ->
            prefs.blockExplore = on
            syncGroup(on)
        }

        // --- Stats
        col.addView(header("Stats"))
        stats = TextView(this).apply { textSize = 15f }
        col.addView(stats)

        // --- Troubleshooting
        col.addView(header("If Instagram updates and blocking stops"))
        col.addView(TextView(this).apply {
            text = "Tap Capture, switch to Instagram and open the Reels or Search tab, then come back here. " +
                "Share the capture with Claude so the view IDs in Ig.kt can be updated."
            textSize = 13f
            setTextColor(Color.DKGRAY)
        })
        col.addView(Button(this).apply {
            text = "Capture Instagram screen"
            setOnClickListener {
                File(filesDir, Prefs.CAPTURE_FILE).delete()
                prefs.captureRequested = true
                val launch = packageManager.getLaunchIntentForPackage(Ig.PKG)
                if (launch != null) startActivity(launch)
                refresh()
            }
        })
        shareButton = Button(this).apply {
            text = "Share capture"
            setOnClickListener {
                val f = File(filesDir, Prefs.CAPTURE_FILE)
                if (!f.exists()) return@setOnClickListener
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, f.readText())
                }
                startActivity(Intent.createChooser(send, "Share capture"))
            }
        }
        col.addView(shareButton)
        captureText = TextView(this).apply {
            textSize = 10f
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
        }
        col.addView(captureText)

        return ScrollView(this).apply { addView(col) }
    }

    private fun header(t: String) = TextView(this).apply {
        text = t
        textSize = 18f
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(20), 0, dp(6))
    }

    private fun refresh() {
        val on = serviceEnabled()
        serviceStatus.text = if (on) "✅ FeedBlock is ON" else "❌ FeedBlock is OFF. Turn it on under Accessibility → FeedBlock."
        serviceStatus.setTextColor(if (on) Color.rgb(20, 130, 60) else Color.rgb(190, 40, 40))
        enableButton.text = if (on) "Accessibility settings" else "Open Accessibility settings"
        restrictedHint.visibility = if (on) View.GONE else View.VISIBLE

        stats.text = "Times blocked: ${prefs.blockCount}\nLast Instagram screen seen: ${prefs.lastScreen}"

        val f = File(filesDir, Prefs.CAPTURE_FILE)
        when {
            f.exists() -> {
                captureText.text = f.readText().take(20000)
                shareButton.visibility = View.VISIBLE
            }
            prefs.captureRequested -> {
                captureText.text = "Waiting… open Instagram to capture its screen."
                shareButton.visibility = View.GONE
            }
            else -> {
                captureText.text = ""
                shareButton.visibility = View.GONE
            }
        }
    }

    private fun serviceEnabled(): Boolean {
        val me = ComponentName(this, BlockerService::class.java)
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        return enabled.split(':').any {
            ComponentName.unflattenFromString(it)?.let { c -> c == me } ?: false
        }
    }
}
