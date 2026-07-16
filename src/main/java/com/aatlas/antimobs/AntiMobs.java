package com.aatlas.antimobs;

import com.aatlas.antimobs.managers.ConfigManager;
import com.aatlas.antimobs.managers.LanguageManager;
import com.aatlas.antimobs.command.AntiMobsCommand;
import com.aatlas.antimobs.listeners.SpawnListener;
import com.aatlas.antimobs.placeholders.AntiMobsPlaceholder;
import com.aatlas.antimobs.storage.MySQLStorage;
import com.aatlas.antimobs.storage.SQLiteStorage;
import com.aatlas.antimobs.storage.Storage;
import com.aatlas.antimobs.storage.YamlStorage;
import com.aatlas.antimobs.managers.GUIManager;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class AntiMobs extends JavaPlugin {
    private ConfigManager configManager;
    private LanguageManager languageManager;
    private GUIManager guiManager;
    private final Map<UUID, Boolean> playerStates = new ConcurrentHashMap<>();
    private List<EntityType> blockedEntityTypes;
    private Storage storage;
    private final AtomicInteger enabledCount = new AtomicInteger(0);

    @Override
    public void onEnable() {
        long startTime = System.currentTimeMillis();

        saveDefaultConfig();
        
        configManager = new ConfigManager(this);
        languageManager = new LanguageManager(this, configManager.getLanguage());
        guiManager = new GUIManager(this);
        
        String storageType = configManager.getStorageType();
        if ("sqlite".equalsIgnoreCase(storageType)) {
            storage = new SQLiteStorage(this);
        } else if ("mysql".equalsIgnoreCase(storageType)) {
            storage = new MySQLStorage(this);
        } else {
            storage = new YamlStorage(this);
        }
        storage.init();
        
        reloadBlockedMobs();
        
        new AntiMobsCommand(this, languageManager, configManager.getAliases());
        
        Bukkit.getPluginManager().registerEvents(new SpawnListener(this), this);
        Bukkit.getPluginManager().registerEvents(new com.aatlas.antimobs.listeners.InventoryListener(this), this);
        
        // Load data for online players (useful for reloads)
        for (Player player : Bukkit.getOnlinePlayers()) {
            loadPlayerDataAsync(player.getUniqueId());
        }
        
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new AntiMobsPlaceholder(this).register();
        }

        // Initialize bStats if enabled
        if (configManager.isBstatsEnabled()) {
            new Metrics(this, 30942);
            getLogger().info("bStats metrics collection is enabled.");
        }

        getLogger().info(String.format("AAtlas MobSpawnDisabler v%s by weathall1 enabled! (%dms)", getDescription().getVersion(), System.currentTimeMillis() - startTime));
    }

    @Override
    public void onDisable() {
        for (Map.Entry<UUID, Boolean> entry : playerStates.entrySet()) {
            storage.save(entry.getKey(), entry.getValue());
        }
        if (storage != null) storage.shutdown();
    }

    public void reload() {
        reloadConfig();
        configManager.loadConfig();
        languageManager.loadLanguage(configManager.getLanguage());

        storage.shutdown();
        String storageType = configManager.getStorageType();
        if ("sqlite".equalsIgnoreCase(storageType)) {
            storage = new SQLiteStorage(this);
        } else if ("mysql".equalsIgnoreCase(storageType)) {
            storage = new MySQLStorage(this);
        } else {
            storage = new YamlStorage(this);
        }
        storage.init();

        reloadBlockedMobs();
    }

    private void reloadBlockedMobs() {
        List<String> blocked = configManager.getBlockedMobs();
        blockedEntityTypes = blocked.stream()
                .map(s -> {
                    try {
                        return EntityType.valueOf(s.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        getLogger().warning("Invalid mob type in config: " + s);
                        return null;
                    }
                })
                .filter(type -> type != null)
                .collect(Collectors.toList());
    }

    public void loadPlayerDataAsync(UUID uuid) {
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            boolean enabled = storage.load(uuid);
            playerStates.put(uuid, enabled);
            if (enabled) {
                enabledCount.incrementAndGet();
            }
        });
    }

    public void unloadPlayerData(UUID uuid) {
        Boolean wasEnabled = playerStates.remove(uuid);
        if (wasEnabled != null && wasEnabled) {
            enabledCount.decrementAndGet();
        }
    }

    public boolean isAntiMobsEnabled(UUID uuid) {
        return playerStates.getOrDefault(uuid, false);
    }

    public void toggleAntiMobs(Player player) {
        if (isDisabledWorld(player.getWorld().getName())) {
            player.sendMessage(languageManager.getString("command.disabled_world"));
            return;
        }
        UUID uuid = player.getUniqueId();
        boolean newState = !isAntiMobsEnabled(uuid);
        
        playerStates.put(uuid, newState);
        
        if (newState) {
            enabledCount.incrementAndGet();
        } else {
            enabledCount.decrementAndGet();
        }
        
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            storage.save(uuid, newState);
        });
        
        sendToggleMessage(player, newState);
    }

    private void sendToggleMessage(Player player, boolean enabled) {
        String message = languageManager.getString("toggle." + (enabled ? "on" : "off"));
        if ("ACTION_BAR".equalsIgnoreCase(configManager.getMessageType())) {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(message));
        } else {
            player.sendMessage(message);
        }
    }

    public boolean isDisabledWorld(String worldName) {
        if (worldName == null) return false;
        List<String> worlds = getDisabledWorlds();
        if (worlds == null) return false;
        for (String disabled : worlds) {
            if (disabled.equalsIgnoreCase(worldName)) {
                return true;
            }
        }
        return false;
    }

    public Map<UUID, Boolean> getPlayerStates() { return playerStates; }
    public List<EntityType> getBlockedEntityTypes() { return blockedEntityTypes; }
    public List<String> getDisabledWorlds() { return configManager.getDisabledWorlds(); }
    public ConfigManager getConfigManager() { return configManager; }
    public LanguageManager getLanguageManager() { return languageManager; }
    public GUIManager getGuiManager() { return guiManager; }
    public int getEnabledCount() { return enabledCount.get(); }
}
