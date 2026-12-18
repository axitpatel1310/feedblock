package com.axit.feedblock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {

    /** Bumped on every resume so the screen re-reads service status and stats. */
    private var resumeTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        setContent {
            FeedBlockTheme {
                var onboarded by remember { mutableStateOf(prefs.onboardingDone) }
                if (!onboarded) {
                    OnboardingScreen(onFinish = {
                        prefs.onboardingDone = true
                        onboarded = true
                    })
                } else {
                    HomeScreen(prefs = prefs, tick = resumeTick)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeTick++
    }
}
