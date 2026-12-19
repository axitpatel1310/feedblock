package com.axit.feedblock

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.io.File
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// ======================================================================== Onboarding

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    OnboardingContent(page = page, onNext = { page = 1 }, onBack = { page = 0 }, onAgree = onFinish)
}

@Composable
fun OnboardingContent(page: Int, onNext: () -> Unit, onBack: () -> Unit, onAgree: () -> Unit) {
    Scaffold(containerColor = FbColors.Background) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(horizontal = 24.dp, vertical = 20.dp)) {
            PageDots(count = 2, current = page)

            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { it / 4 } + fadeOut())
                    }
                },
                modifier = Modifier.weight(1f),
                label = "onboardingPage",
            ) { p ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 28.dp, bottom = 16.dp)) {
                    if (p == 0) WelcomePage() else PrivacyPage()
                }
            }

            if (page == 0) {
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    Text("Get started", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                Button(onClick = onAgree, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    Text("I understand, continue", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
            }
        }
    }
}

@Composable
private fun WelcomePage() {
    Box(contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(150.dp)
                .background(Brush.radialGradient(listOf(FbColors.Coral.copy(alpha = 0.22f), Color.Transparent))),
        )
        Image(painterResource(R.drawable.ic_logo), contentDescription = null, modifier = Modifier.size(96.dp))
    }
    Spacer(Modifier.height(12.dp))
    Text("FeedBlock", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Text(
        "Instagram without the endless scroll.",
        style = MaterialTheme.typography.titleMedium,
        color = FbColors.TextMuted,
    )
    Spacer(Modifier.height(24.dp))
    FeatureRow(Icons.Filled.PlayArrow, "Reels, blocked", "The Reels tab and any reel you open get closed for you.")
    FeatureRow(Icons.Filled.Search, "Explore feed, hidden", "The suggested-posts grid disappears. Searching for people still works.")
    FeatureRow(Icons.Filled.Check, "Everything else stays", "Your feed, Stories, DMs and posting work as usual.")
    FeatureRow(Icons.Filled.Lock, "Free and private", "Open source. No ads, no account, no internet access.")
}

