package com.github.sachin.tweakin.paper;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

// Keep PriLib's CUSTOM_DATA layout so existing items retain their tags.
public final class NBTItem {
    private final net.minecraft.world.item.ItemStack item;
    private final CompoundTag data;

    NBTItem(ItemStack stack) {
        item = CraftItemStack.asNMSCopy(stack);
        data = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public boolean hasKey(String key) { return data.contains(key); }
    public String getString(String key) { return data.getStringOr(key, ""); }
    public void setString(String key, String value) { data.putString(key, value); }
    public boolean getBoolean(String key) { return data.getBooleanOr(key, false); }
    public void setBoolean(String key, boolean value) { data.putBoolean(key, value); }
    public int getInt(String key) { return data.getIntOr(key, 0); }
    public void setInt(String key, int value) { data.putInt(key, value); }
    public double getDouble(String key) { return data.getDoubleOr(key, 0); }
    public void setDouble(String key, double value) { data.putDouble(key, value); }

    public ItemStack getItem() {
        CustomData.set(DataComponents.CUSTOM_DATA, item, data);
        return CraftItemStack.asBukkitCopy(item);
    }
}
