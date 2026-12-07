# Spice Of Life: Valheim Dungeon Edition

Is a blend of SoL: Carrot Edition + SoL: Valheim, these two systems make a perfect fit together to encourage food variety as well as focusing some progress in trying such food variety, addittionally, Dungeon Edition has built-in support for two big magic mods, Iron's Spells 'n Spellbooks and Spell Engine, making it ideal for RPG modpacks with such mods that want to avoid constant repetitive food management and turn it into a fun, rewarding and adventure compatible system.

# Food System:

- **Food bonuses:** Vanilla saturation/hunger system is removed, instead food acts as the main source of health regeneration as well as hit points themselves, from a general rule, the rarer and more ingredients in a food, the more hit points and health regen it will have
- - **Three food slots:** Only 3 slots can be active at a time, the total sum of them will result in the bonus value, foods like an enchanted golden apple with buff effects can still be eaten even with the 3 slots full to get only the effects.
- **Eating heals:** new foods heal by their nutrition value, while refreshing an active slot only heals if `refreshHeals` is turned on
- **Max health:** food adds on top of `baseHealth` up to `totalHealth` via attribute modifiers so gear and other mods still stack, and losing a slot only clamps your health down to the new max (recommended to add a mod like attributefix)
- **Regeneration:** heals 1 health point every `baseRegenRate` ticks minus active food bonuses (at most once every 10 ticks), pausing for `regenCooldown` ticks after damage while vanilla hunger regen stays off
- **Spoiled food:** items in `#sol_valheim_dungeon:spoiled_food` (`minecraft:rotten_flesh` by default) clear all slots, add a 30 second cooldown, and deal 1 starvation damage
- **Cake and feasts:** placed blocks in `#sol_valheim_dungeon:sliceable_food` heal 4 health points whenever you take a slice or serving
- **Death and dimensions:** dying clears your active slots while leaving the End keeps them

## Food Variety

Every unique food you eat adds a point for a milestone, achieveing a milestone gives permanent attributes buffs like hit points.

- **Unique foods:** foods need at least `variety.minimumFoodValue` nutrition (5 by default) and have to pass the whitelist or blacklist, while spoiled food and `#sol_valheim_dungeon:not_food` never count
- **Tiers:** `variety.tiers` sets how many unique foods each tier takes (5 to 55 in steps of 5 by default) and you can add as many thresholds as you want in any order
- **Default rewards per tier:** +4 max health (2 hearts), +1% total attack damage, and +2% spell power for Iron's Spells 'n Spellbooks and Spell Engine when installed, all tunable from 0 (off) to 100
- **Custom rewards:** `varietyRewards.attributesPerTier` scales any attribute per tier, `varietyRewards.attributesAtTier` unlocks a fixed attribute at a tier, and `varietyRewards.effectsAtTier` gives permanent effects starting at a tier
- **Tooltips:** food tooltips show whether you have eaten an item, new foods spawn particles, and unlocking a tier plays a sound with particles and a message (all toggled individually on the client)
- **Food Book:** craft it from a book and a carrot to browse eaten and not eaten foods along with your current tier and active bonuses
- **Coming from Carrot Edition:** remove Spice of Life: Carrot Edition before loading your world so your eaten foods import automatically and its old health bonus gets cleared on your first join (NeoForge drops removed mod data on the next save)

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

