# Item Magnet (Forge 1.20.1)

A small Forge mod that adds an **Item Magnet** item. Hold it in either hand
and every dropped item within range slowly drifts toward you instead of
teleporting — like a real magnet.

## Features

- New item: **Item Magnet**
- Holding it (main hand or off hand) pulls dropped items toward the player
  via velocity, not teleportation
- Items already in a player's inventory are untouched (they aren't
  entities in the world, so they're naturally ignored)
- Runs **server-side only** (also active in single-player, since that runs
  an internal server) — checked every player tick
- Fully configurable via `config/itemmagnet-common.toml`:
  - `enabled` — turn the whole effect on/off
  - `attractionRadius` — pull radius in blocks (default `8.0`)
  - `cooldownTicks` — ticks between pulses, `0` = every tick (default `0`)
  - `pullStrength` — how strongly items accelerate toward the player
- Registered with modern `DeferredRegister` APIs
- Has its own Creative Mode tab entry
- Craftable:

  ```
  Iron Ingot | Redstone | Iron Ingot
  Iron Ingot | Compass  | Iron Ingot
  Iron Ingot | Redstone | Iron Ingot
  ```

## Project layout

```
src/main/java/com/itemmagnet/
├── ItemMagnetMod.java              # main mod class, wires everything up
├── registry/ModItems.java          # DeferredRegister<Item>
├── registry/ModCreativeTabs.java   # DeferredRegister<CreativeModeTab>
├── config/ModConfig.java           # ForgeConfigSpec (enabled/radius/cooldown/strength)
└── event/ItemMagnetEventHandler.java  # server-side tick logic (the magnet itself)

src/main/resources/
├── META-INF/mods.toml
├── pack.mcmeta
├── assets/itemmagnet/
│   ├── models/item/item_magnet.json
│   ├── textures/item/item_magnet.png   (16x16 placeholder icon)
│   └── lang/en_us.json
└── data/itemmagnet/recipes/item_magnet.json
```

## Building

This is a standard ForgeGradle (MDK-style) project targeting Forge
`1.20.1-47.2.0`. You'll need a full internet connection and a JDK 17.

```bash
./gradlew build
```

The compiled mod jar will appear in `build/libs/`. Drop it into your
`mods` folder along with a matching Forge 1.20.1 install.

To test quickly during development:

```bash
./gradlew runClient   # launches a dev client
./gradlew runServer   # launches a dev dedicated server
```

> Note: `gradlew` (the Gradle wrapper jar/scripts) isn't included here
> since it needs to be downloaded from Gradle's servers. Run
> `gradle wrapper --gradle-version 8.1.1` once (with any local Gradle
> install) inside this folder to generate it, or open the folder in
> IntelliJ IDEA with the Minecraft Development plugin, which will offer
> to do this for you.

## Notes on the texture

`item_magnet.png` is a simple hand-drawn 16×16 placeholder (a red/silver
horseshoe magnet). Swap it out with your own artwork any time — just
replace the file at the same path.

## Multiplayer

The pull logic lives entirely in a `TickEvent.PlayerTickEvent` handler
that early-exits on `player.level().isClientSide()`, so it only ever runs
on the logical server. Velocity changes are marked with
`itemEntity.hurtMarked = true` so the new velocity is synced down to all
connected clients, keeping the pulled item's motion smooth and consistent
for everyone watching, not just the player holding the magnet.
