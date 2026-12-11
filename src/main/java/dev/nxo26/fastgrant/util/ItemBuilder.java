package dev.nxo26.fastgrant.util;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class ItemBuilder {

    private final ItemStack itemStack;
    private final List<String> lore = new ArrayList<>();
    private String name;

    private ItemBuilder(Material material) {
        this.itemStack = new ItemStack(material);
    }

    public static ItemBuilder of(Material material) {
        return new ItemBuilder(material);
    }

    public ItemBuilder name(String name) {
        this.name = name;
        return this;
    }

    public ItemBuilder amount(int amount) {
        this.itemStack.setAmount(amount);
        return this;
    }

    public ItemBuilder data(byte data) {
        this.itemStack.setDurability(data);
        return this;
    }

    public ItemBuilder setLore(List<String> lore) {
        this.lore.clear();
        if (lore != null) {
            this.lore.addAll(lore);
        }
        return this;
    }

    public ItemStack build() {
        ItemMeta meta = this.itemStack.getItemMeta();
        if (meta != null) {
            if (this.name != null) {
                meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', this.name));
            }
            if (!this.lore.isEmpty()) {
                List<String> translated = new ArrayList<>();
                for (String line : this.lore) {
                    translated.add(ChatColor.translateAlternateColorCodes('&', line));
                }
                meta.setLore(translated);
            }
            this.itemStack.setItemMeta(meta);
        }
        return this.itemStack;
    }
}
