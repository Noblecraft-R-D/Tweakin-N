# Tweakin-N

[简体中文](README.zh-CN.md) · [Download Tweakin-N 0.1.0-beta.2](https://github.com/Noblecraft-R-D/Tweakin-N/raw/refs/heads/main/downloads/Tweakin-N-0.1.0-beta.2.jar)

On our old survival server, you could repair a chipped anvil with an iron block. You could also pick up a chicken and float down a cliff. We wanted to keep both when we moved Noblecraft to Paper 26.3.

We used our server wiki as a guide to reimplement 19 features from [sachingorkar's Tweakin](https://github.com/sachingorkar102/Tweakin). We wrote Tweakin-N from scratch with the Paper API and maintain it independently.

## Try it on a test server

If you're switching from Tweakin, remove the old JAR first. Tweakin-N pauses all its features while the original plugin runs. Your old settings, permissions and stored items won't carry over.

1. Stop the server, put the JAR in `plugins/` and start Paper with Java 25.
2. Run `/twn list` to see which features you can use. For a quick test, right-click a chicken with an empty hand and step off a low ledge. Sneak to put the chicken down.
3. Open [config.yml](src/main/resources/config.yml) in `plugins/Tweakin-N/`. Set `modules.<key>.enabled` for each feature. Use `disabled-worlds` to exclude worlds for one feature or for the whole plugin. You can edit the Chinese messages in [messages.yml](src/main/resources/messages.yml).
4. Run `/twn reload` to apply changes to both files. If either file fails to parse, you'll keep the previous settings. Restart the server whenever you replace the JAR.

Players get `tweakinn.list` and `tweakinn.use.<key>` by default. World events such as creeper explosions follow the global and per-world settings. Operators get `tweakinn.admin` by default, which lets them check integrations with `/twn status` and run `/twn reload`.

The two cauldron recipes have separate switches, so you'll find 20 keys for 19 features.

## On by default

| What to do | Config key |
|---|---|
| Right-click an adult chicken with shears for a feather. This hurts the chicken. | chicken-shearing |
| Pick up a chicken to slow your fall. Sneak to release it. | grab-chicken |
| Press jump while steering a boat on water or land. Release the key between jumps. | jumpy-boats |
| Right-click a worn anvil with an iron block to repair one stage. | anvil-repair |
| Drop concrete powder from your inventory into a cauldron full of water. It hardens if it lands within 100 ticks (about 5 seconds). | cauldron-concrete |
| Drop dirt into a cauldron full of water to make mud. The same 100-tick limit applies. Neither recipe uses up the water. | cauldron-mud |
| The book on a lectern returns to page one when the last reader closes it. | lectern-page-reset |
| Sneak and break grass or crops with a hoe to harvest a 3×3 area, or 5×5 with diamond or netherite. Young crops break too. | hoe-harvesting |
| Sneak and right-click your own cat or wolf with an empty hand to pet it. | pat-dogs |
| Each creeper explosion has a 10% chance of adding firework particles and sounds. Damage stays the same. | confetti-creepers |
| Use a name tag called `silence` or `unsilence` on an animal to mute it or restore its sounds. | silence-mobs |
| Use a poisonous potato on a baby animal to keep it young. **This is permanent by default.** | poison-potato-usage |
| Right-click a note block with a mob head on top to play its sound. | noteblock-mob-sounds |
| Right-click a ladder with another ladder to extend it down by one block. | better-ladder |
| Right-click an unwaxed sign with an empty hand to edit the side you face. | better-sign-edit |

## Off by default

| What changes when enabled | Config key |
|---|---|
| Use shears on a nonempty item frame to hide or show the frame. This feature stays off while InvisibleItemFrames runs. | shear-item-frame |
| In your survival inventory, pick up a stack and right-click a lava bucket. Right-click the same slot again within 60 ticks to destroy the whole stack. Close your inventory to cancel. | lava-bucket-trash-can |
| Sneak and use flint and steel inside a closed obsidian outline to light an irregular portal. Vanilla still chooses the exit. | custom-shaped-portals |
| Leave an item and lapis in an enchanting table for your next visit. Only one player can use it at a time. | lapis-in-table |
| Throw a Channeling trident upward from Y 310–320 in the Overworld. If it peaks at Y 350–365, it can start a thunderstorm for 5 extra durability. | storm-channeling |

**Empty enchanting tables before you uninstall Tweakin-N.** Items stay in the block, so replacing it with a world editor can erase them. You can retrieve items after you turn the feature off. To recover another player's items as an admin, sneak and right-click the table with an empty hand.

## What we tested

Beta 2 passed all 40 checks across 19 features on Paper 26.3 build 258 with Java 25. We used a simulated player and server events. We haven't tested with a Minecraft client or verified the WorldGuard, ItemsAdder or CoreProtect integrations. Check region protection and item recovery on your server before you enable enchanting table storage.

## Build

Use JDK 25 and Gradle 9.2.1. Run `gradle build` from the repository root. The build runs the standalone checks against the packaged plugin and writes `out/libs/Tweakin-N-0.1.0-beta.2.jar`.
