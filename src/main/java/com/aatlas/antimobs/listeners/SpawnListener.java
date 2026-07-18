package com.aatlas.antimobs.listeners;

import com.aatlas.antimobs.AntiMobs;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class SpawnListener implements Listener {
    private final AntiMobs plugin;

    public SpawnListener(AntiMobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        plugin.loadPlayerDataAsync(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.unloadPlayerData(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        // Optimization: Early exit if no players have the feature enabled
        if (plugin.getEnabledCount() <= 0) return;

        // Filter: Ignore specific spawn reasons
        if (plugin.getConfigManager().getIgnoredSpawnReasons().contains(event.getSpawnReason())) return;

        if (plugin.getBlockedEntityTypes() == null || !plugin.getBlockedEntityTypes().contains(event.getEntityType())) return;

        final World world = event.getLocation().getWorld();
        if (world == null) return;

        if (plugin.isDisabledWorld(world.getName())) return;

        double radiusSquared = plugin.getConfigManager().getRadiusSquared();

        for (Player player : world.getPlayers()) {
            if (player.getLocation().distanceSquared(event.getLocation()) <= radiusSquared) {
                if (plugin.isAntiMobsEnabled(player.getUniqueId())) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }
}
