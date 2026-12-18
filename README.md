# FeedBlock

An Android app that blocks **Instagram Reels** and the **Explore feed** (the grid on the Search tab). Your home feed, Stories, DMs, profiles and search all keep working.

## How it works

FeedBlock is an Accessibility Service. It reads Instagram's screen layout (view IDs only, not your messages) and:

| You open… | FeedBlock does |
|---|---|
| The Reels tab | Taps the Home tab for you |
| A reel anywhere (feed, DMs, profile) | Presses Back |
| The Search tab, Explore grid | Covers the grid with a dark panel. The search bar above stays usable |
| The Search tab with "Block the whole Search tab" on | Taps the Home tab |

It runs only on your phone, needs no internet permission and sends nothing anywhere.

## Get the APK (no Android Studio needed)

GitHub builds it for free in the cloud:

1. Create a new **private** repo on GitHub, e.g. `feedblock`.
2. Upload this whole folder, keeping the hidden `.github` folder. Either drag-and-drop it on the repo's web page, or:
   ```bash
   cd FeedBlock
   git init && git add . && git commit -m "FeedBlock"
   git branch -M main
   git remote add origin https://github.com/<you>/feedblock.git
   git push -u origin main
   ```
3. Open the repo's **Actions** tab and wait about 3–5 minutes for "Build APK" to turn green.
4. Open the repo's **Releases** page on your phone and download `FeedBlock.apk`.

Every later push to `main` builds a new APK. These builds use GitHub's default debug key, which can change between builds. If Android refuses to install an update, uninstall FeedBlock first and then turn it on again in Accessibility.

## Install & turn on

1. Open `FeedBlock.apk` and allow "Install unknown apps" for your browser/Files app when Android asks.
2. Open FeedBlock and tap **Open Accessibility settings**, then **FeedBlock**, and turn it **On**.
3. **Android 13+:** if the switch is greyed out ("Restricted setting"), go back to FeedBlock, tap **Open FeedBlock app info**, then ⋮ (top right) → **Allow restricted settings**, and repeat step 2. Android does this for every app not installed from the Play Store.
4. On Samsung/Xiaomi/OnePlus phones, set FeedBlock's battery usage to **Unrestricted** so the system doesn't kill it.

## When Instagram updates and blocking stops

Instagram sometimes renames its internal view IDs.

1. In FeedBlock, tap **Capture Instagram screen**. Instagram opens.
2. Go to the screen that isn't being blocked (Reels or Search), wait a second and come back to FeedBlock.
3. Tap **Share capture** and send the text to Claude (or read it yourself).
4. Add the new ID to the right list in `app/src/main/java/com/axit/feedblock/Ig.kt`, push, and install the new APK.

The capture lists view types, IDs and button labels. It leaves out the text on screen.

## Files

```
app/src/main/java/com/axit/feedblock/
  Ig.kt              – Instagram view IDs + screen detection  ← edit this after IG updates
  BlockerService.kt  – the accessibility service (back/home actions, Explore overlay)
  MainActivity.kt    – settings screen
  Prefs.kt           – saved settings
.github/workflows/build-apk.yml – cloud build

```
