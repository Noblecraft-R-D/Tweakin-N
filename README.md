# Tweakin-N

[简体中文](README.zh-CN.md) / [Download JAR](https://github.com/Noblecraft-R-D/Tweakin-N/releases/download/v9.0.0-N.26.3-dev.1/Tweakin-N-9.0.0-N.26.3-dev.1.jar) / [Download source](https://github.com/Noblecraft-R-D/Tweakin-N/archive/refs/heads/main.zip) / [Build the JAR](#build-the-jar)

We ported sachingorkar’s [Tweakin](https://github.com/sachingorkar102/Tweakin) to Paper 26.3. Noblecraft R&D maintains this version as Tweakin-N.

See [sachingorkar’s original Spigot page](https://www.spigotmc.org/resources/tweakin-1-17-1-21-7.93444/) for an overview of Tweakin’s features.

## Configuration and permissions

- Open the menu with `/twn` or `/tw toggle`.
- Operators have `tweakin.command.*` by default. You can grant `tweakin.command.toggle` for menu access and `tweakin.command.set` for changing settings. Permission checks are off by default. To restrict a tweak, enable `check-permissions` for it and grant the permission listed in the config comments. To exclude worlds, add their names to that tweak’s `black-list-worlds`.

## Tweaks and defaults

The values below apply once you enable a tweak. At normal server speed, 20 ticks equal one second.

### Building and blocks

| Config key | How it works |
|---|---|
| `anvil-repair` | Right-click a damaged anvil with an iron block. Each block repairs one stage. |
| `better-ladder` | Sneak and right-click either end of a ladder with an empty hand to travel quickly to the other end. Right-click with a ladder to extend it downward. |
| `reach-around` | Place blocks beyond a ledge or under the block you’re standing on. Toggle with `/togglereacharound`. |
| `trowel` | Right-click with the trowel to place a random block from your hotbar. |
| `rotation-wrench` | Right-click logs, pistons or stairs with a wrench to rotate them. |
| `bottled-cloud` | Fill a glass bottle at Y 190–210. Release the cloud, then right-click it with a block to start building in midair. |
| `fast-leaf-decay` | When a leaf starts to decay, nearby leaves eligible for decay follow within 10 seconds. |
| `burn-vine-tip` | Right-click the tip of a vine with flint and steel to stop it spreading. |
| `recyclable-wax` | Scrape wax off copper with an axe to get a honeycomb back. |
| `block-always-drops` | Ender chests drop intact. Glass, glass panes and budding amethyst still require Silk Touch by default. |
| `custom-shaped-portals` | Build portals in shapes such as an L and mix obsidian with crying obsidian. The default limits are 20 blocks wide and 40 high. |
| `noteblock-mob-sounds` | Attach a supported mob head to the side of a note block. Hit the block to hear the mob’s sound. |
| `better-sign-edit` | Sneak and right-click a sign with an empty hand to edit it. Waxed signs stay locked. |
| `shear-item-frame` | Right-click a filled item frame with shears to hide the frame. |
| `better-armorstands` | New armor stands have arms. Look at one and run `/as` to edit it or choose from 22 poses. |
| `armorstand-wand` | Right-click the air with the wand to edit a nearby stand. Also enable `better-armorstands`. |

### Inventory, crafting and tools

| Config key | How it works |
|---|---|
| `shulker-box-preview` | Shift-right-click a shulker box or ender chest in your inventory to open it. By default, you can move items in and out of shulker boxes. Enable `preview-only` to make them read-only. |
| `lava-bucket-trash-can` | **Deletes items immediately.** Pick up a stack with your cursor and right-click a lava bucket in your inventory. There’s no confirmation. |
| `lapis-in-table` | When you close the enchanting table, the lapis and the item stay in it. The next player can take both. |
| `better-grindstone` | Put an enchanted item in the top grindstone slot and one plain book below it to transfer the enchantments. |
| `armored-elytra` | Combine a chestplate on the left with elytra on the right in an anvil. The default cost is 10 levels. |
| `armor-right-click` | Right-click a piece of armor to swap it with the one you’re wearing. |
| `crafting-table-on-stick` | Shift-right-click the portable crafting table in your inventory to open a 3×3 grid. |
| `infinity-water-bucket` | Combine a water bucket and an Infinity book in an anvil for 2 levels. Placing water has a 10-tick cooldown. |
| `infinite-firework` | Launch a reusable rocket against a block. It won’t boost elytra flight. |
| `mini-blocks` | Make miniature blocks in a stonecutter. The bundled file has 196 recipes. |
| `more-recipes` | Choose recipes in `more-recipes/more-recipes.yml`. Batch dyeing yields 8 beds. Only beds from this recipe stack up to 8. |
| `auto-recipe-unlock` | Unlock recipes when players join. |
| `lectern-page-reset` | Closing a lectern returns the book to page one. |
| `cauldron-concrete` | Drop concrete powder into a water cauldron to harden the whole stack. |
| `cauldron-mud` | Drop dirt into a water cauldron to turn the whole stack into mud. |

### Mobs and farming

| Config key | How it works |
|---|---|
| `chicken-shearing` | Shear an adult chicken for a feather. The chicken takes damage and the shears have a 10-tick cooldown. |
| `grab-chicken` | Right-click an adult chicken with an empty hand to carry it and gain Slow Falling. Click a block with an empty hand to put it down. |
| `pat-dogs` | Sneak and right-click a sitting wolf with an empty hand for a chance to heal it. Cooldown is 60 ticks. Cats are off by default. |
| `slime-in-bucket` | Right-click a tiny slime with an empty bucket to catch it. Left-click a block to release it. Hold the bucket to detect slime chunks. |
| `poison-potato-usage` | Feed a baby animal a poisonous potato for a 10% chance to stop it growing. |
| `animal-flee` | Animals such as cows and sheep flee the player who hit them. They remember the player for 10 seconds. |
| `silence-mobs` | Use a name tag called `Silence` to mute a mob or `Unsilence` to restore its sounds. |
| `shear-name-tag` | Sneak and right-click with shears to recover a name tag. The mob must have been tagged while this tweak was on. |
| `mob-heads` | Mobs can drop their heads when a player kills them. You can find drop rates for all 201 heads in `mob-heads/heads.yml`. |
| `villager-follow-emerald` | Hold an emerald block to lead nearby villagers. |
| `villager-death-message` | Announce where a villager died in chat. |
| `wandering-trader-announcement` | Notify nearby players when a wandering trader appears. The default range is 60 blocks. |
| `confetti-creepers` | Creepers have a 10% chance of setting off fireworks instead of exploding. |
| `hoe-harvesting` | Sneak and break a crop with a hoe to harvest nearby crops. The hoe material determines the range. |
| `better-bone-meal` | Use bone meal on cactus, sugar cane, nether wart and lily pads. |

### Travel and combat

| Config key | How it works |
|---|---|
| `jumpy-boats` | Press jump in a boat. The default jump modifier is 0.32 with a 15-tick cooldown. |
| `nether-portal-coords` | Right-click a portal with a compass to record its coordinates in the other dimension. Set `world-pairs` to your world names. The default scale is 8. |
| `compass-work-everywhere` | Hold a compass when entering the Nether or the End to point it back to where you arrived. |
| `better-recovery-compass` | Put a recovery compass above an empty map in a cartography table to map your last death in the same dimension. |
| `coordinate-hud` | Show coordinates, direction and time on the action bar every 2 ticks. Toggle with `/togglehud`. |
| `swing-through-grass` | Hit mobs through grass. |
| `snowball-knockback` | Snowballs and eggs knock targets back with a default multiplier of 0.8. |
| `water-extinguish` | Splash water bottles put out burning players and mobs within 2 blocks. |
| `elytra-bombing` | While gliding, right-click with flint and steel or a fire charge to drop TNT from your inventory. Cooldown is 60 ticks. |
| `storm-channeling` | Throw a Channeling trident from Y 310–320. If it reaches Y 350–365, it starts a thunderstorm and costs an extra 100 durability. |
| `broadcast-sound-nerf` | Suppress global sounds for a Wither spawning, an Ender Dragon dying or an End portal opening more than 40 blocks away. |

## Build the JAR

The current build is `9.0.0-N.26.3-dev.1`. This repository contains our code, patches and tests. The build reads the [Tweakin 9.0.0 source snapshot](https://github.com/sachingorkar102/Tweakin/tree/8921ad8ce28a8edaffae67273baaa0c982a41634) and takes the command libraries, translations and optional integrations from the author’s [Tweakin 9.0.1](https://www.spigotmc.org/resources/tweakin-1-17-1-21-7.93444/) JAR.

On Windows, install Git, Node.js 22 or later, JDK 25 and PowerShell 7. Set `JAVA_HOME`. Run this command from the repository root, using the paths to a Paper 26.3 build 258 server you’ve started at least once and the original plugin JAR. The script only reads dependencies from the Paper directory.

```powershell
./build-paper.ps1 -Paper 'D:\Paper' -Original 'D:\Downloads\Tweakin-9.0.1.jar'
```

The first build needs an internet connection to download the upstream source and JetBrains annotations. You’ll find the plugin in `target/Tweakin-N-9.0.0-N.26.3-dev.1.jar`. See the [build notes](BUILD.md) for the patch format and test setup.
