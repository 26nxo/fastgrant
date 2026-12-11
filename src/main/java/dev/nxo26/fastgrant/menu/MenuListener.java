package dev.nxo26.fastgrant.menu;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

public class MenuListener implements Listener {

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Inventory top = event.getView().getTopInventory();
        Menu menu = Menu.fromInventory(top);
        if (menu == null) {
            return;
        }

        event.setCancelled(true);

        if (event.getRawSlot() < 0 || event.getRawSlot() >= top.getSize()) {
            return;
        }

        Button button = menu.getButton((Player) event.getWhoClicked(), event.getRawSlot());
        if (button == null) {
            return;
        }

        button.clicked((Player) event.getWhoClicked(), event.getRawSlot(), event.getClick());
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) {
            return;
        }
        Inventory inventory = event.getInventory();
        Menu menu = Menu.fromInventory(inventory);
        if (menu != null) {
            menu.onClose((Player) event.getPlayer());
            Menu.removeInventory(inventory);
        }
    }
}
