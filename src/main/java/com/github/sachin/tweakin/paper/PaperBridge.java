package com.github.sachin.tweakin.paper;

import com.destroystokyo.paper.profile.ProfileProperty;
import com.github.sachin.tweakin.Tweakin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.scheduler.BukkitRunnable;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class PaperBridge {
    private final Tweakin plugin;
    public PaperBridge(Tweakin plugin) { this.plugin = plugin; }

    public NBTItem newItem(ItemStack stack) { return new NBTItem(stack); }
    public void sendHandResult(Player player, EquipmentSlot hand, ItemStack result) {
        var handle = ((CraftPlayer) player).getHandle();
        int slot = hand == EquipmentSlot.OFF_HAND ? Inventory.SLOT_OFFHAND : handle.getInventory().getSelectedSlot();
        handle.connection.send(new ClientboundSetPlayerInventoryPacket(slot, CraftItemStack.asNMSCopy(result)));
    }

    public void attack(Player player, Entity entity) { player.attack(entity); }
    public List<Entity> getEntitiesWithinRadius(int radius, Entity entity) {
        return entity.getNearbyEntities(radius, radius, radius);
    }
    public boolean matchAxoltlVariant(Entity e, String id) {
        return e instanceof Axolotl a && a.getVariant().name().equalsIgnoreCase(id);
    }
    public boolean matchWolfVariant(Entity e, String id) {
        return e instanceof Wolf w && w.getVariant().getKey().toString().equalsIgnoreCase(id);
    }
    public boolean matchFrogVariant(Entity e, String id) {
        return e instanceof Frog f && f.getVariant().getKey().getKey().equalsIgnoreCase(id);
    }
    public boolean isScreamingGoat(Entity e) { return e instanceof Goat g && g.isScreaming(); }

    public static void applyHeadTexture(SkullMeta meta, String texture) {
        var profile = Bukkit.createProfileExact(UUID.nameUUIDFromBytes(texture.getBytes(StandardCharsets.UTF_8)), "Tweakin");
        profile.setProperty(new ProfileProperty("textures", texture));
        meta.setPlayerProfile(profile);
    }

    public ItemStack createMap(Location location, byte scale, boolean preview) {
        var world = ((CraftWorld) location.getWorld()).getHandle();
        var map = MapItem.create(world, location.getBlockX(), location.getBlockZ(), scale, true, true);
        if (preview) MapItem.renderBiomePreviewMap(world, map);
        return CraftItemStack.asBukkitCopy(map);
    }

    public void placeWater(Block block) {
        if (block.getBlockData() instanceof Waterlogged data) {
            data.setWaterlogged(true);
            block.setBlockData(data);
        }
    }

    // Use the live hand stack. Paper handles placement events, cancellation and consumption.
    public boolean placeItem(Player player, Location loc, ItemStack stack, BlockFace face,
                             String module, boolean checkProtection) {
        if (loc.getWorld() != player.getWorld() || !loc.getBlock().isReplaceable()
                || !stack.getType().isBlock() || player.getGameMode() == GameMode.SPECTATOR
                || !player.getWorld().getWorldBorder().isInside(loc)) return false;
        if (checkProtection && plugin.griefCompat != null
                && !plugin.griefCompat.canBuild(player, loc, stack.getType())) return false;
        var handle = ((CraftPlayer) player).getHandle();
        if (!player.getInventory().getItemInMainHand().isSimilar(stack)) return false;
        var pos = new BlockPos(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.valueOf(face.name()), pos, false);
        var hand = InteractionHand.MAIN_HAND;
        var result = handle.getItemInHand(hand).useOn(new UseOnContext(handle, hand, hit));
        if (!result.consumesAction()) return false;
        plugin.placedBlocksMap.merge(module, 1, Integer::sum);
        return true;
    }

    private final Map<UUID, BukkitRunnable> fleeing = new HashMap<>();
    public void avoidPlayer(Entity entity, Player player, ConfigurationSection config, NamespacedKey key) {
        if (!(entity instanceof Mob mob)) return;
        var previous = fleeing.remove(mob.getUniqueId());
        if (previous != null) previous.cancel();
        var task = new BukkitRunnable() {
            int ticks = config.getInt("cooldown", 10) * 20;
            public void run() {
                if (!mob.isValid() || !player.isOnline() || mob.getWorld() != player.getWorld() || ticks <= 0
                        || !plugin.getTweakManager().getTweakFromName("animal-flee").registered) {
                    fleeing.remove(mob.getUniqueId());
                    cancel();
                    return;
                }
                ticks -= 10;
                var away = mob.getLocation().subtract(player.getLocation()).toVector().setY(0);
                double distance = away.length();
                double radius = config.getDouble("max-radius", 10);
                if (distance < 0.001 || distance > radius) return;
                var target = mob.getLocation().add(away.normalize().multiply(6));
                mob.getPathfinder().moveTo(target, config.getDouble(distance < 7 ? "sprint-speed" : "walk-speed"));
            }
        };
        fleeing.put(mob.getUniqueId(), task);
        task.runTaskTimer(plugin, 1L, 10L);
    }
}
