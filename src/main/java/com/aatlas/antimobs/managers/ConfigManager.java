package com.aatlas.antimobs.managers;

import com.aatlas.antimobs.AntiMobs;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ConfigManager {
    private final AntiMobs plugin;
    private String language;
    private List<String> aliases;
    private List<String> blockedMobs;
    private List<String> disabledWorlds;
    private String storageType;
    private double radius;
    private double radiusSquared;
    private String messageType;
    private List<SpawnReason> ignoredSpawnReasons;
    private boolean bstatsEnabled;

    private String mysqlHost;
    private int mysqlPort;
    private String mysqlDatabase;
    private String mysqlUsername;
    private String mysqlPassword;
    private String mysqlTablePrefix;
    private boolean mysqlUseSSL;

    public ConfigManager(AntiMobs plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        FileConfiguration config = plugin.getConfig();
        language = config.getString("language", "en_US");
        aliases = config.getStringList("aliases");
        blockedMobs = config.getStringList("blocked-mobs");
        disabledWorlds = config.getStringList("disabled_worlds");
        storageType = config.getString("storage-type", "yaml").toLowerCase();
        radius = config.getDouble("radius", 100.0);
        radiusSquared = radius * radius;
        messageType = config.getString("message-type", "ACTION_BAR").toUpperCase();
        bstatsEnabled = config.getBoolean("bstats", true);
        
        List<String> reasonStrings = config.getStringList("ignored-spawn-reasons");
        ignoredSpawnReasons = reasonStrings.stream()
                .map(s -> {
                    try {
                        return SpawnReason.valueOf(s.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Invalid spawn reason in config: " + s);
                        return null;
                    }
                })
                .filter(reason -> reason != null)
                .collect(Collectors.toList());

        ConfigurationSection mysqlSection = config.getConfigurationSection("mysql");
        if (mysqlSection != null) {
            mysqlHost = envOrDefault("env.mysql.host", mysqlSection.getString("host", "localhost"));
            mysqlPort = intEnvOrDefault("env.mysql.port", mysqlSection.getInt("port", 3306));
            mysqlDatabase = envOrDefault("env.mysql.database", mysqlSection.getString("database", "minecraft"));
            mysqlUsername = envOrDefault("env.mysql.username", mysqlSection.getString("username", "root"));
            mysqlPassword = envOrDefault("env.mysql.password", mysqlSection.getString("password", ""));
            mysqlTablePrefix = mysqlSection.getString("table_prefix", "antimobs_");
            mysqlUseSSL = mysqlSection.getBoolean("use_ssl", false);
        }
    }

    private static String envValue(String key) {
        String value = System.getProperty(key);
        if (value != null && !value.isEmpty()) return value;
        value = System.getenv(key);
        if (value != null && !value.isEmpty()) return value;
        return System.getenv(key.replace('.', '_').toUpperCase());
    }

    private static String envOrDefault(String key, String fallback) {
        String value = envValue(key);
        return value != null ? value : fallback;
    }

    private static int intEnvOrDefault(String key, int fallback) {
        String value = envValue(key);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                // fall through to return fallback
            }
        }
        return fallback;
    }

    public String getLanguage() { return language; }
    public List<String> getAliases() { return aliases; }
    public List<String> getBlockedMobs() { return blockedMobs; }
    public List<String> getDisabledWorlds() { return disabledWorlds; }
    public String getStorageType() { return storageType; }
    public double getRadiusSquared() { return radiusSquared; }
    public String getMessageType() { return messageType; }
    public List<SpawnReason> getIgnoredSpawnReasons() { return ignoredSpawnReasons; }
    public boolean isBstatsEnabled() { return bstatsEnabled; }

    public String getMysqlHost() { return mysqlHost; }
    public int getMysqlPort() { return mysqlPort; }
    public String getMysqlDatabase() { return mysqlDatabase; }
    public String getMysqlUsername() { return mysqlUsername; }
    public String getMysqlPassword() { return mysqlPassword; }
    public String getMysqlTablePrefix() { return mysqlTablePrefix; }
    public boolean isMysqlUseSSL() { return mysqlUseSSL; }

    public void updateBlockedMobs(List<String> newMobs) {
        this.blockedMobs = newMobs;
        plugin.getConfig().set("blocked-mobs", newMobs);
        plugin.saveConfig();
    }
}
