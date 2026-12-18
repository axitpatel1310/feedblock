package com.axit.feedblock

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.io.File

// ---------------------------------------------------------------- Onboarding

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(containerColor = FbColors.Background) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            if (page == 0) WelcomePage(onNext = { page = 1 }) else PrivacyPage(onAgree = onFinish, onBack = { page = 0 })
        }
    }
}

@Composable
private fun WelcomePage(onNext: () -> Unit) {
    Image(painterResource(R.drawable.ic_logo), contentDescription = null, modifier = Modifier.size(88.dp))
    Spacer(Modifier.height(20.dp))
    Text("FeedBlock", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
    Text(
        "Instagram without the endless scroll.",
        style = MaterialTheme.typography.titleMedium,
        color = FbColors.TextMuted,
    )
    Spacer(Modifier.height(28.dp))
    FeatureRow(Icons.Filled.PlayArrow, "Reels, blocked", "The Reels tab and any reel you open get closed for you.")
    FeatureRow(Icons.Filled.Search, "Explore feed, hidden", "The suggested-posts grid disappears. Searching for people still works.")
    FeatureRow(Icons.Filled.Check, "Everything else stays", "Your feed, Stories, DMs and posting work as usual.")
    FeatureRow(Icons.Filled.Lock, "Free and private", "Open source. No ads, no account, no internet access.")
    Spacer(Modifier.height(32.dp))
    Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(52.dp)) {
        Text("Get started", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun PrivacyPage(onAgree: () -> Unit, onBack: () -> Unit) {
    IconBadge(Icons.Filled.Lock, tint = FbColors.Coral)
    Spacer(Modifier.height(20.dp))
    Text("How FeedBlock works", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(16.dp))
    Text(
        "FeedBlock uses Android's Accessibility Service. It lets FeedBlock see which screen of the " +
            "Instagram app is open, so it can close Reels and cover the Explore grid.",
        style = MaterialTheme.typography.bodyLarge,
    )
    Spacer(Modifier.height(16.dp))
    Panel {
        Text("What it looks at", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(
            "Only the names of Instagram's on-screen parts, like the Reels tab or the search bar.",
            style = MaterialTheme.typography.bodyMedium,
            color = FbColors.TextMuted,
        )
        Spacer(Modifier.height(12.dp))
        Text("What it never does", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(
            "Read your messages, collect personal data, or send anything off your phone. " +
                "FeedBlock has no internet permission at all.",
            style = MaterialTheme.typography.bodyMedium,
            color = FbColors.TextMuted,
        )
    }
    Spacer(Modifier.height(12.dp))
    Text(
        "You can switch it off at any time in Settings → Accessibility.",
        style = MaterialTheme.typography.bodyMedium,
        color = FbColors.TextMuted,
    )
    Spacer(Modifier.height(28.dp))
    Button(onClick = onAgree, modifier = Modifier.fillMaxWidth().height(52.dp)) {
        Text("I understand, continue", style = MaterialTheme.typography.titleMedium)
    }
    TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
}

// ---------------------------------------------------------------- Home

@Composable
fun HomeScreen(prefs: Prefs, tick: Int) {
    val context = LocalContext.current

    // Re-read whenever the activity resumes (tick changes).
    val enabled = remember(tick) { isServiceEnabled(context) }
    val today = remember(tick) { prefs.todayBlocks }
    val total = remember(tick) { prefs.totalBlocks }
    val lastScreen = remember(tick) { prefs.lastScreen }
    val captureFile = File(context.filesDir, Prefs.CAPTURE_FILE)
    val captureReady = remember(tick) { captureFile.exists() }
    val captureWaiting = remember(tick) { prefs.captureRequested }

    var reels by remember { mutableStateOf(prefs.blockReels) }
    var explore by remember { mutableStateOf(prefs.blockExplore) }
    var wholeTab by remember { mutableStateOf(prefs.blockWholeSearchTab) }

    Scaffold(containerColor = FbColors.Background) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_logo), contentDescription = null, modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(12.dp))
                Text("FeedBlock", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            StatusCard(enabled = enabled, reels = reels, explore = explore)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Blocked today", today, Modifier.weight(1f))
                StatTile("Blocked in total", total, Modifier.weight(1f))
            }

            Panel {
                SectionTitle("What to block")
                ToggleRow(
                    icon = Icons.Filled.PlayArrow,
                    title = "Reels",
                    subtitle = "The Reels tab and any reel you open",
                    checked = reels,
                    onChange = { reels = it; prefs.blockReels = it },
                )
                HorizontalDivider(color = FbColors.SurfaceHigh)
                ToggleRow(
                    icon = Icons.Filled.Search,
                    title = "Explore feed",
                    subtitle = "The suggested-posts grid on the Search tab",
                    checked = explore,
                    onChange = { explore = it; prefs.blockExplore = it },
                )
                if (explore) {
                    Column(Modifier.selectableGroup().padding(start = 40.dp)) {
                        ChoiceOption("Hide the grid, keep search working", selected = !wholeTab) {
                            wholeTab = false; prefs.blockWholeSearchTab = false
                        }
                        ChoiceOption("Block the whole Search tab", selected = wholeTab) {
                            wholeTab = true; prefs.blockWholeSearchTab = true
                        }
                    }
                }
            }

            Panel {
                SectionTitle("Not blocking something?")
                Text(
                    "Instagram updates sometimes rename the parts FeedBlock looks for. Tap Capture, " +
                        "open the screen that wasn't blocked, come back here and share the capture in a GitHub issue.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FbColors.TextMuted,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    when {
                        captureReady -> "Capture ready."
                        captureWaiting -> "Waiting… open Instagram to capture its screen."
                        else -> "Last Instagram screen seen: $lastScreen"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = FbColors.Periwinkle,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = {
                        captureFile.delete()
                        prefs.captureRequested = true
                        context.packageManager.getLaunchIntentForPackage(Ig.PKG)?.let { context.startSafely(it) }
                    }) { Text("Capture") }
                    if (captureReady) {
                        Button(onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "FeedBlock capture")
                                putExtra(Intent.EXTRA_TEXT, captureFile.readText())
                            }
                            context.startSafely(Intent.createChooser(send, "Share capture"))
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Share")
                        }
                    }
                    TextButton(onClick = { context.openUrl("$REPO_URL/issues/new") }) { Text("Report") }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Free and open source · No ads · No tracking",
                    style = MaterialTheme.typography.bodySmall,
                    color = FbColors.TextMuted,
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = { context.openUrl(REPO_URL) }) { Text("Source code on GitHub") }
                Text(
                    "Version ${context.appVersion()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = FbColors.TextMuted,
                )
            }
        }
    }
}

