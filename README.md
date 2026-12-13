# MN Sports TV (Android / Google TV)

A simple, glanceable **Google TV & Android** app, **Home Screen Widget**, and **TV Ambient Screensaver** that tracks the next upcoming game time, **TV channel**, and **live score** for Minnesota Pro and College sports:

- **Football**: Minnesota Vikings (NFL), U of M Golden Gophers (NCAA), St. Thomas Tommies (NCAA)
- **Men's Basketball**: Minnesota Timberwolves (NBA), U of M Golden Gophers (NCAA), St. Thomas Tommies (NCAA)
- **Women's Basketball**: Minnesota Lynx (WNBA), U of M Golden Gophers (NCAA), St. Thomas Tommies (NCAA)
- **Volleyball**: U of M Golden Gophers (NCAA), St. Thomas Tommies (NCAA)

## Features

- **Live Game Detection & Real-Time Scores**: Automatically detects live games, pins them to the top with a pulsing `LIVE` badge, displays current score, game clock/period/set detail, and auto-refreshes every 30 seconds while a game is live.
- **TV Channel Badges**: Prioritizes National TV/streaming networks (`NBC`, `ABC`, `FOX`, `CBS`, `ESPN`, `BTN`, `B1G+`, `Prime Video`, `ESPN+`) and Minnesota's local broadcast market rather than the opponent's local channel.
- **10-Foot Google TV Remote Navigation**: Built for couch viewing with D-pad focus highlights, sport/level filters (`All`, `Football`, `Men's Basketball`, `Women's Basketball`, `Volleyball`, `Pro`, `College`), and an `OK` press to view each team's next 6 upcoming games.
- **Home Screen Widget (`MN Sports Next Up`)**: Displays the top 4 live or next upcoming games with scores/times and TV channels, refreshed automatically in the background via WorkManager.
- **Google TV Ambient Screensaver (`MN Sports Live Board`)**: Native Android TV `DreamService` that turns your idle TV screen into a burn-in-safe live Minnesota sports scoreboard & upcoming schedule board.

## Building & Installing on Google TV

### Build Debug APK
```bash
gradle assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### Sideload onto Google TV via ADB
1. On Google TV, open **Settings → System → About → Android TV OS build** and press OK 7 times to enable Developer Options.
2. Enable **Settings → System → Developer options → USB debugging** (or Wireless debugging).
3. Find your Google TV's IP address under **Settings → Network & Internet**.
4. Connect and install:
   ```bash
   adb connect <GOOGLE_TV_IP>:5555
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

### Using the Widget & Ambient Board on Google TV
- **Stock Google TV Home Screen**: Stock Google TV restricts third-party home-screen widgets, so use the built-in **MN Sports Live Board** screensaver: go to **Settings → System → Ambient Mode / Screen Saver → MN Sports Live Board** to see live scores, next game times, and TV channels whenever your TV is idle.
- **Custom Google TV Launchers (Projectivy Launcher, ATV Launcher, etc.) & Android Phones/Tablets**: Add the **MN Sports Next Up** widget directly to your home screen for always-visible live scores and TV channels.
