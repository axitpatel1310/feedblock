package com.axit.feedblock

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

const val REPO_URL = "https://github.com/axitpatel1310/feedblock"

fun isServiceEnabled(context: Context): Boolean {
    val me = ComponentName(context, BlockerService::class.java)
    val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        ?: return false
    return enabled.split(':').any { ComponentName.unflattenFromString(it) == me }
}

fun Context.startSafely(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // Nothing on this phone can open it; ignore.
    }
}

fun Context.openAccessibilitySettings() =
    startSafely(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

fun Context.openAppInfo() =
    startSafely(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))

fun Context.openUrl(url: String) =
    startSafely(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

fun Context.appVersion(): String =
    try {
        packageManager.getPackageInfo(packageName, 0).versionName ?: ""
    } catch (e: Exception) {
        ""
    }