Settings run on [Slate Config](https://github.com/MadeInChinga/slate-config) (bundled inside each jar) and can be edited in game from NeoForge's mod list or Fabric's Mod Menu.

Files live at `config/sol_valheim_dungeon-server.toml` and `config/sol_valheim_dungeon-client.toml`, and `/reload` reloads server rules on the fly.

| Setting | Default | Description |
|---|---|---|
| `health.baseHealth` | `10` | Max health with empty slots in health points (2 to 20) |
| `health.totalHealth` | `100` | Max total health from base health and food slots (20 to 800) |
| `regeneration.baseRegenRate` | `110` | Ticks to heal 1 health point with empty slots (20 to 200) |
| `regeneration.regenCooldown` | `60` | Ticks regen pauses after damage (0 disables, 1 to 19 count as 20) |
| `regeneration.disableRegeneration` | `false` | Turns off all health regen from food |
| `food.foodDuration` | `180` | Duration multiplier factor (60 to 600) |
| `food.bonusDuration` | `true` | Adds +20% duration for foods stacking to 16 or less |
| `food.allowEarlyRefresh` | `true` | Refresh an active food anytime instead of only in its last 30 seconds |
| `food.refreshHeals` | `false` | Heals when refreshing a food already in a slot |
| `food.allowSaturation` | `false` | Keeps Saturation and Farmer's Delight Nourishment and Comfort after eating |
| `food.sleepDepletion` | `false` | Halves remaining slot time when sleeping through the night |
| `emptySlot.timeoutDamage` | `false` | Deals 1 starvation damage whenever a slot expires |
| `emptySlot.timeoutMessage` | `false` | Shows a hotbar reminder when a slot expires |
| `emptySlot.timeoutSound` | `false` | Plays a sound when a slot expires |
| `emptySlot.timeoutSoundId` | `minecraft:entity.player.burp` | Sound event played when `timeoutSound` is on |
| `variety.enabled` | `true` | Tracks unique foods eaten and unlocks tier bonuses |
| `variety.tiers` | `5` to `55` in steps of 5 | Unique foods required for each tier, in any order |
| `variety.minimumFoodValue` | `5` | Minimum nutrition in half drumsticks to count toward variety |
| `variety.whitelist`, `variety.blacklist` | empty | Item IDs, `*` wildcards, or `#tags` (a populated whitelist ignores the blacklist) |
| `variety.resetOnDeath` | `false` | Resets eaten food history and variety tiers on death |
| `variety.survivalOnly` | `false` | Only counts foods eaten in Survival mode |
| `varietyRewards.healthPerTier` | `4` | Extra max health per tier in health points (0 to 100) |
| `varietyRewards.damagePercentPerTier` | `1` | Extra attack damage percentage per tier (0 to 100) |
| `varietyRewards.ironsSpellPower`, `...PercentPerTier` | `true`, `2` | Iron's Spells 'n Spellbooks spell power per tier |
| `varietyRewards.spellEngineSpellPower`, `...PercentPerTier` | `true`, `2` | Spell Engine generic spell power per tier |
| `varietyRewards.attributesPerTier` | empty | `"<attribute> <amount> [operation]"` scaled by tier |
| `varietyRewards.attributesAtTier` | empty | `"<tier> <attribute> <amount> [operation]"` unlocked at that tier |
| `varietyRewards.effectsAtTier` | empty | `"<tier> <effect> [level]"` permanent effect starting at that tier |
| `hud.preset` | `bottom_right` | HUD placement preset (`default`, `bottom_left`, `bottom_right`, or `custom`) |
| `hud.x`, `hud.y`, `hud.scale` | `47`, `-39`, `0.9` | Position offsets and scale for the `custom` preset |
| `variety.tooltip`, `messagesAboveHotbar`, `sounds`, `particles` | `true` | Client toggles for food variety feedback |

Attribute operations accept `add_value` (default), `add_multiplied_base`, and `add_multiplied_total` with `%` amounts divided by 100 (for example `minecraft:generic.movement_speed 5% add_multiplied_base`), and unknown attributes or effects are skipped with one log warning.

## Compatibility

- **Ares HUD** (NeoForge): food slots render directly inside Ares HUD layouts including Finality, hiding this mod's built in HUD automatically
- **Spice of Life: Valheim Reforged** and **SOL: Valheim**: incompatible because both replace hunger, and any leftover Reforged health modifier on a player is cleared on join
- **Spice of Life: Carrot Edition**: incompatible since food variety replaces it, and previously eaten foods import automatically on first join
- **Iron's Spells 'n Spellbooks** and **Spell Engine**: optional, granting spell power bonuses per variety tier whenever either mod is installed

## Building

[Slate Config](https://github.com/MadeInChinga/slate-config) is resolved from your local Maven repository until published, so publish it to `~/.m2` first and then build this repo:

```bash
# In the Slate Config repository
./gradlew publishLocal

# In this repository
./gradlew build
```

Both loader jars end up in `build/distributions` with Slate Config bundled inside.

## Credits and License

Based on [SOL: Valheim](https://github.com/txnimc/sol_valheim) by vice and txnimc through the [fork by AbyssLasea](https://github.com/RainLasea/sol_valheim) (1.4.7), rewritten by Exers, and food variety tiers inspired by Spice of Life: Carrot Edition by Cazsius.

Licensed under the GNU Lesser General Public License v3.0 or later, see [LICENSE](LICENSE).
