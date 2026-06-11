package com.aatlas.antimobs.gui;

import com.aatlas.antimobs.AntiMobs;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Collections;

public class PlayerMenu implements InventoryHolder {
    private final AntiMobs plugin;
    private Inventory inventory;

    public PlayerMenu(AntiMobs plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        boolean enabled = plugin.isAntiMobsEnabled(player.getUniqueId());
        String title = plugin.getLanguageManager().getString("gui.player_title");
        if (title == null) title = "§8AntiMobs Status";
        
        inventory = Bukkit.createInventory(this, 9, title);

        ItemStack statusItem = new ItemStack(enabled ? Material.GREEN_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE);
        ItemMeta meta = statusItem.getItemMeta();
        String statusLabel = plugin.getLanguageManager().getString("gui.status_label") + " " + (enabled ? "§aON" : "§cOFF");
        meta.setDisplayName(statusLabel);
        meta.setLore(Collections.singletonList(plugin.getLanguageManager().getString("gui.click_to_toggle")));
        statusItem.setItemMeta(meta);

        inventory.setItem(4, statusItem);
        player.openInventory(inventory);
    }

    public void handleButtonClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);
        if (event.getRawSlot() == 4) {
            plugin.toggleAntiMobs(player);
            open(player); // Refresh
        }
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
