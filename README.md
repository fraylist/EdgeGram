<div align="center">
  <a href="https://github.com/fraylist/EdgeGram/releases/latest">
    <img src="docs/screenshots/hero.png" alt="EdgeGram — an unofficial Telegram client for Android" width="100%">
  </a>

  <p>
    <a href="https://github.com/fraylist/EdgeGram/releases/latest"><img src="https://img.shields.io/badge/Download-latest%20release-38bdf8?style=for-the-badge&logo=android&logoColor=white" alt="Download the latest release"></a>
    &nbsp;
    <a href="#whats-new-in-build-33"><img src="https://img.shields.io/badge/What%27s%20new-build%2033-0f172a?style=for-the-badge" alt="What's new in build 33"></a>
    &nbsp;
    <a href="https://t.me/EdgeGramOriginal"><img src="https://img.shields.io/badge/Telegram-EdgeGramOriginal-26A5E4?style=for-the-badge&logo=telegram&logoColor=white" alt="EdgeGram on Telegram"></a>
  </p>

  <p>
    <a href="https://github.com/fraylist/EdgeGram/releases/latest"><img src="https://img.shields.io/github/v/release/fraylist/EdgeGram?label=release&color=0969da&style=flat-square" alt="Latest release"></a>
    <a href="https://github.com/fraylist/EdgeGram/releases"><img src="https://img.shields.io/github/downloads/fraylist/EdgeGram/total?label=downloads&color=2da44e&style=flat-square" alt="Total downloads"></a>
    <a href="LICENSE"><img src="https://img.shields.io/github/license/fraylist/EdgeGram?label=license&color=e16f24&style=flat-square" alt="GPL-2.0 license"></a>
    <img src="https://img.shields.io/badge/platform-Android%206%2B-6e7781?style=flat-square" alt="Android 6+">
    <a href="https://github.com/fraylist/EdgeGram/actions/workflows/build.yml"><img src="https://img.shields.io/github/actions/workflow/status/fraylist/EdgeGram/build.yml?label=build&style=flat-square" alt="Build APK"></a>
  </p>
</div>

**EdgeGram** is an unofficial Telegram client for Android, built on Telegram 13.4.6 sources. It adds what the original doesn't: deleted messages that stay in the chat, edit history, ghost mode per chat, and voice transcription without Premium.

The package is `org.telegram.messenger.edgegram`, so it installs **alongside** official Telegram and never replaces it.

## Download

