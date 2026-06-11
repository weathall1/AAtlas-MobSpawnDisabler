package com.aatlas.antimobs.listeners;

import com.aatlas.antimobs.AntiMobs;
import com.aatlas.antimobs.gui.PlayerMenu;
import com.aatlas.antimobs.gui.AdminMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;

public class InventoryListener implements Listener {
    private final AntiMobs plugin;

    public InventoryListener(AntiMobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof PlayerMenu) {
            ((PlayerMenu) holder).handleButtonClick(event, player);
        } else if (holder instanceof AdminMenu) {
            ((AdminMenu) holder).handleButtonClick(event, player);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof PlayerMenu || holder instanceof AdminMenu) {
            event.setCancelled(true);
        }
    }
}
