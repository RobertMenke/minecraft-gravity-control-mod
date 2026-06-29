# Random Gravity (Fabric, Minecraft 1.21.10)

A party-game mod: run a command and gravity flips to a **random cardinal direction**
on a timer — **the same direction for every player at once**. When gravity changes,
your view and controls reorient to your new "down", and you fall toward / stand on
whatever surface is now below you.

Gravity can point in any of the six directions: **down, up, north, south, east, west.**

This mod contains a slimmed-down, **ported fork of the Gravity Changer engine**
(originally by Gaider10 / Fusion Flux / qouteall / CyborgCabbage / NightEpiphany),
brought up to Minecraft **1.21.10**, plus the `/start random gravity` game on top.

---

## Requirements

| Thing | Version |
|---|---|
| Minecraft | **1.21.10** |
| Mod loader | **Fabric Loader** ≥ 0.16.10 |
| **Fabric API** | `0.138.4+1.21.10` (or any 1.21.10 build) — **required** |
| Java | 21+ (needed to run MC 1.21.10) |

**Cardinal Components API is bundled inside this jar** (Jar-in-Jar), so you do **not**
need to install it separately. The only extra mod you must add is **Fabric API**.

## Installation

1. Install **Fabric Loader** for Minecraft 1.21.10.
2. Put these two files in your `mods/` folder:
   - `random-gravity-1.0.0+mc1.21.10.jar`  (this mod)
   - **Fabric API**  (download from Modrinth/CurseForge for 1.21.10)
3. Launch.

This works for both a **single-player** world and a **dedicated Fabric server**.

> **Multiplayer:** install this mod **on the server _and_ on every client** that connects.
> The server decides the shared gravity direction; each client needs the mod to
> reorient its own camera and controls.

## Commands

All require permission level 2 (operator / single-player cheats enabled).

| Command | Effect |
|---|---|
| `/gravity random <ticks>` | Randomly switch gravity for everyone every `<ticks>` ticks (20 ticks = 1 second) |
| `/gravity stop` | Stop the random timer and reset everyone to normal (downward) gravity |
| `/gravity <up\|down\|north\|south\|east\|west>` | Manually set gravity for **all** players |
| `/start random gravity [seconds]` | Same as `/gravity random` but the interval is in **seconds** (default 30) |
| `/stop random gravity` | Same as `/gravity stop` |

When it starts it flips immediately, then again on every interval. Each flip is
announced in chat, and new players who join mid-game are synced to the current gravity.

## Building from source

```bash
git clone git@github.com:RobertMenke/minecraft-gravity-control-mod.git
cd minecraft-gravity-control-mod
./gradlew build
# output: build/libs/random-gravity-1.0.0+mc1.21.10.jar
```

You need a **JDK 21** on `JAVA_HOME`. The build uses Gradle 9.6.1 (via the wrapper),
Fabric Loom 1.17, and Mojang official mappings — Gradle and the rest are fetched
automatically by the wrapper, so a JDK is the only prerequisite.

To launch a dev server / client for testing:

```bash
./gradlew runServer
./gradlew runClient
```

### Development environment (Nix, optional)

