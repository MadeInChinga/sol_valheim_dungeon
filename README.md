# Spice Of Life: Valheim Dungeon Edition

Valheim style food for Minecraft 1.21.1 on NeoForge and Fabric.

Hunger is replaced by three food slots. Each active food raises your max health and speeds up health regeneration until its timer runs out.

## How It Plays

- **Three food slots:** Eating a food fills an empty slot, or resets the timer if that food is already active. Once all three slots hold different foods, you need to wait for one to expire before eating something else.
- **Food bonuses:** Each food adds its nutrition as max health, subtracts `nutrition * 5` ticks from the regeneration interval, and lasts `saturation * foodDuration * 10` ticks (+20% for items with a max stack size of 16 or less), clamped between 5 and 60 minutes.
- **Eating heals:** New foods heal by their nutrition value. Refreshing an active slot only heals when `refreshHeals` is enabled.
- **Max health:** Max health is `baseHealth` plus active slot bonuses up to `totalHealth`, applied with attribute modifiers so extra health from gear and other mods stacks on top. Expiring slots only clamp current health down to the new maximum.
- **Regeneration:** Heals 1 health point every `baseRegenRate` ticks minus active food bonuses (at most once every 10 ticks), pausing for `regenCooldown` ticks after taking damage. Vanilla natural regeneration stays off.
- **Spoiled food:** Items in `#sol_valheim_dungeon:spoiled_food` (`minecraft:rotten_flesh` by default) empty all slots, apply a 30 second cooldown, and deal 1 starvation damage.
- **Cake and feasts:** Placed blocks in `#sol_valheim_dungeon:sliceable_food` heal 4 health points whenever a slice or serving is taken.
- **Death and dimensions:** Dying clears your active slots, while returning from the End keeps them.

## Food Variety

Every unique food you eat is tracked permanently. Reaching set milestones unlocks variety tiers that grant permanent bonuses across death and relogs, replacing Spice of Life: Carrot Edition.

- **What counts:** A food counts if it restores at least `variety.minimumFoodValue` nutrition (5 by default) and passes the whitelist or blacklist. Spoiled food and `#sol_valheim_dungeon:not_food` never count, while low nutrition foods are still recorded so lowering the minimum later counts them retroactively.
- **Tiers:** `variety.tiers` sets how many unique foods each tier requires (5 to 55 in steps of 5 by default). You can add as many thresholds as you want in any order.
- **Default rewards per tier:** +4 max health (2 hearts), +1% total attack damage, and +2% spell power for Iron's Spells 'n Spellbooks and Spell Engine when those mods are installed. Every reward can be tuned from 0 (disabled) to 100.
- **Custom rewards:** `varietyRewards.attributesPerTier` scales any attribute with every tier, `varietyRewards.attributesAtTier` unlocks a fixed attribute bonus at a specific tier, and `varietyRewards.effectsAtTier` grants permanent status effects starting at a specific tier. All three lists start empty.
- **Player feedback:** Food tooltips show whether you have already eaten an item. Eating a new food spawns particles, and unlocking a tier displays a message with particles and a sound, each toggled independently on the client.
- **Food Book:** Craft a Food Book from a book and a carrot to open a vanilla style index showing eaten and not eaten foods alongside your current tier and active stat bonuses.
- **Migrating from Carrot Edition:** Remove Spice of Life: Carrot Edition before loading your world. On each player's first join without it, their eaten foods are imported automatically and Carrot Edition's old health bonus is cleared. Because NeoForge strips removed mod data on the next player save, this import runs on that first join only.

### Tags

| Tag | Type | Effect |
|---|---|---|
| `#sol_valheim_dungeon:spoiled_food` | Item | Empties every slot and deals 1 starvation damage |
| `#sol_valheim_dungeon:not_food` | Item | Ignored completely by this mod |
| `#sol_valheim_dungeon:always_edible` | Item | Can be eaten even when all three slots are full |
| `#sol_valheim_dungeon:low_nutrients` | Item | Fixed +1 health, 5 regen ticks, and 5 minutes |
| `#sol_valheim_dungeon:high_nutrients` | Item | Fixed +14 health, 70 regen ticks, and 60 minutes |
| `#sol_valheim_dungeon:sliceable_food` | Block and Item | Heals 4 health points per slice or serving taken |

## Configuration

