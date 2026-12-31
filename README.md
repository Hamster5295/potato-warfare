# Create Aeronautics: Potato Warfare

An add-on for **Create: Aeronautics** (Minecraft 1.21.1, NeoForge) adding:
- **Honeycomb Steamer** multiblock protection
- **Potato Turret** automatic/manual/seat-bound firing
- **Spyglass Scope** optical aiming and redstone control
- Potato-themed ammunition and Create/Honeycomb processing recipes

The mod also includes Ponder scenes for its three main blocks, in-game guides, optional compatibility with Create Big Cannons and Spore, and a public protection API.

## Honeycomb Steamer

`create_aeronautics_potato_warfare:honeycomb_steamer`

- A furnace-like machine that stores protection points for a Sable physical body.
- Uses a custom model and textures with a working redstone-lit state and GUI.
- A standalone steamer not placed on a Sable physical body cannot be opened or used.
- Right-clicking a valid controller opens its inventory; automation is available through the NeoForge item handler capability on all sides.

### Smelting and capacity

- The input slot accepts items in the `create_aeronautics_potato_warfare:smeltable_wax` tag (default: `minecraft:honeycomb`).
- The fuel slot accepts any furnace fuel.
- One honeycomb takes 200 ticks by default and adds 100 points, capped by the current tier's capacity.
- Smelting pauses when the stored capacity is full.
- A comparator outputs a signal proportional to stored capacity.

### Multiblocks

- A complete **2×2×2** cube forms a **Medium Steamer**.
- A complete **3×3×3** cube forms a **Large Steamer**.
- The minimum corner becomes the controller; members share its GUI, comparator, capacity, and automation access.
- A multiblock counts as **one** steamer for protection settlement.
- Forming a multiblock drops existing inventories and resets stored capacity to zero.
- Breaking any member dissolves the structure into standalone small steamers; inventories on the controller are dropped at the top of the former structure.

### Protection settlement

- Protection requests use a destruction severity from `0.0` to `1.0`.
- `0` is skipped; `1.0` is complete block destruction and costs the configured full cost from every steamer on the body.
- Intermediate severities scale proportionally and round up, with a minimum cost of 1 point.
- Settlement succeeds when at least one steamer on the physical body can afford the cost. Every steamer on that body is then charged simultaneously, each losing up to the full cost and clamping at zero.
- If no steamer can afford the cost, no steamer is charged and the destruction proceeds.
- Different Sable physical bodies are settled independently.
- Vanilla explosion detonation and mob-griefing block destruction are protected automatically.
- The mod's helper API can be used by other mods:
  - `PotatoWarfareApi.tryProtect(level, pos, severity)`
  - `PotatoWarfareApi.isOnPhysicalBody(level, pos)`

## Potato Turret

`create_aeronautics_potato_warfare:potato_turret`

- A kinetic block requiring rotational power on its shaft face.
- Accepts Create projectile-type ammo (16 rounds of storage), including vanilla Create potato-cannon ammo and custom ammo items.
- When powered by redstone, spinning, and loaded, it charges and fires according to the projectile type's reload time and the current kinetic speed.
- Explosive shots fired from a Sable sub-level check for obstruction by the source body before firing.
- Built-in ammo behavior supports burst fire, tracking projectiles, acceleration, and explosive/igniting payloads.
- Empty-hand right-click starts or stops manual aiming within 3 blocks; the turret follows the controlling player's view.
- Hold a turret item and right-click an aim source to bind the turret before placement. Sources include seats/seat-like blocks and blocks exposing the `create_aeronautics_potato_warfare:aim_direction` capability, such as a Spyglass Scope.
- Bound turrets follow the seated player's view or the bound source's direction. Multiple turrets can bind to the same source.
- Wrench rotation preserves current/target aim; angle limits (elevation, depression, left/right yaw) are adjustable with Create's value controls.

## Spyglass Scope

`create_aeronautics_potato_warfare:spyglass_scope`

- Attaches to a full sturdy face (torch-like support rules); losing its support destroys it.
- Empty-hand right-click enters the scope view. Mouse movement aims the scope with full ±90° pitch.
- Scroll wheel zooms between 1× and 8×; vanilla spyglass overlay and use/stop sounds are used.
- Shift exits the scope. When seated, the first Shift exits the scope without dismounting the seat; a subsequent Shift can dismount normally.
- First-person and third-person front views anchor at the objective lens; third-person back view anchors at the eyepiece to avoid the scope bracket blocking the camera.
- The first-person active scope model is hidden to avoid obstructing the view.
- Block/entity picking from the scope uses the objective lens and optical aim direction.
- Hold a turret item and right-click the scope to bind the turret to the scope's aim direction.
- Hold a scope item and right-click a seat/seat-like block to bind the scope to that seat before placement. Right-clicking in the air clears the binding.
- A rising redstone signal on a seat-bound scope activates remote control for the seated player; the next rising signal stops it.
- Logout, respawn, dimension change, chunk unload, and block removal release scope control.

