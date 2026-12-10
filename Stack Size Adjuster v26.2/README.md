# Stack Size Adjuster

Allows customizing item stack sizes dynamically for 64-stackable, 16-stackable, and non-stackable item categories using GameRules or configuration screens.

Part of the **Instant Gratification Collection** — mods that respect the player's time.

---

## ✨ Features

- **Category-Based Customization**: Configure limits for three default categories of items:
  - **64-Stack Limit**: Blocks, raw food, ores, etc. (Default: `128`)
  - **16-Stack Limit**: Snowballs, eggs, ender pearls, etc. (Default: `32`)
  - **1-Stack Limit**: Tools, weapons, armor, potions, stews, etc. (Default: `1`)
- **Raw Integer Values**: Configure stack limits to any custom integer value up to `2,147,483,647` (no limit clamping!).
  - *Note on Limits & Storage*: The configuration GUI features a dynamic warning tooltip at `39,768,215` to prevent total-container overflows if you fill a container completely with the *same* item. **Change it at your own risk!**
    * *⚠️ Performance Note*: Moving or sorting extremely large item stacks (millions or billions) can cause transient game lag or frame stutter due to CPU calculation load.
    * *🎒 Modded Container / Backpack Safety Formula*: If you are using custom containers or modded backpacks, you can calculate the maximum safe stack size to fully fill the container without overflow using this formula:
      
      `Safe Stack Limit = 2,147,483,647 / [Total Slots in Container]`
      
      * **100-slot container**: `21,474,836` max per slot
      * **200-slot container**: `10,737,418` max per slot
    * *Safe Reference List (for identical items)*:
      * **Hopper (5 slots)**: `429,496,729` max per slot
      * **Dispenser / Dropper (9 slots)**: `238,609,294` max per slot
      * **Single Chest / Shulker Box / Barrel (27 slots)**: `79,536,431` max per slot
      * **Double Chest / Large Chest (54 slots)**: `39,768,215` max per slot
    - *Note on Different Items*: If you are storing *different* item types in the same container, you can safely use the absolute maximum limit of `2,147,483,647` per slot since the game tracks and serializes slots independently!
    - *Flat vs. Nested Storage Safety*:
      * **Player Inventory (Fully Immune)**: The player inventory is saved flatly as direct separate tags inside the player `.dat` files. Because individual slot counts are never summed up during saving, you can safely set and fill all 36 slots of your player inventory up to the absolute maximum limit of `2,147,483,647` with identical items without any overflow or deletion issues!
      * **Chests, Barrels, and Shulker Boxes (Vulnerable to Overflow)**: World containers (like Chests, Double Chests, and Barrels) and nested container items (like Shulker Boxes and Bundles) are vulnerable. Tooltip renderers, inventory sorters, or game functions sum up their total contents. If the total count of identical items inside exceeds 2.14 billion, it triggers a signed 32-bit integer overflow and deletes your items. Make sure slots in these containers stay under the safe per-slot limits!
      * **Storage Networks & Mod Compatibility**: Works with storage network mods (like Tom's Simple Storage, etc.) at normal and moderately high values. Extreme limits (100M+) inside very large networks may cause items to be lost or trigger extraction loops due to third-party integer limitations (truncations in external mod logic). Change it at your own risk!
- **Slot Capacity Bypass**: Bypasses Minecraft's default slot-level count limits, allowing inventory slots to hold over 99 items cleanly.
- **Dynamic Count Text Scaling**: Inventory count numbers automatically scale down when they exceed 99 to fit inside slot boundaries without overlapping adjacent slots.
- **Container Destruction Protection & Item Clumps**: Includes the **Max Drop Entities** GameRule (`stack-size-adjuster:max_drop_entities`, default: `8`, range: `1-64`) and integrates with **Item Clumps** to cap spawned item entities when containers break or players die, preventing severe server and client lag spikes.
- **Drag-Splitting & Consolidation Precision**: Overrides container drag-splitting with double-precision math during QUICK_CRAFT and `ItemStack` consolidation to prevent item duplication or desync glitches when organizing massive stacks.
- **Give Command Integer Overflow Safeguard**: Re-routes `/give` command calculations with `long` math and safe clamping to `Integer.MAX_VALUE` so players can safely `/give` items even with extreme stack limits active.
- **Programmatic Addon Override API**: Exposes `StackSizeManager.registerOverride(...)` allowing third-party addon mods (like Potion Stacker Addon) to dynamically inject custom stack rules without mixin conflicts.
- **Forward Compatibility & Version Guard**: Pre-configured with `"minecraft": ">=26.2-"` open-ended bounds and zero-dependency `ModVersionGuard` startup protection to prevent world save corruption on unsupported game drops.
- **Modded Item Compatibility**: Automatically recognizes and scales stack sizes for modded items based on their default base limits.
- **Optional YACL / ModMenu Integration**: If YetAnotherConfigLib (YACL) and ModMenu are installed, provides an in-game config GUI. Otherwise, works out of the box using server-compatible GameRules.

---

## 📋 Configuration

Change stack size limits using `/gamerule` in-game or via the config GUI:
- `stack-size-adjuster:items_64_limit` (Default: `128`)
- `stack-size-adjuster:items_16_limit` (Default: `32`)
- `stack-size-adjuster:items_1_limit` (Default: `1`)
- `stack-size-adjuster:max_drop_entities` (Default: `8`)

> **Note on Configuration vs. GameRules**: The global configuration file only defines default settings for newly created worlds. Existing worlds must be modified in-game via `/gamerule` or the Edit Game Rules screen.

---

## 📦 Installation

1. Install **[Fabric API](https://modrinth.com/mod/fabric-api)**.
2. Install **[Item Clumps](https://modrinth.com/mod/item_clumps)** (Required dependency for item entity compression).
3. Download the mod jar and place it in your `mods` folder.
4. Launch the game.

---

## 📜 Credits & License

- **Architect**: Dasik (Rifaditya)
- **License**: [DSRL v1.0](https://rifaditya.github.io/DSRL/license.html)
- **Sources**: [GitHub Repo](https://github.com/Rifaditya/Instant-Gratification-stack-size-adjuster)

---

> **Modpack Permissions:** You are free to include this mod in modpacks, **provided the modpack is hosted on the same platform** (e.g. Modrinth).
>
> **Cross-platform distribution is not permitted.** If you download this mod from Modrinth, your modpack must also be published on Modrinth.