@Composable
private fun StatusCard(enabled: Boolean, reels: Boolean, explore: Boolean) {
    val context = LocalContext.current
    var showHelp by remember { mutableStateOf(false) }

    Panel(color = if (enabled) FbColors.GoodBg else FbColors.BadBg) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (enabled) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                tint = if (enabled) FbColors.Good else FbColors.Coral,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (enabled) "Protection is on" else "Protection is off",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    when {
                        !enabled -> "Turn on FeedBlock in Accessibility settings."
                        reels && explore -> "Reels and the Explore feed are blocked."
                        reels -> "Reels are blocked."
                        explore -> "The Explore feed is blocked."
                        else -> "Nothing is selected to block."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = FbColors.TextMuted,
                )
            }
        }

        if (!enabled) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { context.openAccessibilitySettings() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FbColors.Coral),
            ) { Text("Turn on FeedBlock", style = MaterialTheme.typography.titleMedium) }
            Spacer(Modifier.height(8.dp))
            Text(
                "In Accessibility, open FeedBlock (it may be under \"Downloaded apps\" or \"Installed apps\") and switch it on.",
                style = MaterialTheme.typography.bodySmall,
                color = FbColors.TextMuted,
            )
            TextButton(onClick = { showHelp = !showHelp }) {
                Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Switch greyed out?")
            }
            if (showHelp) {
                Text(
                    "Android protects this setting for apps installed outside the Play Store. Open App info, " +
                        "tap ⋮ in the top corner, choose \"Allow restricted settings\", then try again.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FbColors.TextMuted,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { context.openAppInfo() }) { Text("Open App info") }
            }
        }
    }
}
