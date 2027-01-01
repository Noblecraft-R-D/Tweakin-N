# Tweakin-N

[简体中文](README.zh-CN.md) / [Download JAR](https://github.com/Noblecraft-R-D/Tweakin-N/releases/download/v9.0.0-N.26.3-dev.3/Tweakin-N-9.0.0-N.26.3-dev.3.jar) / [Download source](https://github.com/Noblecraft-R-D/Tweakin-N/archive/refs/heads/main.zip) / [Build the JAR](#build-the-jar)

We ported sachingorkar’s [Tweakin](https://github.com/sachingorkar102/Tweakin) to Paper 26.3. Noblecraft R&D maintains this version as Tweakin-N.

See [sachingorkar’s original Spigot page](https://www.spigotmc.org/resources/tweakin-1-17-1-21-7.93444/) for an overview of Tweakin’s features.

## Configuration and permissions

- Starting with `dev.2`, change `language: en_US` to `language: zh_CN` in `plugins/Tweakin-N/config.yml` and run `/tw reload` to switch the whole server to Simplified Chinese. English is the default. Commands and config keys stay the same.
- Open the menu with `/twn` or `/tw toggle`.
- Operators have `tweakin.command.*` by default. You can grant `tweakin.command.toggle` for menu access and `tweakin.command.set` for changing settings. Permission checks are off by default. To restrict a tweak, enable `check-permissions` for it and grant the permission listed in the config comments. To exclude worlds, add their names to that tweak’s `black-list-worlds`.

## Tweaks and defaults

The values below apply once you enable a tweak. At normal server speed, 20 ticks equal one second.

### Building and blocks

| Config key | How it works |
|---|---|
| `anvil-repair` | Right-click a damaged anvil with an iron block. Each block repairs one stage of damage. Sneaking prevents the repair. |
| `better-ladder` | Sneak and right-click either end of a ladder with an empty hand to travel to the other end. To extend it downward, hold another ladder and right-click the existing one. |
| `reach-around` | Hold a block and right-click the air at a ledge to extend the platform or place a block underneath the one you’re standing on. Toggle with `/togglereacharound`. |
| `trowel` | Right-click a block with the trowel. It picks a random block from your hotbar and places it on the face you clicked. |
| `rotation-wrench` | Right-click logs, pistons or stairs with a wrench to rotate them. |
| `bottled-cloud` | At Y 190–210, right-click the air with a glass bottle to collect a cloud. Right-click the air with the filled bottle to release the cloud, then right-click the cloud with a block to start building in midair. |
| `fast-leaf-decay` | When a leaf block starts to decay, nearby leaves that qualify for natural decay disappear within 10 seconds. Persistent leaves placed by players stay in place. |
| `burn-vine-tip` | Right-click the tip of a vine with flint and steel to stop it spreading. |
| `recyclable-wax` | Scrape wax off copper with an axe to get a honeycomb back. |
| `block-always-drops` | In Survival, you can mine an ender chest without Silk Touch and get the chest back. Glass, glass panes and budding amethyst still require Silk Touch by default. |
| `custom-shaped-portals` | You can mix obsidian and crying obsidian in a Nether portal frame and build shapes such as an L. The default limits are 20 blocks wide and 40 blocks tall. |
| `noteblock-mob-sounds` | Attach a supported mob head to the side of a note block. When the block plays, you’ll hear the mob’s sound at the pitch you set on the block. |
| `better-sign-edit` | Sneak and right-click a sign with an empty hand to edit it. Waxed signs stay locked. |
| `shear-item-frame` | Put an item in a frame, then right-click the frame with shears. The frame disappears and the item stays visible. |
| `better-armorstands` | New armor stands have arms. Look at one and run `/as` to edit it or choose from 22 poses. |
| `armorstand-wand` | Enable `better-armorstands` as well. Right-click the air with the wand to edit the nearest armor stand. Sneak and right-click the air to return to the last stand you edited. |

### Inventory, crafting and tools

| Config key | How it works |
|---|---|
| `shulker-box-preview` | Shift-right-click a shulker box or ender chest in your inventory to open it. By default, you can move items in and out of shulker boxes. Enable `preview-only` to make them read-only. |
| `lava-bucket-trash-can` | Pick up a stack with your cursor and right-click a lava bucket in your inventory. **This destroys the entire stack without asking for confirmation.** You keep the lava bucket. |
| `lapis-in-table` | When you close the enchanting table, the lapis and the item stay in it. The next player can take both. |
| `better-grindstone` | Put an enchanted item in the top slot of a grindstone and a plain book in the bottom slot to transfer the enchantments to the book. **Taking the enchanted book consumes the original item.** |
| `armored-elytra` | Put a chestplate in the left anvil slot and elytra in the right. Crafting armored elytra costs 10 levels. To separate the two pieces, drop the armored elytra on the ground and let an anvil fall on them. |
| `armor-right-click` | Right-click a piece of armor in your inventory or hold it in your main hand and right-click the air. It swaps places with the armor you’re wearing in that slot. |
| `crafting-table-on-stick` | Shift-right-click the Crafting Table on Stick in your inventory to open a 3×3 crafting grid. This shortcut is off by default for regular crafting tables. |
| `infinity-water-bucket` | Put a water bucket in the left anvil slot and an Infinity book in the right to make an infinite water bucket for 2 levels. The bucket stays full after each use and has a 10-tick cooldown. |
| `infinite-firework` | Right-click a block with the plugin’s Infinite Firework to launch it without using it up. You can’t use it to boost elytra flight. Regular rockets are still single-use. |
| `mini-blocks` | Use a stonecutter to make miniature blocks for decoration. Each one is a player head with a block texture. The default recipe file includes 196 recipes. |
| `more-recipes` | Choose recipes in `more-recipes/more-recipes.yml`. Batch dyeing yields 8 beds. Only beds from this recipe stack up to 8. |
| `auto-recipe-unlock` | When players join the server, they unlock any recipes missing from their recipe book. |
| `lectern-page-reset` | When you close the reading screen, the book on the lectern returns to the first page. |
| `cauldron-concrete` | Drop concrete powder into a water cauldron to harden the whole stack. |
| `cauldron-mud` | Drop dirt into a water cauldron to turn the whole stack into mud. |

### Mobs and farming

| Config key | How it works |
|---|---|
| `chicken-shearing` | Right-click an adult chicken with shears. It takes damage and drops 1 feather. The shears have a 10-tick cooldown. By default, a sheared chicken drops no feathers when it dies. |
| `grab-chicken` | Right-click an adult chicken with an empty hand to carry it and gain Slow Falling. Click a block with an empty hand to put it down. |
| `pat-dogs` | Sneak and right-click a sitting, tamed wolf with an empty hand for a chance to heal it. Each wolf has a 60-tick cooldown. Petting cats is off by default. |
| `slime-in-bucket` | Right-click a tiny slime with an empty bucket in your main hand to catch it. Left-click a block to release it. With the matching resource pack, the bucket changes appearance when you hold it in a slime chunk below Y 256. |
| `poison-potato-usage` | Each poisonous potato you feed a baby animal has a 10% chance to poison it and stop it from growing up. |
| `animal-flee` | For 10 seconds after you hit a cow, sheep or other supported animal in melee, it tries to flee whenever you’re within 10 blocks. |
| `silence-mobs` | Right-click a mob with a name tag called `Silence` to mute it or `Unsilence` to restore its sounds. By default, you keep the tag and the mob keeps its name. |
| `shear-name-tag` | Sneak and right-click a mob with shears to remove its name and recover the name tag. This only works if someone used a name tag on the mob while this tweak was enabled. |
| `mob-heads` | Mobs can drop their heads when a player kills them. You can find drop rates for all 201 heads in `mob-heads/heads.yml`. |
| `villager-follow-emerald` | Hold an emerald block in either hand to lead nearby villagers. Villagers who are trading or sleeping stay put. |
| `villager-death-message` | Announce where a villager died in chat. |
| `wandering-trader-announcement` | Notify nearby players when a wandering trader appears. The default range is 60 blocks. |
| `confetti-creepers` | When a creeper’s fuse runs out, there’s a 10% chance it will set off fireworks instead of exploding. |
| `hoe-harvesting` | Sneak and break a crop with a hoe to harvest nearby crops at the same height. This also breaks immature crops. Wooden, stone and iron hoes cover a 3×3 area. Diamond and netherite hoes cover 5×5. |
| `better-bone-meal` | Use bone meal to make cacti and sugar cane grow taller, help nether wart mature or spread lily pads across nearby water. |

### Travel and combat

| Config key | How it works |
|---|---|
| `jumpy-boats` | Press the jump key while riding a boat to make the boat jump. This works on water and on land. The default jump modifier is 0.32, with a 15-tick cooldown. |
| `nether-portal-coords` | Right-click the purple part of a Nether portal with a compass in your main hand to save the equivalent coordinates in the other dimension. Once there, right-click the air to track that spot. List your world names in `world-pairs`. The default scale factor for X and Z is 8. |
| `compass-work-everywhere` | Hold a regular compass in your main hand as you travel through a portal to the Nether or the End. The compass points back to the spot where you arrived in that dimension. |
| `better-recovery-compass` | In the world where you last died, put a recovery compass in the top slot of a cartography table and an empty map in the bottom slot. The map shows the area around your last death. **Taking it consumes both items.** |
| `coordinate-hud` | Show coordinates, direction and time on the action bar every 2 ticks. Toggle with `/togglehud`. |
| `swing-through-grass` | Hit mobs through grass. |
| `snowball-knockback` | Snowballs and eggs knock targets back with a default multiplier of 0.8. They also deal 0.5 damage to players and mobs. |
| `water-extinguish` | A splash water bottle puts out fires on players and mobs within 2 blocks of where it hits. |
| `elytra-bombing` | While gliding with elytra, right-click the air with flint and steel or a fire charge. This uses 1 TNT from your inventory and drops it with the fuse lit. The cooldown is 60 ticks. |
| `storm-channeling` | From Y 310–320, throw a Channeling trident upward from your main hand. It needs more than 100 durability left. When it reaches Y 350–365, it starts a thunderstorm and loses an extra 100 durability. |
| `broadcast-sound-nerf` | Players more than 40 blocks from the event won’t hear the global sound when a wither spawns, the Ender Dragon dies or an End portal opens. |

## Build the JAR

The current build is `9.0.0-N.26.3-dev.3`. This repository contains our code, patches and tests. The build reads the [Tweakin 9.0.0 source snapshot](https://github.com/sachingorkar102/Tweakin/tree/8921ad8ce28a8edaffae67273baaa0c982a41634) and takes the command libraries, translations and optional integrations from the author’s [Tweakin 9.0.1](https://www.spigotmc.org/resources/tweakin-1-17-1-21-7.93444/) JAR.

On Windows, install Git, Node.js 22 or later, JDK 25 and PowerShell 7. Set `JAVA_HOME`. Run this command from the repository root, using the paths to a Paper 26.3 build 258 server you’ve started at least once and the original plugin JAR. The script only reads dependencies from the Paper directory.

```powershell
./build-paper.ps1 -Paper 'D:\Paper' -Original 'D:\Downloads\Tweakin-9.0.1.jar'
```

The first build needs an internet connection to download the upstream source and JetBrains annotations. You’ll find the plugin in `target/Tweakin-N-9.0.0-N.26.3-dev.3.jar`. See the [build notes](BUILD.md) for the patch format and test setup.
