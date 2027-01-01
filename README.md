# Create Aeronautics: Potato Warfare

An add-on for **Create: Aeronautics** with the power of potatoes!

- **Honeycomb Steamer**s will bee there to protect your aeroships.
- **Potato Turret**s fire at your will and aim.
- **Spyglass Scope**s keep you at bay, while still be able to aim at your targets.
- Potato-themed ammunitions will make your enemies explode with surprise!

Together, this mod provides an alternative way to protect and destory structures, which is friendly to survival mode. 


## Dependencies

This mod depends on the following mods:

- **Create: Aeronautics** for the backbone
- **Ritchie's Projectile Library** for flying ammos to be kept loading


## Quick Start

Download the artifacts in the *Release* page on the right side.

To build from source, run: 

```shell
./gradlew build
```

And fetch artifacts from `build/libs/create_aeronautics_potato_warfare-<version>.jar`

## Cannon upgrades

Sneak and right-click **in the air** with a Create Potato Cannon in your main hand and a part in your offhand. For an Aeronautics Mounted Potato Cannon or a Potato Turret, sneak and right-click the block with the part in your main hand. Check the handheld tooltip or use paper on a mount while sneaking to inspect its build.

| Part | Upgrade | Handheld | Mounted |
| --- | --- | --- | --- |
| Spyglass | Long barrel | 1.35× velocity, 1.25× reload time | 1.6× velocity, 1.1× reload time |
| Redstone repeater | Rapid fire | 0.8× velocity, 0.65× reload time | 0.9× velocity, 0.5× reload time |
| Hopper | Scatter | At least 3 shots, 0.7× velocity, 1.75× reload time | At least 4 shots, 0.85× velocity, 2× reload time |
| Piston | Speed loader | 0.85× reload time | 0.75× reload time |

Choose one barrel and optionally add a speed loader. Scatter uses one round per volley. Survival installation consumes one part. Replacing a barrel keeps the loader. Shears reset both slots. Removed parts are lost. Upgrades belong to the individual stack or placed block and persist across world saves.

## Optional PoopSky ammunition

With PoopSky installed, all three platforms accept Poop, Golden Poop and Chili Poop. Standard rounds use a block-breaking TNT-style explosion (power 2.5, base impact damage 5). Golden rounds increase power to 5 and base impact damage to 12. Chili rounds use power 2.5, deal 6 base impact damage and can ignite nearby blocks. A direct chili hit also sets the target on fire for five seconds. Existing explosion protection still applies.
