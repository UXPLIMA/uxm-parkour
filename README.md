<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmParkour: an endless course, built one jump at a time" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-parkour/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-parkour%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-parkour/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-parkour/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.2+" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.2%2B-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmParkour** builds an endless parkour course in front of a player as they jump. Every jump is generated from
the player's difficulty and theme, the blocks behind them vanish, and the run ends when they fall. Runs pay
milestones and feed leaderboards. Every arena, window and line a player reads is a plain file, in seven
languages.

One jar, nothing else required. PlaceholderAPI, Vault and the other economies are used when present.

**[Download](https://github.com/UXPLIMA/uxm-parkour/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmparkour)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-parkour/issues)**

## What it does

### Jump as far as you can

<img src="docs/images/world.jpg" alt="A player on a light blue wool block high in the sky, with the next wool jumps generated ahead" width="100%">

An arena is a box in the sky, a start block and a heading, made with a few commands. `/parkour` starts a run:
the next jumps appear ahead, the ones behind disappear, and a fall ends the run. Three difficulties ship, easy,
normal and hard, each a set of limits on how far forward, sideways, up and down a jump may go. When the box
has no room for another jump, the run ends on its own.

### Pick your blocks

<img src="docs/images/themes.jpg" alt="The palette picker with wool, wood, glow, quartz and stone, stone hovered" width="100%">

`/parkour themes` lets a player choose what their course is built from: stone, wood, quartz, glow or wool.
A theme changes the look only, never the jumps.

### Worth the climb

Milestones pay at a jump count, in experience or money, and can tell the whole server. A personal best has its
own effect. Three boards, the longest run, total jumps and total runs, are kept all time, monthly, weekly and
daily, and `/parkour stats` shows your own. SQLite by default; MySQL, MariaDB or PostgreSQL for a network.

## Install

Download `uxmParkour-<version>.jar` from the [latest release](https://github.com/UXPLIMA/uxm-parkour/releases/latest),
check it against `SHA256SUMS`, put it in `plugins/`, make an arena and open it with `/uxmparkour enable <name>`.
Paper or Folia 26.2 or later, Java 25. More in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmparkour).

## Build

```sh
./gradlew build       # format check, static analysis, the shaded jar and its check
./gradlew runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
