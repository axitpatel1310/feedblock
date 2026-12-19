package com.axit.feedblock

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * Renders FeedBlock's screens to PNG without a phone (Paparazzi).
 * CI runs `gradle :app:recordPaparazziDebug` and publishes the images to the `screenshots` branch.
 */
class ScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        theme = "android:Theme.Material.NoActionBar",
    )

    private val sample = HomeState(
        enabled = true,
        today = 7,
        week = listOf(12, 9, 15, 6, 10, 4, 7),
        weekLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Today"),
        total = 214,
        reelsTotal = 161,
        exploreTotal = 53,
        lastScreen = "Other Instagram screen",
        captureReady = false,
        captureWaiting = false,
        version = "1.1.0",
    )

    private fun tall() = paparazzi.unsafeUpdateConfig(DeviceConfig.PIXEL_5.copy(screenHeight = 3600))

    @Test
    fun home_on() {
        paparazzi.snapshot {
            FeedBlockTheme { HomeContent(sample, true, true, false, {}, {}, {}, HomeActions()) }
        }
    }

    @Test
    fun home_on_full() {
        tall()
        paparazzi.snapshot {
            FeedBlockTheme { HomeContent(sample, true, true, false, {}, {}, {}, HomeActions()) }
        }
    }

    @Test
    fun home_off_full() {
        tall()
        val fresh = sample.copy(enabled = false, today = 0, week = List(7) { 0 }, total = 0, reelsTotal = 0, exploreTotal = 0)
        paparazzi.snapshot {
            FeedBlockTheme { HomeContent(fresh, true, true, true, {}, {}, {}, HomeActions()) }
        }
    }

    @Test
    fun onboarding_welcome() {
        paparazzi.snapshot { FeedBlockTheme { OnboardingContent(0, {}, {}, {}) } }
    }

    @Test
    fun onboarding_privacy() {
        paparazzi.snapshot { FeedBlockTheme { OnboardingContent(1, {}, {}, {}) } }
    }
}
