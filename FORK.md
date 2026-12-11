# P13rlU/cleanyourtv: the weather on Home, Continue watching and remote buttons, for a TCL G10

A fork of [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) built for one TV, a **TCL 43T69C**, on top of
the Continue watching row from [gwiersma](https://github.com/gwiersma/cleanyourtv/blob/main/FORK.md) and
[ferrets6](https://github.com/ferrets6/cleanyourtv/blob/21a0ac95d4ac488599af90df5ec599b73d5083a3/FORK.md). Everything
else is the upstream launcher. The branch is [`my-tv`](https://github.com/P13rlU/cleanyourtv/tree/my-tv).

![Home with the weather above the date and the Continue watching row](docs/showcase/tcl-43t69c-home.jpg)

![The first Continue watching card focused, zoom and ring in full](docs/showcase/tcl-43t69c-first-card.jpg)

Screenshots from the TV with the launcher in English (`"locale": "en"`); the city is blurred.

**Built and tested on:** TCL 43T69C (`G10_4K_GB_NF_32BIT`, Google TV 12, `STT2.230203.001` AS50), with launcherx and
setupwraith disabled ([`examples/tcl-55p7k`](examples/tcl-55p7k/), the fourth unit) and this launcher as Home with
`HomeKeyService` bound. Netflix, Prime Video and Wholphin published Watch Next rows there; SmartTube and Stremio
publish none.

## What it adds

- **`weather_now`: the weather above Home's date and under the screensaver clock**, as "icon degrees - city" (an
  emoji for the WMO code, a moon at night). The launcher stays offline for it: it reads a read-only provider that the
  [Weather add-on](addons/weather/) now publishes (`NowProvider`), and the add-on fetches the current conditions from
  Open-Meteo at most every 30 minutes, only while Home or the screensaver asks. No service, no alarm. With the line on,
  the divider between clock and date spans the weather and the date. Off by default; a theme sets
  `"weather_now": "io.github.sumyabazar1.weather"`. The provider is exported without a permission, so any app on the
  TV can read the city's name (not its coordinates).
- **`display`, an `app_keys` action word** that opens TCL Google TV's Display & Sound side panel (`ShowWindowService`,
  `Type device_display_sound`), the panel launcherx's gear used to open; elsewhere it opens Android's Display
  settings. `hold:83:display` puts it on a held gear button, while a short press still opens Settings.
- **Continue watching fixes** on top of the two forks' row:
  - posters over `https`, and plain `http` only to a LAN address: Wholphin's posters come from the home Jellyfin
    server (`usesCleartextTraffic`, checked in code by `ContinueWatching.isLan`);
  - the row sits 28dp under the clock instead of 8, clear of a rotating wallpaper's caption, and the room check above
    the dock's title uses 20dp instead of 40, which hid the row on this 1080p TV;
  - scrolling to a card keeps its 12dp zoom room in view: back on the first card the row used to stop flush with its
    edge and the focused card's zoom was cut off;
  - Left and Right between cards click, as the app grid does.
  - Down from the top bar returns to the row (its last card) instead of the dock, with a click;
  - Left from the last card stays in the row: with cards that fit, it used to jump to the top bar's Inputs pill.
- **A bolder screensaver clock** (Outfit Regular instead of ExtraLight).
- **This TV's `config.xml`:** a five-app dock, the remote's app buttons mapped (YouTube to SmartTube, Netflix,
  Prime Video, Disney+ to Stremio, TCL Channel to Wholphin, TV to Live TV with its guide, a held gear to the panel
  above), `volume_pauses_filter` and `continue_watching` on.

## The price

- **`INTERNET`**, from ferrets6's posters commit, plus cleartext traffic for LAN posters. Upstream promises no network
  access at all, which is why this lives in a fork.
- **`READ_TV_LISTINGS`**, granted by `launcher/build-and-install.sh`.
- **Size:** the release APK is about 584 KB, over upstream's 576 KB gate.
- `HomeKeyService` costs the held-volume ramp on this TV: tap Volume once, then hold within four seconds.

## Credits

- **[gwiersma](https://github.com/gwiersma)** wrote the Continue watching row, and **[ferrets6](https://github.com/ferrets6)**
  its posters and newest-first order; their three commits are cherry-picked here unchanged, with their authors.
- **[Sumyabazar1](https://github.com/Sumyabazar1)** wrote the Weather add-on that `NowProvider` extends.
- **[SferaDev](https://github.com/SferaDev)** wrote [`docs/watch-next.md`](docs/watch-next.md).

## Building

As upstream, from this branch:

```bash
TV_HOST=<tv ip> STOCK_LAUNCHER=none HOME_KEY_SERVICE=1 launcher/build-and-install.sh
cd addons/weather && ./gradlew assembleRelease   # then install it as addons/README.md says, and pick a city
```

Then turn the weather line on with a theme whose `config.json` has `"weather_now": "io.github.sumyabazar1.weather"`
(`TV_HOST=<tv ip> tools/theme.sh <theme folder>`). The keycodes in `config.xml` are this TV's remote; another remote
needs its own (`examples/tcl-55p7k/README.md` shows how they were read).
