package dev.nxo26.fastgrant.menu;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public abstract class Menu {

    private static final Map<Inventory, Menu> INVENTORIES = new HashMap<>();

    public abstract String getTitle(Player player);

    public abstract Map<Integer, Button> getButtons(Player player);

    public Button getButton(Player player, int slot) {
        return getButtons(player).get(slot);
    }

    public void openMenu(Player player) {
        Map<Integer, Button> buttons = getButtons(player);
        int max = 0;
        for (int slot : buttons.keySet()) {
            max = Math.max(max, slot);
        }
        int size = Math.min(54, Math.max(9, ((max / 9) + 1) * 9));
        Inventory inventory = Bukkit.createInventory(null, size, ChatColor.translateAlternateColorCodes('&', getTitle(player)));

        for (Map.Entry<Integer, Button> entry : buttons.entrySet()) {
            if (entry.getKey() < 0 || entry.getKey() >= size) {
                continue;
            }
            ItemStack item = entry.getValue().getButtonItem(player);
            if (item != null) {
                inventory.setItem(entry.getKey(), item);
            }
        }

        INVENTORIES.put(inventory, this);
        player.openInventory(inventory);
    }

    public void onClose(Player player) {
    }

    public static Menu fromInventory(Inventory inventory) {
        return INVENTORIES.get(inventory);
    }

    public static void removeInventory(Inventory inventory) {
        INVENTORIES.remove(inventory);
    }
}
