# Tweakin-N

[简体中文](README.zh-CN.md) · [Download source](https://github.com/Noblecraft-R-D/Tweakin-N/archive/refs/heads/main.zip) · [Build the JAR](#build-the-jar)

We ported sachingorkar’s [Tweakin](https://github.com/sachingorkar102/Tweakin) to Paper 26.3. Noblecraft R&D maintains this version as Tweakin-N.

Our first betas covered the 19 tweaks we found on our old server wiki. For this version we went back to the original source and kept the admin menu and all 57 switches. **All 57 tweaks are disabled on a fresh install.**

## Moving from an older version

If you run Tweakin-N 0.1.0 Beta, have players empty their enchanting tables before you stop the server. Back up the worlds and plugin folder, then move the old JAR and `plugins/Tweakin-N/` out of the server. This version replaces the old `modules` layout and `tweakinn.*` permissions. If it finds the old config, it stops loading and leaves the file intact.

Run only one copy. Tweakin-N won’t load alongside the original Tweakin. We haven’t tested item migration on a production world.

## Configuration and permissions

- Open the menu with `/twn` or `/tw toggle`. Left-click a tweak to switch it on or off. Close the menu to apply your changes. Right-click to see settings in chat. Click a setting to fill in the command, then enter a number, `true` or `false`.
- `/tw toggle jumpy-boats` switches boat jumping on or off. Check it with `/tw status jumpy-boats`. To set the cooldown to 30 ticks, run `/tw set jumpy-boats cooldown 30`. Changing a setting won’t enable the tweak.
- `/tw tweak-list` lists the switches. Edit lists, world names and text in `plugins/Tweakin-N/config.yml`, then run `/tw reload`. **Use the menu or commands for switches.** Reloading writes the menu state back to the file.
- Operators have `tweakin.command.*` by default. Grant `tweakin.command.toggle` for the menu and `tweakin.command.set` for settings. Individual tweaks default to `check-permissions: false`. Turn it on to enforce the permission nodes listed in the config comments. Use a tweak’s `black-list-worlds` to exclude worlds where available.

## Tweaks and defaults

The values below apply once you enable a tweak. At normal server speed, 20 ticks equal one second.

### Building and blocks

| Config key | How it works |
|---|---|
| `anvil-repair` | Right-click a damaged anvil with an iron block. Each block repairs one stage. |
| `better-ladder` | Sneak and right-click the end of a ladder with an empty hand to go up or down. Hold a ladder to extend it downward. |
| `reach-around` | Place blocks beyond a ledge or under the block you’re standing on. Toggle with `/togglereacharound`. |
| `trowel` | Right-click with the trowel to place a random block from your hotbar. |
| `rotation-wrench` | Right-click logs, pistons or stairs with a wrench to rotate them. |
| `bottled-cloud` | Fill a glass bottle at Y 190–210. Release the cloud, then right-click it with a block to start building in midair. |
| `fast-leaf-decay` | When a leaf starts to decay, nearby leaves eligible for decay follow within 10 seconds. |
| `burn-vine-tip` | Right-click the tip of a vine with flint and steel to stop it spreading. |
| `recyclable-wax` | Scrape wax off copper with an axe to get a honeycomb back. |
| `block-always-drops` | Ender chests drop intact. Glass, glass panes and budding amethyst still require Silk Touch by default. |
| `custom-shaped-portals` | Build portals in shapes such as an L and mix obsidian with crying obsidian. The default limits are 20 blocks wide and 40 high. |
| `noteblock-mob-sounds` | Attach a supported mob head to the side of a note block to play that mob’s sound. |
| `better-sign-edit` | Sneak and right-click a sign with an empty hand to edit it. Waxed signs stay locked. |
| `shear-item-frame` | Right-click a filled item frame with shears to hide the frame. |
| `better-armorstands` | New armor stands have arms. Look at one and run `/as` to edit it or choose from 22 poses. |
| `armorstand-wand` | Right-click the air with the wand to edit a nearby stand. Also enable `better-armorstands`. |

### Inventory, crafting and tools

| Config key | How it works |
|---|---|
| `shulker-box-preview` | Shift-right-click a shulker box or ender chest in your inventory. Set `preview-only` to make shulker boxes read-only. |
| `lava-bucket-trash-can` | **Deletes items immediately.** Pick up a stack with your cursor and right-click a lava bucket in your inventory. There’s no confirmation. |
| `lapis-in-table` | Leave lapis and the item you’re enchanting in the table. The next player can take them. |
| `better-grindstone` | Put an enchanted item in the top grindstone slot and one plain book below it to transfer the enchantments. |
| `armored-elytra` | Combine a chestplate on the left with elytra on the right in an anvil. The default cost is 10 levels. |
| `armor-right-click` | Right-click a piece of armor to swap it with the one you’re wearing. |
| `crafting-table-on-stick` | Shift-right-click the portable crafting table in your inventory to open a 3×3 grid. |
| `infinity-water-bucket` | Combine a water bucket and an Infinity book in an anvil for 2 levels. Placing water has a 10-tick cooldown. |
| `infinite-firework` | Launch a reusable rocket against a block. It won’t boost elytra flight. |
| `mini-blocks` | Make miniature blocks in a stonecutter. The bundled file has 196 recipes. |
| `more-recipes` | Choose individual recipes in `more-recipes/more-recipes.yml`. Batch dyeing makes eight beds that stack together. Other beds keep their normal limit. |
| `auto-recipe-unlock` | Unlock recipes when players join. |
| `lectern-page-reset` | Closing a lectern returns the book to page one. |
| `cauldron-concrete` | Drop concrete powder into a water cauldron to harden the whole stack. |
| `cauldron-mud` | Drop dirt into a water cauldron to turn the whole stack into mud. |

### Mobs and farming

| Config key | How it works |
|---|---|
| `chicken-shearing` | Shear an adult chicken for a feather. The chicken takes damage and the shears have a 10-tick cooldown. |
| `grab-chicken` | Right-click an adult chicken with an empty hand to carry it and gain Slow Falling. Click a block to put it down. |
| `pat-dogs` | Sneak and right-click a sitting wolf with an empty hand for a chance to heal it. Cooldown is 60 ticks. Cats are off by default. |
| `slime-in-bucket` | Scoop up a tiny slime with an empty bucket. Left-click a block to release it. Hold the bucket to detect slime chunks. |
| `poison-potato-usage` | Feed a baby animal a poisonous potato for a 10% chance to stop it growing. |
| `animal-flee` | Animals such as cows and sheep flee the player who hit them. They remember the player for 10 seconds. |
| `silence-mobs` | Use a name tag called `Silence` to mute a mob or `Unsilence` to restore its sounds. |
| `shear-name-tag` | Sneak and right-click with shears to recover a name tag. The mob must have been tagged while this tweak was on. |
| `mob-heads` | Player kills can drop mob heads. Set the odds for the 201 heads in `mob-heads/heads.yml`. |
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

## What we tested

We ran the [server tests](lab-tests/checks.txt) twice on Paper 26.3 build 258 with Java 25. Simulated players and server events exercised at least one path through each of the 57 tweaks in both runs. We also checked menu saves, permissions, reloads and cleanup after disabling everything. The tests forced some random outcomes and used custom trident heights and world pairs.

We haven’t checked visuals, sounds or controls in a Minecraft client, simultaneous access to the same container, or integrations with plugins such as WorldGuard and ItemsAdder.

## Build the JAR

The current build is `9.0.0-N.26.3-dev.1`. This repository contains our code, patches and tests. The build reads the [Tweakin 9.0.0 source snapshot](https://github.com/sachingorkar102/Tweakin/tree/8921ad8ce28a8edaffae67273baaa0c982a41634) and takes the command libraries, translations and optional integrations from the author’s [Tweakin 9.0.1](https://www.spigotmc.org/resources/tweakin-1-17-1-21-7.93444/) JAR. We don’t distribute a compiled JAR for this version here.

On Windows, install Git, Node.js 22 or later, JDK 25 and PowerShell 7. Set `JAVA_HOME`. Run this command from the repository root, using the paths to a Paper 26.3 build 258 server you’ve started at least once and the original plugin JAR. The script only reads dependencies from the Paper directory.

```powershell
./build-paper.ps1 -Paper 'D:\Paper' -Original 'D:\Downloads\Tweakin-9.0.1.jar'
```

The first build downloads the upstream source and JetBrains annotations. The plugin lands in `target/Tweakin-N-9.0.0-N.26.3-dev.1.jar`. See [build notes](BUILD.md) for the patch format and test setup.
