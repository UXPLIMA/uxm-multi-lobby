<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmMultiLobby: every lobby of your network, one click away" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-multi-lobby/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-multi-lobby%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-multi-lobby/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-multi-lobby/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.2+" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.2%2B-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmMultiLobby** puts a menu of your other lobbies on every lobby server, with live player counts, and moves a
player to the one they click. `/quicklobby` sends them to the least loaded lobby they may enter. Every lobby,
window and line a player reads is a plain file, in seven languages.

One jar on each lobby server, nothing else required. It moves players through the proxy, BungeeCord or
Velocity. PlaceholderAPI is used when present, and Redis when you choose it as the source.

**[Download](https://github.com/UXPLIMA/uxm-multi-lobby/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmmultilobby)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-multi-lobby/issues)**

## What it does

### Pick a lobby

<img src="docs/images/menu.jpg" alt="The lobby menu with Lobby Two hovered: 1 of 2 players, online, click to join it" width="100%">

`/lobby`, or the item the plugin puts in the hotbar, opens one window with every lobby of the network: its
players, its state, and a click to go there. `/lobby <id>` goes straight to one. A lobby can be kept for players
with a permission, and a cooldown stops players hopping back and forth.

### Counts you can trust

<img src="docs/images/offline.jpg" alt="Lobby Four hovered in the same menu: status offline, this lobby is not answering" width="100%">

Counts come from the proxy, from each lobby's own server list ping, or from Redis. The ping and Redis tell a
lobby that is down from one that is empty, so a player is never sent to a dead server. A lobby that is full,
offline or not heard from yet cannot be joined, and `/quicklobby` weighs the rest by load.

### Every outcome is yours

A move ends in one of eight outcomes, from connecting to full or on cooldown, and each runs the messages,
titles, sounds and commands you list for it. Placeholders give the count, maximum and status of every lobby and
the total for scoreboards and holograms.

## Install

Download `uxmMultiLobby-<version>.jar` from the [latest release](https://github.com/UXPLIMA/uxm-multi-lobby/releases/latest),
check it against `SHA256SUMS`, put it in `plugins/` on every lobby server, list your lobbies in `lobbies.conf`
and set `this-lobby` in `config.conf`. Paper or Folia 26.2 or later, Java 25.
More in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmmultilobby).

## Build

```sh
./gradlew build       # format check, static analysis, the shaded jar and its check
./gradlew runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