A [Nix](https://nixos.org/) flake provides the exact JDK so you don't have to install
one yourself.

```bash
nix develop        # drops you into a shell with JDK 21 + JAVA_HOME set
./gradlew build
```

With [direnv](https://direnv.net/) + [nix-direnv](https://github.com/nix-community/nix-direnv),
the bundled `.envrc` (`use flake`) loads the environment automatically on `cd`:

```bash
direnv allow
```

---

## Status & known limitations  (please read)

This is a **port of a complex, deeply version-sensitive mod across ~9 Minecraft
versions**, so here is exactly what has and hasn't been verified:

**Verified working:**
- ✅ Compiles cleanly against Minecraft 1.21.10 (Mojang mappings).
- ✅ Loads on a dedicated 1.21.10 server with **no crashes** — all server-side
  gravity mixins attach to their targets, Cardinal Components initializes, and the
  commands register.
- ✅ The `/start random gravity` game logic (shared objective gravity, timer,
  6-direction randomizer, join-sync) is wired up and registers correctly.

**Needs your in-game testing** (this environment has no display, so the visual /
control behavior could not be exercised here):
- ⚠️ The camera view reorientation, control remapping, and wall/ceiling-walking
  physics rely on mixin *injection points* inside heavily-refactored 1.21.10
  methods (movement / `travel` / camera). The mixin **classes** load fine, but some
  individual injections may need adjusting for 1.21.10. They are configured as
  **best-effort** (`defaultRequire: 0`) so a non-applying injection **won't crash
  the game** — it just won't take effect.

**Re-added for 1.21.10 (best-effort, needs in-game confirmation):**
- ⏳ **Smooth ~0.5s transition.** Gravity changes ease in over `config.rotationTime`
  (500 ms) instead of snapping. The camera animation had been computing its timeline
  from `getFrameTimeNs()` (nanoseconds) instead of a 0–1 partial tick, which made it
  "finish" instantly — fixed in `CameraMixin`.
- 🧱 **Better non-cube-block collision.** Stairs/slabs/fences/walls/trapdoors choose
  their collision shape via `EntityCollisionContext#isAbove`, which depends on the
  entity's `entityBottom`. That value was being left in world space (the redirect
  targeted a constructor that no longer exists in 1.21.10), so partial blocks misbehaved
  under rotated gravity. The redirect now targets the current constructor and is verified
  to apply. Some residual jitter may remain (see limitations).
- 🪂 **Elytra flight now follows the current gravity.** In 1.21.10 the glide physics
  moved out of `travel()` into `LivingEntity#updateFallFlyingMovement`, so the look
  vector wasn't being reoriented while gliding. The look vector is now rotated into
  the gravity frame there (`LivingEntityMixin`), so lift/drag and the pull of gravity
  align with your new "down". This injection is verified to apply on a 1.21.10 server.
- 🔁 **Other players/mobs now render rotated** to match their gravity. This was
  rewritten for Minecraft's 1.21.5+ entity render-state pipeline: the gravity
  direction is stamped onto each entity's render state during extraction and the
  model is rotated around the entity's position during submit
  (`EntityRenderDispatcherMixin` + `EntityRenderStateMixin`). Compiles and the
  target methods exist in 1.21.10; the visual result needs a graphical client to
  confirm. Note: name tags currently rotate with the body (minor).
- 🔁 **Dropped items** spawn at the gravity-rotated position again. The throw logic
  moved into `LivingEntity#createItemStackToDrop` in 1.21.10, so the redirect was
  relocated there (`LivingEntityMixin`). The throw *velocity* is left vanilla
  (that path now has two ambiguous call sites) — only the spawn position is rotated.

**Remaining limitations:**
- The extra Gravity Changer features (gravity items, potions, plating blocks, the
  config GUI) were intentionally removed to keep the port small.
- Rotated entities' name tags tilt with the body, and entity shadows use the vanilla
  (flat) projection rather than a gravity-aware one.
- Walking over non-cube blocks (stairs/slabs/fences) under sideways gravity is improved
  but may still jitter in spots — Minecraft's step-up and `VoxelShape` collision are
  axis-aligned, so transforming them into an arbitrary gravity frame can't be made
  perfectly seamless.

### If something doesn't work in-game

Please [open an issue](https://github.com/RobertMenke/minecraft-gravity-control-mod/issues)
with:
1. What you did (e.g. "ran `/gravity east`, walked forward").
2. What happened vs. what you expected.
3. The game log (`logs/latest.log`) — especially any lines mentioning
   `gravity_changer`, `Mixin`, or `Injection`.

That log usually points straight at the injection point that needs to be re-pointed
for 1.21.10, and those tend to be quick, targeted fixes.

## Credits & license

This mod is **inspired by and built on the Gravity Changer / Gravity API** family of
mods — the genuinely hard parts of arbitrary-direction gravity (camera, controls,
collision, rendering) come from their work. Huge thanks to their authors:

- **Gravity API** by Fusion Flux —
  [GitHub](https://github.com/Fusion-Flux/Gravity-Api) ·
  [Modrinth](https://modrinth.com/mod/gravity-api)
- **Gravity Changer (qouteall fork)** —
  [Modrinth](https://modrinth.com/mod/gravity-api-fork)
- **Gravity Changer: Unofficial Port** by NightEpiphany — the 1.21.1 base this port
  started from —
  [GitHub](https://github.com/NightEpiphany/gravity-changer-1.21.1) ·
  [Modrinth](https://modrinth.com/mod/gravity-changer-unofficial-port)
- Concept inspiration: **Random Gravity Flipper** by Bubbo —
  [Modrinth](https://modrinth.com/mod/random-gravity-flipper)

Released under the **MIT License** (matching the upstream engine). See [`LICENSE`](LICENSE)
for the full text and original copyright holders (Gaider10, Fusion Flux, qouteall,
CyborgCabbage, NightEpiphany, and contributors).
