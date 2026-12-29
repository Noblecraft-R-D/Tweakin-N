# Tweakin-N

[简体中文](README.zh-CN.md) · [Download 0.1.0-beta.2](https://github.com/Ziang-Wang58/Tweakin-N/raw/refs/heads/main/downloads/Tweakin-N-0.1.0-beta.2.jar)

We wanted to keep a few things from our old survival server when we moved Noblecraft to Paper 26.3. One was the trick of picking up a chicken and floating down a cliff. Another was being able to fix an anvil with a block of iron.

We used our server wiki as a guide and wrote Tweakin-N from scratch with the Paper API. The original ideas came from [Tweakin by sachingorkar](https://github.com/sachingorkar102/Tweakin). This is an independent project. It covers the 19 features we used, with separate switches for the two cauldron recipes.

## Try it on a test server

1. Stop the server. Put the JAR in `plugins/` and start Paper with Java 25. If the original Tweakin is running, Tweakin-N pauses its features. Old settings, permissions and stored items do not carry over.
2. Run `/twn list`. Find a chicken, right-click it with an empty hand and step off a low ledge. Sneak to put it down.
3. Edit [config.yml](src/main/resources/config.yml) in `plugins/Tweakin-N/`. Set `modules.<key>.enabled` for each feature. You can exclude worlds with `disabled-worlds` globally or per feature. The default [messages.yml](src/main/resources/messages.yml) is in Chinese.
4. Run `/twn reload` to reload both files. If parsing fails, the previous settings stay in effect. Restart the server when replacing the JAR.

Players have `tweakinn.list` and `tweakinn.use.<key>` by default. Operators can run `/twn status` to check integrations and `/twn reload` with `tweakinn.admin`. World events such as creeper explosions follow the world settings.

## On by default

| What to do | Config key |
|---|---|
| Right-click an adult chicken with shears for a feather. This hurts the chicken. | chicken-shearing |
| Pick up a chicken to slow your fall. Sneak to release it. | grab-chicken |
| Press jump while steering a boat on water or land. Release the key between jumps. | jumpy-boats |
| Right-click a worn anvil with an iron block to repair one stage. | anvil-repair |
| Drop concrete powder into a full water cauldron to harden it. | cauldron-concrete |
| Drop dirt into the same kind of cauldron to make mud. Both recipes keep the water. | cauldron-mud |
| Close a lectern book. When the last reader leaves, the book returns to page one. | lectern-page-reset |
| Sneak and break grass or crops with a hoe to harvest a 3×3 area, or 5×5 with diamond or netherite. Young crops break too. | hoe-harvesting |
| Sneak and right-click your own cat or wolf with an empty hand to pet it. | pat-dogs |
| Watch for fireworks in 1 in 10 creeper explosions. Damage stays the same. | confetti-creepers |
| Use a name tag called `silence` or `unsilence` to turn mob sounds off or on. | silence-mobs |
| Use a poisonous potato on a baby animal to keep it young. **This is permanent by default.** | poison-potato-usage |
| Right-click a note block with a mob head on top to play its sound. | noteblock-mob-sounds |
| Right-click a ladder with another ladder to extend it down by one block. | better-ladder |
| Right-click an unwaxed sign with an empty hand to edit the side you face. | better-sign-edit |

## Off by default

| What changes when enabled | Config key |
|---|---|
| Shears toggle the visibility of an occupied item frame. The feature steps aside if InvisibleItemFrames is active. | shear-item-frame |
| In your survival inventory, right-click the same lava bucket twice within 60 ticks to destroy the entire stack on your cursor. | lava-bucket-trash-can |
| Sneak and use flint and steel inside a closed obsidian outline to light an irregular portal. Vanilla still chooses the exit. | custom-shaped-portals |
| Leave an item and lapis in an enchanting table for your next visit. Only one player can use it at a time. | lapis-in-table |
| Throw a Channeling trident upward from Y 310–320 in the Overworld. If it peaks at Y 350–365, it can start a thunderstorm for 5 extra durability. | storm-channeling |

**Empty enchanting tables before uninstalling.** The block holds the items. Replacing it with a world editor can erase them. An admin can sneak and right-click with an empty hand to recover another player's items. Turning the feature off still allows retrieval.

## What we tested

Beta 2 passed 40 checks with a simulated player and server events on Paper 26.3 build 258, Java 25. We haven't tested with a live game client or verified WorldGuard, ItemsAdder and CoreProtect together with this build. Test protection rules and item recovery on your own setup before enabling storage.

## Build

Use JDK 25 and Gradle 9.2.1. Run `gradle build` from the repository root. The build runs the standalone checks against the packaged plugin and writes `out/libs/Tweakin-N-0.1.0-beta.2.jar`.
