<div align="center">

<br>

# 🎧 Enmelo

### Your music. Your server. Zero paywalls.

A fast, minimalist, all-in-one audio player.<br>
Music · Podcasts · Audiobooks · Lossless

<br>

![Release](https://img.shields.io/github/v/release/AyanDaw/enmelo?include_prereleases&style=for-the-badge)
![Downloads](https://img.shields.io/github/downloads/AyanDaw/enmelo/total?style=for-the-badge)
![License](https://img.shields.io/github/license/AyanDaw/enmelo?style=for-the-badge)
![Last commit](https://img.shields.io/github/last-commit/AyanDaw/enmelo?style=for-the-badge)
![Platform](https://img.shields.io/badge/platform-Android_8.0+-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack_Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Status](https://img.shields.io/badge/status-working_prototype-orange?style=for-the-badge)
![Price](https://img.shields.io/badge/price-free_forever-brightgreen?style=for-the-badge)

> 📸 *Screenshots*

| Library | Expanded player | Settings |
|:-:|:-:|:-:|
| <img src="docs/screenshots/library.png" width="200"> | <img src="docs/screenshots/expanded.png" width="200"> | <img src="docs/screenshots/settings.png" width="200"> |

</div>

---

## 📑 Table of Contents

1. [Why Enmelo](#-why-enmelo)
2. [What Makes It Different](#-what-makes-it-different)
3. [Already Working](#-already-working)
4. [Version 1 Progress](#-version-1-progress)
5. [Planned Later](#-planned-later)
6. [Servers and Encore](#-servers-and-encore)
7. [Platforms](#-platforms)
8. [Project Status](#-project-status)
9. [Requirements](#-requirements)
10. [Building from Source](#-building-from-source)
11. [Contributing](#-contributing)
12. [FAQ](#-faq)
13. [Credits](#-credits)
14. [License](#-license)

---

## ✨ Why Enmelo

Most players are either too basic or buried under paywalls. Enmelo is the opposite: a rare, feature-rich player that stays **fast and snappy**, looks modern, and never locks features behind a subscription.

| | |
|---|---|
| ⚡ **Fast** | Lightweight core, no laggy heavy UI |
| 🆓 **Free** | No paywall, no ads, ever |
| 🧩 **Modular** | Everything beyond the core is a plugin |
| 🏠 **Yours** | Phone library, downloads and your own server, all in one place |

---

## 🌟 What Makes It Different

Enmelo is not meant to be another basic player. These are the ideas it is built around:

- **Artists are never mixed up.** Albums with several artists, like film songs, are split properly so every artist gets credit, even when file tags are messy.
- **One library, many sources.** Your phone's music, your downloads and your server's library are organised together.
- **Music is only the start.** Podcasts, audiobooks, lofi, BGM and more live in the same app, each with its own tab.
- **Honest shuffle.** Going back goes to the song you actually heard, and nothing repeats within a round.
- **Real black.** A true black theme that lets OLED pixels turn off.
- **For nerds too.** A lossless flag for everyone, and deep file info for those who want it.

---

## ✅ Already Working

The prototype plays the music on your phone. This is what you can do today:

<details>
<summary><b>🎵 Playback</b></summary>

- Lists every song on the phone, with album art, except folders you choose to skip
- Updates itself when music is added or removed
- Keeps playing with the screen off, with controls in the notification
- Pausing fades the sound out over half a second instead of cutting it
- Play modes: in order, shuffle, repeat one. Tap to cycle, or long-press for a menu and slide to pick
- Queue sheet shows what plays next; tap a song to jump to it
- Remembers the last song and shows it in the mini player when you reopen the app

</details>

<details>
<summary><b>👆 Gestures on the album art</b></summary>

| Gesture | What it does |
|---|---|
| Double-tap left or right edge | Skip back or forward (5, 10 or 30 seconds (Editable in Settings)) |
| Keep tapping after a skip | Keeps skipping, with the running total shown on the slider |
| Hold | Plays faster (or slower) until you let go, from 0.10× to 2.00× |
| Swipe up or down | Changes the volume, with an on-screen level |
| Swipe left or right | Next or previous song |

</details>

<details>
<summary><b>🖼️ Interface</b></summary>

- Floating mini player and floating tab bar.
- Pull the mini player down to dismiss it and stop the song.
- Full-screen player with a blurred album-art background
- Accent colour: your phone's colour, or one of four presets
- Settings for the skip and speed gestures, folder skipping and library scan

</details>

---

## 🚀 Version 1 Progress (0.x.x)

The first release does one thing well: **a player that runs great and feels right.** The full decisions behind each feature are in [VISION.md](VISION.md#-v1-scope).

✅ done · 🔨 in progress · 📅 not started

| # | Feature | What you get | Status |
|:-:|---|---|:-:|
| 1 | 🎵 **Queue** | Play next · add to end · add before/after a song · reorder · remove | 🔨 viewing and jumping work |
| 2 | 📂 **Playlists** | Create, rename, delete · one song in many playlists · load into queue | 📅 |
| 3 | 📚 **My Library** | Tabs for playlists, albums, artists, podcasts, audiobooks, with smart multi-artist handling | 🔨 a song list for now |
| 4 | 💎 **Lossless Audio** | FLAC / WAV support · lossless flag · info for nerds | 📅 |
| 5 | 🖤 **Modern Minimalist UI** | Clean, uncluttered, smooth on every phone | 🔨 |
| 6 | 🌗 **True Black & White Themes** | Real black for OLED, not grayish | ✅ follows the phone's screen type |
| 7 | ❤️ **Favourites** | Double tap to favourite any song | 📅 |
| 8 | ⏯️ **Pick Up Where You Left** | Music, podcasts and audiobooks resume exactly where you stopped | 🔨 remembers the song, restarts it (for songs, for audio books it resumes) |
| 9 | 😴 **Sleep Timer** | Stop playback when you want | 📅 |
| 10 | 🔀 **Real Randomizer** | Honest shuffle with no repeats | 🔨 basic shuffle only |

---

## 🗺️ Planned Later

These are on the roadmap, not in v1. Nothing here is a promise of order or date.

<details>
<summary><b>🧠 Playback and smart features</b></summary>

- [ ] Auto playlist mixer, auto playlist continue, and a notification when a playlist ends
- [ ] Auto DJ, smart DJ and similarity-based suggestions
- [ ] Lyrics and karaoke mode
- [ ] Mood and genre tags, with auto playlist-ing like *Moody Monday* and *Freaky Friday*
- [ ] Noise detection through the microphone
- [ ] 200% volume boost, speaker-count channel suggestions, long-listening hearing warnings
- [ ] Equaliser with animated bars and decibel meters

</details>

<details>
<summary><b>📚 Library and content</b></summary>

- [ ] "Newly added" and "Recently fixed" views
- [ ] Collections, lofi, BGM, series, and a possible book reader
- [ ] Duplicate finder with hide and rank
- [ ] Artist data collection, audio device switching etc
- [ ] Local data collection for better suggestions, with easy export and import

</details>

<details>
<summary><b>🎨 Look and feel</b></summary>

- [ ] **Origin Island:** a Dynamic Island style control. It uses the phone's native API when there is one, or lets you place it over your camera cutout when there isn't. Colours included
- [ ] AOD style modes (drive mode, focus calendar mode). They also work on IPS screens, shown as an AOD-like view
- [ ] Light-on-resources liquid glass
- [ ] Redesigned notification, quick shortcuts, home-screen widget
- [ ] Custom themes and templates
- [ ] Character themes: Radha Krishna, Iron Man, Spider-Man and anime favourites

</details>

<details>
<summary><b>🔗 Connected features</b></summary>

- [ ] **Multi-Share:** everyone listens in sync, like watch-together on some anime sites
- [ ] Encore server integration: local universal account, direct wishes, reports and praise
- [ ] Jellyfin plugin, and other servers through plugins

</details>

---

## 🏠 Servers and Encore

Enmelo works on its own with the music on your phone. It can also connect to a server:

- **Encore:** a self-hosted, open-source library server. Enmelo can pull your library from it, send music files to it, and use it for wishes and reports.
- **Jellyfin:** planned as a plugin.
- Other servers can come later through the plugin system.

Encore is its own project, and it is still at the idea stage.

---

## 📱 Platforms

| Platform | Status |
|---|---|
| 🤖 Android | 🔨 In progress |
| 💻 PC | 📅 Planned |
| 📺 Smart Android TV (LG) | 📅 Planned |
| 🎛️ Other music-playing devices | 📅 Planned |

Features that land on one platform are meant to reach the rest.

---

## 🛠️ Project Status

- A **working prototype** plays the music on your phone. Work is now on the [v1 features](#-version-1-progress).
- It is a native Android app written in **Kotlin** with **Jetpack Compose**, using **Media3** for playback.
- It is built by one student in the time left around studies, so there is **no deadline**. It may be a very long project.
- The principles every change follows are in [VISION.md](VISION.md#-principles).

---

## 📋 Requirements

- Android **8.0 (Oreo)** or newer
- Permission to read audio files on the phone (asked on first launch)

---

## 🔧 Building from Source

1. Install a recent version of [Android Studio](https://developer.android.com/studio).
2. Clone the repository:
   ```bash
   git clone https://github.com/AyanDaw/enmelo.git
   ```
3. Open the `enmelo` folder in Android Studio and let Gradle sync.
4. Run it on a phone or emulator that has some music on it.

---

## 🤝 Contributing

Contributions are welcome. Before you start:

1. Read [VISION.md](VISION.md) to see what Enmelo is, and what it is not.
2. Open an issue, or pick an existing one.
3. Work on a branch for that issue. `main` is protected, so every change goes in through a pull request.

---

## ❓ FAQ

**Is it really free?**
Yes. Enmelo exists to get away from paywalls.

**Can a company take it and sell it?**
No. The GPL requires forks to stay open and give credit.

**Will it work without a server?**
Yes. A server is optional.

**Is it a video player?**
No. Music videos can play, but it is a music and audio app first.

**Will it come to iPhone?**
Not decided yet.

**Why is the black theme so black?**
On OLED screens, true black switches pixels off, which looks better and saves battery.

---

## 🙏 Credits

Screenshots show the song **"Cradles" by Sub Urban**, released by
[NoCopyrightSounds (NCS)](https://www.youtube.com/watch?v=Hn4sfC2PbhI),
for illustration only. No audio is included in this repository.
The song title and album art belong to their respective owners.
If you are a rights holder and want them removed, please
[open an issue](https://github.com/AyanDaw/enmelo/issues).

---

## 📜 License

Enmelo is released under the **[GPL](LICENSE)**. It is free to use, and forks must stay open and give credit.

<br>

<div align="center">

**Built in the open, one feature at a time.** 🎶

</div>