# Create Aeronautics: Potato Warfare

An add-on for **Create: Aeronautics** (Minecraft 1.21.1, NeoForge) that adds the **Honeycomb Steamer**, a furnace-like machine that stores protective points for a Sable physical body.

## Features

- **Honeycomb Steamer** (`create_aeronautics_potato_warfare:honeycomb_steamer`)
  - Uses the vanilla furnace model and textures until custom art is available.
  - Placed in the world: right-clicking emits gray smoke and does not open a GUI.
  - Placed on a Create: Aeronautics physical body (a Sable sub-level): right-clicking opens the GUI.
- **Smelting**
  - Input slot accepts honeycomb only.
  - Fuel slot accepts any fuel a furnace accepts, with the same burn times.
  - Default: one honeycomb takes 200 ticks (the furnace speed) and adds 100 points, capped at 1600.
  - Smelting pauses while the capacity is full.
- **Multiblocks**
  - A full 2×2×2 cube of steamers forms a medium steamer with a default capacity of 12800.
  - A full 3×3×3 cube forms a large steamer with a default capacity of 43200.
  - The minimum-corner block is the controller; any member opens the shared GUI, comparator and automation access.
  - A multiblock counts as one steamer for protection costs.
  - Formation resets points to zero and drops all member inventories as item entities above the structure.
  - Breaking any member dissolves the structure: remaining blocks become standalone small steamers with zero points and are not automatically regrouped.
  - Breaking the controller drops its shared inventory; breaking an ordinary member keeps the controller's inventory on the surviving controller.
- **Server configuration** (`potato-warfare-server.toml`)
  - `honeycombSmeltTime` (default 200 ticks)
  - `pointsPerHoneycomb` (default 100)
  - `protectionCostPerBlock` (default 20; 0 means free protection)
  - `smallSteamerCapacity` (default 1600)
  - `mediumSteamerCapacity` (default 12800)
  - `largeSteamerCapacity` (default 43200)
- **Inventory automation**
  - The input and fuel slots are exposed as a NeoForge item handler on every side, so hoppers, Create mechanical funnels, mechanical arms, and similar equipment can insert into the steamer.
- **Protection settlement**
  - Protection requests carry a destruction severity from `0.0` to `1.0`. `0` is skipped; `1.0` is complete block destruction and costs 20 points from **every steamer on the body**. Intermediate values scale proportionally (`ceil(severity * 20)`, at least 1 point).
  - Settlement is atomic: if any steamer cannot afford the cost, no steamer is charged and the destruction proceeds normally.
  - Different physical bodies are settled independently.
- **Explosion protection**
  - When an explosion would destroy blocks on a physical body containing steamers, the blocks are settled from the one farthest from the explosion centre to the nearest.
  - Each destroyed block uses severity `1.0`, costing 20 points from every steamer on that body.
- **Create Big Cannons compatibility (optional)**
  - Direct projectile paths (large-cannon penetration, autocannon rounds, shrapnel and grapeshot) are blocked through CBC's `ProjectileDamageEvent`.
  - Each blocked direct hit costs every steamer the configured severity (`cbcDirectHitSeverity`, default `1.0` = 20 points).
  - CBC's own explosions continue through the explosion settlement path.
  - CBC is optional: the mod loads normally without it.
- **Public API**
  - Other mods can call `PotatoWarfareApi.tryProtect(level, pos, severity)` before destroying a block.
- **Comparator output**
  - A redstone comparator outputs `capacity * 15 / 1600` (integer division), from 0 at empty to 15 at full.
- **Creative tab**
  - The Honeycomb Steamer is available in the Functional Blocks tab.

## Capacity formula

- Capacity limits: configurable, defaults `1600` (small), `12800` (medium), `43200` (large)
- Honeycomb value: configurable, default `+100`
- Full destruction cost per steamer: configurable, default `20` (`protectionCostPerBlock`)
- Severity cost: `0` if `severity <= 0` or cost is 0; otherwise `max(1, ceil(min(severity, 1) * protectionCostPerBlock))`
- CBC direct-hit cost: `max(1, ceil(cbcDirectHitSeverity * protectionCostPerBlock))` per steamer, default `20`
- Comparator signal: `floor(capacity * 15 / capacityLimit)` using the current size's limit

## Development

```bash
./gradlew build
./gradlew runClient
```

Regenerate the Honeycomb Steamer block textures from the vanilla smoker textures:

```bash
python3 tools/generate_honeycomb_steamer_textures.py
```

Regenerate the ammo item textures from the vanilla carrot and potato textures:

```bash
python3 tools/generate_ammo_textures.py
```

Create: Aeronautics 1.3.2, Sable 2.0.7 and Create Big Cannons 5.11.7 are configured as development runtime dependencies for `runClient`.
