package com.aatlas.antimobs.managers;

import com.aatlas.antimobs.AntiMobs;
import com.aatlas.antimobs.gui.PlayerMenu;
import com.aatlas.antimobs.gui.AdminMenu;
import org.bukkit.entity.Player;

/**
 * Standardized GUIManager for XAntiMobs.
 */
public class GUIManager {
    private final AntiMobs plugin;

    public GUIManager(AntiMobs plugin) {
        this.plugin = plugin;
    }

    public void openPlayerMenu(Player player) {
        new PlayerMenu(plugin).open(player);
    }

    public void openAdminMenu(Player player) {
        new AdminMenu(plugin).open(player);
    }
}
