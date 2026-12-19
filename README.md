<p align="center">
  <img src="docs/logo.png" width="120" alt="FeedBlock logo">
</p>

<h1 align="center">FeedBlock</h1>

<p align="center">
  <b>Instagram without the endless scroll.</b><br>
  A free, open-source Android app that blocks Instagram Reels and the Explore feed,<br>
  and leaves everything else in Instagram working.
</p>

<p align="center">
  <a href="https://github.com/axitpatel1310/feedblock/releases/latest/download/FeedBlock.apk"><b>⬇ Download the latest APK</b></a>
</p>

<p align="center">
  <img src="docs/screenshots/welcome.png" width="230" alt="Welcome screen">
  &nbsp;
  <img src="docs/screenshots/home.png" width="230" alt="Home screen with stats">
  &nbsp;
  <img src="docs/screenshots/privacy.png" width="230" alt="How FeedBlock works">
</p>

---

## What it does

| You open… | FeedBlock |
|---|---|
| The **Reels** tab | Sends you back to your home feed |
| A **reel** anywhere (feed, DMs, profiles) | Closes it |
| The **Search** tab | Hides the Explore grid. The search bar still works, so you can find people |
| *(optional)* The whole Search tab | Sends you back to your home feed |

Your feed, Stories, DMs, posting and profiles all keep working.

## Private by design

- **No internet permission.** The app can't send anything anywhere.
- **No ads, no account, no tracking, no analytics.**
- It looks only at the *names* of Instagram's on-screen parts (like the Reels tab), never at your messages.
- Open source under the MIT license, so anyone can check the code.

## Install

1. Download **[FeedBlock.apk](https://github.com/axitpatel1310/feedblock/releases/latest/download/FeedBlock.apk)** on your Android phone (Android 8 or newer) and open it. Allow "Install unknown apps" if asked.
2. Open FeedBlock, read how it works, then tap **Turn on FeedBlock**.
3. In Accessibility settings, open **FeedBlock** and switch it on.
4. **Android 13+:** if the switch is greyed out, go to *App info → ⋮ → Allow restricted settings*, then try again. Android does this for every app installed outside the Play Store.
5. On Samsung, Xiaomi or OnePlus phones, set FeedBlock's battery usage to **Unrestricted** so the system doesn't stop it.

## When an Instagram update breaks blocking

Instagram sometimes renames its internal screen parts. Here's how to fix that:

1. In FeedBlock tap **Capture**. Instagram opens.
2. Go to the screen that wasn't blocked, then switch back to FeedBlock.
3. Tap **Share** and paste the text into a [new issue](https://github.com/axitpatel1310/feedblock/issues/new?template=not-blocking.md).

The new names go into [`Ig.kt`](app/src/main/java/com/axit/feedblock/Ig.kt) and a new release follows.

## How it works

FeedBlock is an Android [Accessibility Service](https://developer.android.com/guide/topics/ui/accessibility/service). When Instagram is open, it checks which tab is selected and whether the full-screen Reels player is showing:

- **Reels:** taps the Home tab, or presses Back for a reel opened elsewhere.
- **Explore:** draws a panel over the grid, between the search bar and the bottom tabs. The panel goes away while you're typing a search or looking at results.

```
app/src/main/java/com/axit/feedblock/
  Ig.kt              Instagram screen detection (view IDs)  ← update after Instagram changes
  BlockerService.kt  the accessibility service: back/home actions, Explore overlay
  Screens.kt         onboarding + home screen (Jetpack Compose)
  Components.kt      UI building blocks
  Theme.kt           colours
  Prefs.kt           settings and stats
```

## Build it yourself

You don't need Android Studio. Fork the repo, and GitHub Actions builds an APK on every push (see the **Actions** tab, artifact `FeedBlock-apk`).

Locally, with JDK 17 and the Android SDK:

```bash
gradle assembleRelease
```

Releases are created by pushing a tag like `v1.0.1`.

## Contributing

Issues and pull requests are welcome, especially new Instagram view IDs after an update.

## License

[MIT](LICENSE) © 2026 Axit Patel

FeedBlock is not affiliated with, endorsed by or sponsored by Instagram or Meta.
