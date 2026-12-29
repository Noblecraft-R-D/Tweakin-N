package com.github.sachin.tweakin.paper;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.SkullMeta;

public final class FastItemStack {
    private final ItemStack stack;
    public FastItemStack(Material type) { this(new ItemStack(type)); }
    public FastItemStack(ItemStack stack) { this.stack = stack; }
    public ItemStack get() { return stack; }
    public FastItemStack setAmount(int count) { stack.setAmount(count); return this; }
    public FastItemStack setHeadTexture(String texture) {
        stack.editMeta(SkullMeta.class, meta -> PaperBridge.applyHeadTexture(meta, texture));
        return this;
    }
    public FastItemStack setDisplay(String display) {
        stack.editMeta(meta -> meta.setDisplayName(display));
        return this;
    }
    public int getMaxDurability() { return stack.getType().getMaxDurability(); }
    public int getDamage() { return ((Damageable) stack.getItemMeta()).getDamage(); }
    public void setDamage(int damage) {
        stack.editMeta(Damageable.class, meta -> meta.setDamage(damage));
    }
}