## Ammunition

### Boosted Carrot — `boosted_carrot`

- Food item and tracked potato-cannon projectile.
- When fired from a Create potato cannon, tracks targets within range.
- Created by heated Create mixing from coals/carrots or a coal block/carrots.

### Ember Potato — `ember_potato`

- Food item and explosive projectile.
- Created by heated mixing from cinder flour and potatoes.
- Explodes when consumed or when its projectile hits.

### Hot Roll — `hot_roll`

- Food item and explosive, igniting projectile.
- Created by Create filling bread with lava.
- Can be fired in bursts with the custom ammo pipeline.

### Seed ammo

Items in `create_aeronautics_potato_warfare:seed_ammo` (vanilla seeds, `c:seeds`, and modded seeds supporting that tag) use burst behavior when fired from a Create potato cannon.

## Compatibility

- **Create** — kinetic blocks, potato cannon projectiles, mixing/filling recipes, goggle tooltips, display links, mechanical arms.
- **Sable** — physical-body detection, sub-level pose transforms, seat/binding normalization, projectile source-body raycasts.
- **Create: Aeronautics** — required dependency; mounted potato cannon integration and creative tab integration.
- **Create Big Cannons (optional)** — direct projectile hits can be blocked through `ProjectileDamageEvent`; cost controlled by `cbcDirectHitSeverity` (default `1.0`). CBC explosions use the normal explosion protection path.
- **Spore (optional)** — conditional mixins add protection and food-consumption compatibility without requiring Spore.
- **Ritchie's Projectile Library** — required for long-range projectile chunk loading.

## Configuration

Server configuration file: `potato-warfare-server.toml`

| Key | Default | Description |
|---|---:|---|
| `protectionCostPerBlock` | `20` | Points charged from every steamer for severity `1.0` |
| `honeycombSmeltTime` | `200` | Ticks per honeycomb |
| `pointsPerHoneycomb` | `100` | Points gained per smelted honeycomb |
| `smallSteamerCapacity` | `1600` | Small steamer capacity |
| `mediumSteamerCapacity` | `12800` | Medium multiblock capacity |
| `largeSteamerCapacity` | `43200` | Large multiblock capacity |

Optional Create Big Cannons common configuration:

| Key | Default | Description |
|---|---:|---|
| `cbcDirectHitSeverity` | `1.0` | Severity passed to protection for blocked CBC direct hits |

## Public API

- `ProtectionOutcome`, `ProtectionResult`, `ProtectionGateway`: protection results and the gateway installed by the mod.
- `PotatoWarfareApi`: static entry points for other mods to check physical bodies and request block protection.
- `PotatoWarfareCapabilities.AIM_DIRECTION`: NeoForge block capability for custom aim direction providers.
- `AimDirectionProvider`: return a world-space aim vector or `null` when the source has no direction.

## Development

```bash
./gradlew spotlessApply build
./gradlew runClient
```

### Data generation

```bash
./gradlew runData
```

Data generation writes loot tables, recipes, tags, and language files to `src/generated/resources` using the providers in `datagen/`:
- `ModBlockLootProvider`
- `ModRecipeProvider`
- `ModBlockTagsProvider`
- `ModItemTagsProvider`
- `EnglishLanguageProvider`
- `ChineseLanguageProvider`

A test validates that English and Chinese language key sets stay in sync.

### Game tests

```bash
./gradlew runGameTestServer
```

Server GameTest coverage is under each feature's `server` package:
- `SteamerGameTests` — multiblock formation, shared capacity, protection participation/settlement, and fueled steamer tick.
- `PotatoTurretGameTests` — powered ammo firing and manual control start/stop.
- `ScopeGameTests` — control start/stop, Shift exit, and redstone rising-edge detection.

Game tests use the `create_aeronautics_potato_warfare:platform` structure under `src/main/resources/data/create_aeronautics_potato_warfare/structure/`.

> Current upstream note: Create Simulated 1.3.2 currently fails to start on a dedicated/server test runtime because it loads a client `Screen` class. `runGameTestServer` will work once a compatible Simulated build is available.

### Texture tools

Regenerate the Honeycomb Steamer block textures from vanilla smoker textures:

```bash
python3 tools/generate_honeycomb_steamer_textures.py
```

Regenerate ammo item textures from vanilla carrot and potato textures:

```bash
python3 tools/generate_ammo_textures.py
```

Development runtime dependencies include Create: Aeronautics 1.3.2, Sable 2.0.7, Create Big Cannons 5.11.7, and Ritchie's Projectile Library 2.1.2.
