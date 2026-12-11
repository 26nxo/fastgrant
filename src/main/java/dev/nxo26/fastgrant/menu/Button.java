package dev.nxo26.fastgrant.menu;

import dev.nxo26.fastgrant.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.List;

public abstract class Button {

    public abstract String getName(Player player);

    public abstract List<String> getDescription(Player player);

    public abstract Material getMaterial(Player player);

    public byte getDamageValue(Player player) {
        return 0;
    }

    public int getAmount(Player player) {
        return 1;
    }

    public ItemStack getButtonItem(Player player) {
        ItemBuilder builder = ItemBuilder.of(getMaterial(player)).amount(getAmount(player)).data(getDamageValue(player));
        if (getName(player) != null) {
            builder.name(getName(player));
        }
        List<String> description = getDescription(player);
        if (description != null) {
            builder.setLore(description);
        }
        return builder.build();
    }

    public void clicked(Player player, int slot, ClickType clickType) {
    }
}
