# Changelog

## Gregstead 8.0.17 and Mushroom Dimension 0.1.2 (MC 26.3)

- Craft all six sizes of oak Storage Drawers and oak trim from the 14 Biomes O’ Plenty woods or untreated GregTech rubber wood. Vanilla drawer variants keep their own recipes.
- Process Biomes O’ Plenty logs and wood with saws and GregTech machines. Outputs retain their species.
- Use ordinary planks for all 16 Macaw’s chaise colours and wooden slabs for the wooden sled.
- Mushroom Dimension 0.1.2 is a packaging-only update for GregTech 8.0.17. Both the multiplayer client and server editions retain their previous code and world data definitions.

## 1.0.32 / Gregstead 8.0.15

- Preserve miner pending ore queues and batch counts across world reloads (#8).
- Separate machine item resources/settings from world runtime state: relocated miners start a new area instead of retaining Done and old coordinates (#37).
- Migrate legacy machine items and rescan old miners once without replaying mined blocks.
- Preserve fluids, energy, operating settings and storage contents; physical inventories and covers drop or pack exactly once.
- Preserve real AE2 buffers while excluding virtual stocking views and network identities.
- Keep all other components and third-party pack inputs unchanged from 1.0.31.

## 1.0.31 / Gregstead 8.0.14

- Scoop 1000 mB of compatible source fluids into barrels and drums; sneak to place.
- Scooping lava into an empty wooden barrel destroys one barrel and burns the player, preserving the source.


## Gregstead 1.0.30

- Add standalone Sleepwear 0.1.0: dyeable pajamas and event-driven automatic sleeping in nearby beds.
- Include Gregstead 8.0.13, completing barrel/drum automatic fluid-output fixes.
- Keep Calm 2.2.4 and all third-party pack inputs unchanged. Mobs Be Calm 3.0.0 is not included.
- Publish full client, ten-own-mod update and server distributions together.


## Gregstead 8.0.13

- Route barrel and drum tool interactions through server-side handling when no fluid-container interaction occurs, completing the 8.0.12 automatic fluid output fix.


## Gregstead 8.0.12

- Fix screwdriver toggling of automatic downward fluid output for wooden barrels and metal drums.
- Enables barrel-to-pipe water supply without a pump when automatic output is enabled.

## 1.0.29 / Gregstead 8.0.11

- Fix legacy machine UI child loading and Basic Lathe dedicated-server disconnects.
- Preserve Calm 2.2.4 and all other component versions from 1.0.28.
- Verify slot parity, transfers, recipe completion, reload/reconnect and shaders on/off.


## 1.0.28

- Remove Chunk Loaders; use OPAC forceload with 100 chunks per player and party scaling.
- Remove obsolete Chunk Loaders EMI defaults (EMI Defaults 0.1.3).
- Align Mushroom server components with the pinned public pack.


## Gregstead 8.0.10

- Draw EMI slot overlays, tooltips and dragged stacks once in GregTech/LDLib screens instead of twice.
- Restore rubber and treated wood sign geometry for Minecraft 26.3.
- Restore sign editor backgrounds using the corresponding wood textures.
- Preserve existing block IDs, sign text and save data.

## 1.0.27 — CurseForge submission preparation

### GregTech 8.0.9 (since 8.0.7)
- Fix shader-compatible machine highlight rendering.
- Show a blocked steam exhaust warning and distinguish it from missing steam.

### EMI 1.1.24-gregstead.2 (since port.1)
- Add recipe transfer into AE2 crafting terminals.
- Explain missing ingredients and unsupported recipe transfers.
- Standardize the Gregstead port version format.

### AE2 Fixes 0.1.0 — first public release
- Preserve full crafting-grid coordinates for ingredient substitution.
- Correct reusable tool and crafting remainder placement.

### Toolbelt Slot 0.1.2 — first public release
- Save a preferred hotbar slot for Traveler Tool Belt.
- Allow a temporary current-slot override.
- Add tool cycling and a bound-slot indicator.

### Modpack 1.0.27 — first CurseForge submission
- Include the current GregTech and EMI fixes.
- Add AE2 Fixes and Toolbelt Slot alongside the pinned mod collection.
- Provide separate client and server packages, excluding private server components.

## Initial project contents

- Initial Gregstead modpack for Minecraft 26.3 and NeoForge 26.3.0.77.
- Unofficial GregTech CEu and EMI ports.
- Calm crystals and a Curios amulet for localized mob protection.
- Altar of Abundance for obtaining bulk building materials.
- Corpse Persistence, Additional Placements port and client UI compatibility fixes.
- Pack-specific EMI recipe-tree defaults.
- Original registry IDs and serialized keys retained.

### Uniform artifact names
- All component artifacts now include the Minecraft target in a consistent filename.
- Calm 2.2.4, Altar 0.1.3, Corpse Persistence 1.0.2, Additional Placements 3.0.1.1-gregstead.2, UI Fixes 0.1.4 and EMI Defaults 0.1.2 are packaging-only updates with no gameplay changes.