Current release: **[v13.4.6-build33](https://github.com/fraylist/EdgeGram/releases/latest)** · [all releases](https://github.com/fraylist/EdgeGram/releases)

| **arm64** · modern phones | **universal** · older 32-bit phones |
| :---: | :---: |
| [![Download arm64](https://img.shields.io/badge/Download_arm64-38bdf8?style=for-the-badge&logo=android&logoColor=white)](https://github.com/fraylist/EdgeGram/releases/latest) | [![Download universal](https://img.shields.io/badge/Download_universal-64748b?style=for-the-badge&logo=android&logoColor=white)](https://github.com/fraylist/EdgeGram/releases/latest) |
| ~45 MB · recommended | ~95 MB · compatibility fallback |

Install: download the APK → allow installs from unknown sources → open EdgeGram and sign in. The app checks for updates itself: **Settings → EdgeGram → Tools → Check for updates**. Every release ships `SHA256SUMS.txt` and `CERTIFICATES.txt`, so you can verify the file before installing.

## What's new in build 33

- 🎙 **Transcription button on voice messages.** Accounts without Premium get a `→A` button in voice bubbles. Tap it and the transcript opens right in the bubble; tap again to collapse it. Off by default: enable it in **Settings → EdgeGram → Tools → Transcription button on voice**, and set up a speech API key (Groq or any OpenAI-compatible service).
- 👻 **Ghost per chat.** Pick chats in **Ghost mode → Ghost in selected chats** and your read receipts and "typing" status are never sent there — independently of the global switches, even after you reply. Secret chats are excluded.
- 🔗 **FAQ tiles work again.** The "Channel" and "Chat" tiles at the top of the FAQ open the EdgeGram channel and chat inside the app.
- 📱 **iOS-style input panel in groups.** Text now starts right after the "Send as…" avatar, the same as in private chats.
- 🛡 **No endless spinner on deleted media.** If media wasn't saved before the message was deleted, a clear notice is shown instead.

## See it in action

| <img src="docs/screenshots/ghost-mode.png" width="250" alt="Ghost mode screen"> | <img src="docs/screenshots/tools.png" width="250" alt="EdgeGram Tools screen"> | <img src="docs/screenshots/whats-new.png" width="250" alt="What's new screen"> |
| :---: | :---: | :---: |
| **👻 Ghost mode**<br>Global switches plus a separate per-chat ghost list. | **🎙 Voice transcription**<br>The button and other tools live in EdgeGram → Tools. | **📰 What's new**<br>Every build explains what changed in plain language. |

## Features

| | |
| :--- | :--- |
| **🗑 Deleted messages**<br>Messages deleted by the other side stay in the chat, marked **deleted** with a colored stripe. The mark can be any text or emoji, in any color. Unread deleted messages show as a grey counter in the chat list and fade once you open the chat. | **✏️ Edit history**<br>Long-press an edited message → **Edit history** to see earlier versions. In "All deleted" the changes are highlighted: removed text is red and struck through, added text is green. |
| **👻 Ghost mode**<br>Don't send read receipts, hide "typing", stay offline. **Read on action** moves your read status only when you actually reply. With **Always offline** on, your profile avoids showing "online" too. | **👤 Ghost per chat**<br>Choose chats where no read receipts or "typing" status are sent, regardless of the global switches — even after you reply. |
| **📥 Deleted media**<br>Photos, videos, video notes, voice messages and files can be pre-downloaded (on Wi-Fi by default) and kept when the message disappears. Pick what to save, Wi-Fi or any network, and the file size limit in **Spy mode**. If media wasn't saved before deletion, a clear message is shown instead of an endless loader. | **🕵️ Spy mode**<br>**Hidden from me**: deleted messages and edits across all chats. Keep deleted channels and groups (read-only), and remember the last exact online time while it's hidden. |
| **🕶 Hidden mode**<br>A decoy passcode, invisible accounts, and chats protected by fingerprint. | **🎨 Customization**<br>Deleted-message mark (text or emoji and color), app icons, sticker size, iOS-style input panel, snowflakes, corner radius, and collapsible settings groups. **EdgeGram Glass** adds adjustable panel opacity, blur, highlight, a live preview and translucent message bubbles for dark and light themes — the iOS-style input panel, the EdgeGram settings menu and its cards use the same glass. Settings search understands Russian and English. |
| **📚 Deleted history**<br>The **All deleted** screen has search, filters for deleted messages / edits / media and day grouping; tap a result to jump to the message. **Diary in HTML** exports everything as one file, with edits shown as before → after. | **🎙 Voice transcription**<br>The `→A` button appears on voice messages for accounts without Premium (off by default). Uses your own Groq or any OpenAI-compatible API key; native Premium transcription works as before. |
| **🚫 Less noise**<br>Ads are off; your phone number, stories and Premium suggestions can be hidden. Silent stories, send without sound, and other small things that make the app yours. | **🆕 Updates and backup**<br>A plain-language changelog on every build, an in-app update check, and export/import of all EdgeGram settings (API keys are never exported). |

## Install

1. **Download the APK.** Pick `arm64` for a modern phone; `universal` is for older 32-bit devices.
2. **Allow installs from unknown sources** for the app you use to open the file.
3. **Open EdgeGram and sign in.** Official Telegram stays installed; both apps work independently.

## Verify the APK

- Source code is open under **GPL-2.0**; releases are built from the tagged source in GitHub Actions.
- Signer: **CN=EdgeGram**
- Certificate SHA-256: `5a85ecbaafba76b8954c4e188d9a12d8dbde5f90f266f9101a267680f65ff54b`
- APK hashes: `SHA256SUMS.txt` and `CERTIFICATES.txt` next to every release.

## Build from source

You need JDK 17, Android SDK, and Gradle 9.9.2 (the wrapper is included).

```bash
git clone --recursive https://github.com/fraylist/EdgeGram.git
cd EdgeGram
./gradlew :TMessagesProj_App:assembleAfatRelease -PedgeAbi=arm64-v8a
```

The APK appears in `TMessagesProj_App/build/outputs/apk/afat/release/app.apk`. On Windows use `gradlew.bat` instead of `./gradlew`.

## FAQ

**Is this an official Telegram client?** No. EdgeGram is an unofficial fork and is not affiliated with Telegram.

**Can I install it next to Telegram?** Yes. It uses a different package name, so both apps live side by side.

**Will the other person know I kept a deleted message?** No. Everything is stored on your phone only.

**Are deleted photos, videos and voice messages kept?** Yes — if they were pre-downloaded before deletion. Configure this in Spy mode; otherwise EdgeGram shows a clear notice that the media is no longer available.

**Do I need Premium for voice transcription?** No. Use your own speech API key; the transcription button is off by default and lives in Settings → EdgeGram → Tools.

**Why isn't it on Google Play?** Third-party Telegram clients are not distributed there. Updates come straight from GitHub via the in-app updater.

**Which Telegram version is it based on?** Telegram for Android 13.4.6.

## Contact

- Channel: [@EdgeGramOriginal](https://t.me/EdgeGramOriginal)
- Author: [@fru2nyanya](https://t.me/fru2nyanya)
- Bugs and ideas: [Issues](https://github.com/fraylist/EdgeGram/issues) · [Discussions](https://github.com/fraylist/EdgeGram/discussions)
- Mirror: [gitlab.com/fraylist/edgegram](https://gitlab.com/fraylist/edgegram)

## License

GPL-2.0. The project is based on Telegram for Android source code (GPL-2.0); original authorship is preserved. "Telegram" is a trademark of Telegram FZ-LLC. EdgeGram is unofficial and not affiliated with Telegram.
