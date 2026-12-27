# BUBU Player

Native Android (Kotlin + Jetpack Compose + Media3/ExoPlayer) video & music player styled 1:1 after the MX Player AMOLED dark & customizable theme experience, branded with your app icon and BUBU PLAY transparent lettermark logos (both white for dark theme and repaired transparent black for light theme).

## Build APK Automatically on GitHub (From Termux)

```bash
# 1. Unzip the project
unzip BUBU-Player-source.zip -d BUBUPlayer
cd BUBUPlayer

# 2. Initialize Git and push to your new GitHub repo (branch: main)
git init -b main
git add .
git commit -m "Initial commit: BUBU Player MX-style app"

# Replace with your repo URL (or use gh repo create)
gh repo create BUBU-Player --public --source=. --remote=origin --push
# OR manually:
# git remote add origin https://github.com/YOUR_USERNAME/BUBU-Player.git
# git push -u origin main
```

Once pushed to `main`, open your GitHub repository → **Actions** tab → **Build BUBU Player APK**.
When the job finishes (green checkmark), download **BUBU-Player-APK** (`BUBU-Player-debug.apk`) and install it on your phone!

## Features Included
- **Splash Screen**: Uses transparent white BUBU PLAY lettermark on AMOLED dark theme (or repaired transparent black lettermark on light theme).
- **Local Tab**: Folders & Videos views, List/Grid toggle, horizontal MX quick-tools carousel, real-time MediaStore scanning, Search bar, View/Sort bottom sheet, red `NEW` count badges, floating circular Play button, video 3-dot action sheet.
- **Video Player (Media3 ExoPlayer)**: Portrait & landscape auto-rotate, vertical Brightness & Volume gesture sliders with `%` HUD, horizontal Seek gesture (`[+00:02]`), Lock screen, HW / HW+ / SW decoder selector, Playback Speed, Equalizer, A-B Repeat, Audio Track / Subtitle menu, Mirror/Flip, Aspect Ratio (`Fit`, `Crop`, `Stretch`), Background Play, Sleep Timer, Night Mode, Picture-in-Picture (PiP), Now Playing queue drawer.
- **Music Tab & Vinyl Full Player**: Tracks, Playlists, Albums, Artists, Folders tabs, Shuffle All, Sort modal, persistent mini-player bar, full rotating Vinyl Disc player with 5-band Equalizer (Custom, Normal, Classical, Dance, Flat), Reverb, Bass Boost, Virtualizer, Playing Queue, Lyrics panel.
- **Transfer Tab**: MX-style SEND / RECEIVE interface, platform badges, and History UI stub.
- **Me Tab & Tools**: Shortcut grid, Status Saver (UI stub), Cloud Drive (UI stub), Local Network (UI stub), App Theme picker (Adaptive / Light / Dark + Classic accent color grid), Private Folder (PIN gate + protected videos list), Video Playlists (create/add/play), Media Manager (storage breakdown, clean up, recently played, large files, haven't played), Network Stream (live HLS/DASH/MP4 URL playback + history), Settings & Custom Pop-up Play.