Settings use [Slate Config](https://github.com/MadeInChinga/slate-config) (bundled inside each jar) and can be edited in game from NeoForge's mod list or Fabric's Mod Menu. Client options are always editable, while server rules can be edited from the title screen, by a singleplayer or LAN host, or by level 2+ operators on a server, syncing automatically to everyone online.

Config files live at `config/sol_valheim_dungeon-server.toml` and `config/sol_valheim_dungeon-client.toml`. Running `/reload` on a server reloads the server config file.

| Setting | Default | Description |
|---|---|---|
| `health.baseHealth` | `10` | Max health with all slots empty, in health points (2 to 20) |
| `health.totalHealth` | `100` | Maximum total health from base health plus active food slots (20 to 800) |
| `regeneration.baseRegenRate` | `110` | Ticks needed to heal 1 health point with empty slots (20 to 200) |
| `regeneration.regenCooldown` | `60` | Ticks regeneration pauses after taking damage (0 disables, 1 to 19 count as 20) |
| `regeneration.disableRegeneration` | `false` | Disables all health regeneration from food |
| `food.foodDuration` | `180` | Duration multiplier factor (60 to 600) |
| `food.bonusDuration` | `true` | Adds +20% duration for foods with a max stack size of 16 or less |
| `food.allowEarlyRefresh` | `true` | Allows refreshing an active food at any time, or only in its last 30 seconds when off |
| `food.refreshHeals` | `false` | Heals when refreshing a food that is already active |
| `food.allowSaturation` | `false` | Keeps Saturation and Farmer's Delight Nourishment and Comfort after eating |
| `food.sleepDepletion` | `false` | Halves remaining time on active slots when sleeping through the night |
| `emptySlot.timeoutDamage` | `false` | Deals 1 starvation damage whenever a food slot expires |
| `emptySlot.timeoutMessage` | `false` | Shows a reminder message above the hotbar when a slot expires |
| `emptySlot.timeoutSound` | `false` | Plays a sound effect when a slot expires |
| `emptySlot.timeoutSoundId` | `minecraft:entity.player.burp` | Sound event ID played when `timeoutSound` is enabled |
| `variety.enabled` | `true` | Tracks unique foods eaten and unlocks permanent tier bonuses |
| `variety.tiers` | `5` to `55` in steps of 5 | Unique foods required for each tier, in any order |
| `variety.minimumFoodValue` | `5` | Minimum nutrition in half drumsticks required to count toward variety |
| `variety.whitelist`, `variety.blacklist` | empty | Item IDs, `*` wildcards, or `#tags` (a populated whitelist ignores the blacklist) |
| `variety.resetOnDeath` | `false` | Resets eaten food history and variety tiers on death |
| `variety.survivalOnly` | `false` | Only counts foods eaten in Survival mode |
| `varietyRewards.healthPerTier` | `4` | Extra max health per tier in health points (0 to 100) |
| `varietyRewards.damagePercentPerTier` | `1` | Percentage bonus to total attack damage per tier (0 to 100) |
| `varietyRewards.ironsSpellPower`, `...PercentPerTier` | `true`, `2` | Iron's Spells 'n Spellbooks spell power per tier |
| `varietyRewards.spellEngineSpellPower`, `...PercentPerTier` | `true`, `2` | Spell Engine generic spell power per tier |
| `varietyRewards.attributesPerTier` | empty | `"<attribute> <amount> [operation]"`, scaled by the current tier |
| `varietyRewards.attributesAtTier` | empty | `"<tier> <attribute> <amount> [operation]"`, unlocked at that tier |
| `varietyRewards.effectsAtTier` | empty | `"<tier> <effect> [level]"`, permanent effect starting at that tier |
| `hud.preset` | `bottom_right` | HUD placement preset (`default`, `bottom_left`, `bottom_right`, or `custom`) |
| `hud.x`, `hud.y`, `hud.scale` | `47`, `-39`, `0.9` | Position offsets and scale used when `hud.preset` is `custom` |
| `variety.tooltip`, `messagesAboveHotbar`, `sounds`, `particles` | `true` | Client toggles for food variety feedback |

Attribute operations accept `add_value` (default), `add_multiplied_base`, and `add_multiplied_total`. Amounts ending in `%` are divided by 100, so `minecraft:generic.movement_speed 5% add_multiplied_base` grants +5% movement speed. Unknown attributes or effects are skipped with a single log warning.

## Compatibility

- **Ares HUD** (NeoForge): Food slots render directly inside Ares HUD layouts, including Finality, while this mod's built in HUD hides automatically.
- **Spice of Life: Valheim Reforged** and **SOL: Valheim**: Marked incompatible. When a player with a leftover Reforged health modifier joins, that modifier is cleared and base max health is restored to vanilla.
- **Spice of Life: Carrot Edition**: Marked incompatible, since food variety replaces it. Previously eaten foods are imported on first join.
- **Iron's Spells 'n Spellbooks** and **Spell Engine**: Optional. Variety tiers grant spell power attributes automatically while either mod is installed.

## Building

[Slate Config](https://github.com/MadeInChinga/slate-config) is resolved from the local Maven repository until published. Publish Slate Config to `~/.m2` first, then build this repository:

```bash
# In the Slate Config repository
./gradlew publishLocal

# In this repository
./gradlew build
```

Both loader jars are written to `build/distributions` with Slate Config bundled inside.

## Credits and License

Based on [SOL: Valheim](https://github.com/txnimc/sol_valheim) by vice and txnimc, through the [fork by AbyssLasea](https://github.com/RainLasea/sol_valheim) (1.4.7).

Modified by Exers starting 2026-11-27: dropped Forge, Minecraft 1.20.1, Cloth Config, drinks, speed bonuses, hunger costs, and KubeJS/datapack hooks, rewrote the food rules, HUD, config, and networking, and added Ares HUD support plus food variety tiers. Food variety reproduces the behavior of Spice of Life: Carrot Edition by Cazsius without sharing any code or assets.

Licensed under the GNU Lesser General Public License v3.0 or later. See [LICENSE](LICENSE).