@Composable
private fun PrivacyPage() {
    IconBadge(Icons.Filled.Lock, tint = FbColors.Coral, bg = FbColors.CoralSoft, size = 56)
    Spacer(Modifier.height(20.dp))
    Text("How FeedBlock works", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    Text(
        "FeedBlock uses Android's Accessibility Service. It lets FeedBlock see which screen of the " +
            "Instagram app is open, so it can close Reels and cover the Explore grid.",
        style = MaterialTheme.typography.bodyLarge,
        color = FbColors.Text,
    )
    Spacer(Modifier.height(20.dp))
    Panel {
        Row(verticalAlignment = Alignment.Top) {
            IconBadge(Icons.Filled.Search, size = 32)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("What it looks at", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "Only the names of Instagram's on-screen parts, like the Reels tab or the search bar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FbColors.TextMuted,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.Top) {
            IconBadge(Icons.Filled.Lock, tint = FbColors.Good, bg = FbColors.GoodBg, size = 32)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("What it never does", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "Read your messages, collect personal data, or send anything off your phone. " +
                        "FeedBlock has no internet permission at all.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FbColors.TextMuted,
                )
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Text(
        "You can switch it off at any time in Settings → Accessibility.",
        style = MaterialTheme.typography.bodyMedium,
        color = FbColors.TextMuted,
    )
}

// ======================================================================== Home

/** Everything the home screen shows, so it can be rendered without a phone (see screenshot tests). */
data class HomeState(
    val enabled: Boolean,
    val today: Int,
    val week: List<Int>,
    val weekLabels: List<String>,
    val total: Int,
    val reelsTotal: Int,
    val exploreTotal: Int,
    val lastScreen: String,
    val captureReady: Boolean,
    val captureWaiting: Boolean,
    val version: String,
)

class HomeActions(
    val onTurnOn: () -> Unit = {},
    val onAppInfo: () -> Unit = {},
    val onCapture: () -> Unit = {},
    val onShare: () -> Unit = {},
    val onReport: () -> Unit = {},
    val onSource: () -> Unit = {},
)

@Composable
fun HomeScreen(prefs: Prefs, tick: Int) {
    val context = LocalContext.current
    val captureFile = File(context.filesDir, Prefs.CAPTURE_FILE)

    // Re-read whenever the activity resumes (tick changes).
    val state = remember(tick) {
        val now = LocalDate.now()
        HomeState(
            enabled = isServiceEnabled(context),
            today = prefs.todayBlocks,
            week = prefs.lastDays(7),
            weekLabels = (6 downTo 0).map {
                if (it == 0) "Today" else now.minusDays(it.toLong()).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            },
            total = prefs.totalBlocks,
            reelsTotal = prefs.reelsBlocks,
            exploreTotal = prefs.exploreBlocks,
            lastScreen = prefs.lastScreen,
            captureReady = captureFile.exists(),
            captureWaiting = prefs.captureRequested,
            version = context.appVersion(),
        )
    }

    var reels by remember { mutableStateOf(prefs.blockReels) }
    var explore by remember { mutableStateOf(prefs.blockExplore) }
    var wholeTab by remember { mutableStateOf(prefs.blockWholeSearchTab) }

    HomeContent(
        state = state,
        reels = reels,
        explore = explore,
        wholeTab = wholeTab,
        onReels = { reels = it; prefs.blockReels = it },
        onExplore = { explore = it; prefs.blockExplore = it },
        onWholeTab = { wholeTab = it; prefs.blockWholeSearchTab = it },
        actions = HomeActions(
            onTurnOn = { context.openAccessibilitySettings() },
            onAppInfo = { context.openAppInfo() },
            onCapture = {
                captureFile.delete()
                prefs.captureRequested = true
                context.packageManager.getLaunchIntentForPackage(Ig.PKG)?.let { context.startSafely(it) }
            },
            onShare = {
                if (captureFile.exists()) {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "FeedBlock capture")
                        putExtra(Intent.EXTRA_TEXT, captureFile.readText())
                    }
                    context.startSafely(Intent.createChooser(send, "Share capture"))
                }
            },
            onReport = { context.openUrl("$REPO_URL/issues/new?template=not-blocking.md") },
            onSource = { context.openUrl(REPO_URL) },
        ),
    )
}

@Composable
fun HomeContent(
    state: HomeState,
    reels: Boolean,
    explore: Boolean,
    wholeTab: Boolean,
    onReels: (Boolean) -> Unit,
    onExplore: (Boolean) -> Unit,
    onWholeTab: (Boolean) -> Unit,
    actions: HomeActions,
) {
    Scaffold(containerColor = FbColors.Background) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_logo), contentDescription = null, modifier = Modifier.size(36.dp))
                Spacer(Modifier.width(12.dp))
                Text("FeedBlock", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            StatusHero(state.enabled, reels, explore, actions)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Today", state.today, Modifier.weight(1f), highlight = true)
                StatTile("This week", state.week.sum(), Modifier.weight(1f))
                StatTile("All time", state.total, Modifier.weight(1f))
            }

            Panel {
                SectionTitle("Last 7 days")
                WeekChart(values = state.week, labels = state.weekLabels)
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = FbColors.SurfaceHigh)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    LegendItem(FbColors.Coral, "Reels closed", state.reelsTotal)
                    LegendItem(FbColors.Periwinkle, "Explore hidden", state.exploreTotal)
                }
            }

            Panel {
                SectionTitle("What to block")
                ToggleRow(
                    icon = Icons.Filled.PlayArrow,
                    title = "Reels",
                    subtitle = "The Reels tab and any reel you open",
                    checked = reels,
                    onChange = onReels,
                )
                HorizontalDivider(color = FbColors.SurfaceHigh, modifier = Modifier.padding(vertical = 4.dp))
                ToggleRow(
                    icon = Icons.Filled.Search,
                    title = "Explore feed",
                    subtitle = "The suggested-posts grid on the Search tab",
                    checked = explore,
                    onChange = onExplore,
                )
                AnimatedVisibility(visible = explore) {
                    Row(
                        modifier = Modifier.selectableGroup().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ModeCard(
                            title = "Hide the grid",
                            subtitle = "Search for people still works",
                            selected = !wholeTab,
                            modifier = Modifier.weight(1f),
                        ) { onWholeTab(false) }
                        ModeCard(
                            title = "Block the tab",
                            subtitle = "No Search tab at all",
                            selected = wholeTab,
                            modifier = Modifier.weight(1f),
                        ) { onWholeTab(true) }
                    }
                }
            }

            Panel {
                SectionTitle("Not blocking something?")
                Text(
                    "Instagram updates sometimes rename the parts FeedBlock looks for. Tap Capture, " +
                        "open the screen that wasn't blocked, then come back and share it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FbColors.TextMuted,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        state.captureReady -> "✓ Capture ready to share."
                        state.captureWaiting -> "Waiting… open Instagram to capture its screen."
                        else -> "Last Instagram screen seen: ${state.lastScreen}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = FbColors.Periwinkle,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = actions.onCapture) { Text("Capture") }
                    if (state.captureReady) {
                        Button(onClick = actions.onShare) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Share")
                        }
                    }
                    TextButton(onClick = actions.onReport) { Text("Report an issue") }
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
                TextButton(onClick = actions.onSource) { Text("Source code on GitHub") }
                if (state.version.isNotBlank()) {
                    Text("Version ${state.version}", style = MaterialTheme.typography.labelSmall, color = FbColors.TextMuted)
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text("$value", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = FbColors.TextMuted)
    }
}

@Composable
private fun StatusHero(enabled: Boolean, reels: Boolean, explore: Boolean, actions: HomeActions) {
    var showHelp by remember { mutableStateOf(false) }

    Panel(color = if (enabled) FbColors.GoodBg else FbColors.BadBg) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            StatusEmblem(enabled, if (enabled) Icons.Filled.CheckCircle else Icons.Filled.Warning)
            Spacer(Modifier.height(8.dp))
            Text(
                if (enabled) "Protection is on" else "Protection is off",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                when {
                    !enabled -> "Turn on FeedBlock in Accessibility settings to start blocking."
                    reels && explore -> "Reels and the Explore feed are blocked."
                    reels -> "Reels are blocked."
                    explore -> "The Explore feed is blocked."
                    else -> "Nothing is selected to block."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = FbColors.TextMuted,
                textAlign = TextAlign.Center,
            )
        }

        if (!enabled) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = actions.onTurnOn, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Turn on FeedBlock", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "In Accessibility, open FeedBlock (it may be under \"Downloaded apps\" or \"Installed apps\") and switch it on.",
                style = MaterialTheme.typography.bodySmall,
                color = FbColors.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = { showHelp = !showHelp }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Switch greyed out?")
            }
            AnimatedVisibility(visible = showHelp) {
                Column {
                    Text(
                        "Android protects this setting for apps installed outside the Play Store. Open App info, " +
                            "tap ⋮ in the top corner, choose \"Allow restricted settings\", then try again.",
                        style = MaterialTheme.typography.bodySmall,
                        color = FbColors.TextMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = actions.onAppInfo) { Text("Open App info") }
                }
            }
        }
    }
}
