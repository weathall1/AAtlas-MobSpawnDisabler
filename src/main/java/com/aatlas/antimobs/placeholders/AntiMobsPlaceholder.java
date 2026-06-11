package com.aatlas.antimobs.placeholders;

import com.aatlas.antimobs.AntiMobs;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AntiMobsPlaceholder extends PlaceholderExpansion {
    private final AntiMobs plugin;

    public AntiMobsPlaceholder(AntiMobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "xantimobs";
    }

    @Override
    public @NotNull String getAuthor() {
        return String.join(", ", plugin.getDescription().getAuthors());
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String identifier) {
        if (player == null) return null;
        if ("enabled".equalsIgnoreCase(identifier)) {
            return String.valueOf(plugin.isAntiMobsEnabled(player.getUniqueId()));
        }
        return null;
    }
}
