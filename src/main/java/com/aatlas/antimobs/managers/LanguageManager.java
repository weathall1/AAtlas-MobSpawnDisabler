package com.aatlas.antimobs.managers;

import com.aatlas.antimobs.AntiMobs;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages language files and provides translated strings.
 */
public class LanguageManager {
    private final AntiMobs plugin;
    private YamlConfiguration langConfig;
    private YamlConfiguration defaultConfig;

    public LanguageManager(AntiMobs plugin, String language) {
        this.plugin = plugin;
        loadLanguage(language);
    }

    /**
     * Loads the language file from the plugin folder, with a fallback to the internal resource.
     *
     * @param language The language code (e.g., "en_US").
     */
    public void loadLanguage(String language) {
        String fileName = "lang/" + language + ".yml";
        File langFile = new File(plugin.getDataFolder(), fileName);

        // Save default resource if it doesn't exist
        if (!langFile.exists()) {
            plugin.saveResource(fileName, false);
        }

        // Load internal default as fallback
        InputStream defaultStream = plugin.getResource(fileName);
        if (defaultStream != null) {
            defaultConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defaultStream, StandardCharsets.UTF_8));
        }

        // Load file from disk with UTF-8
        langConfig = YamlConfiguration.loadConfiguration(langFile);
        
        // Ensure we handle encoding issues by reloading from file with explicit UTF-8 if needed
        // (YamlConfiguration.loadConfiguration(File) uses default charset, which is bad on Windows)
        try (java.io.FileInputStream fileStream = new java.io.FileInputStream(langFile)) {
            langConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(fileStream, StandardCharsets.UTF_8));
        } catch (java.io.FileNotFoundException e) {
            plugin.getLogger().severe("Could not find language file: " + fileName);
        }
    }

    /**
     * Retrieves a translated string.
     *
     * @param key The message key.
     * @return The formatted message.
     */
    public String getString(String key) {
        String message = langConfig.getString(key);
        if (message == null && defaultConfig != null) {
            message = defaultConfig.getString(key);
        }

        if (message == null) {
            plugin.getLogger().warning("Missing language key: " + key);
            return ChatColor.RED + "Missing: " + key;
        }

        return ChatColor.translateAlternateColorCodes('&', message);
    }

    /**
     * Retrieves a list of translated strings.
     *
     * @param key The message key.
     * @return The formatted message list.
     */
    public List<String> getStringList(String key) {
        List<String> messages = langConfig.getStringList(key);
        if (messages.isEmpty() && defaultConfig != null) {
            messages = defaultConfig.getStringList(key);
        }

        return messages.stream()
                .map(s -> ChatColor.translateAlternateColorCodes('&', s))
                .collect(Collectors.toList());
    }
}
