package com.aatlas.antimobs.storage;

import com.aatlas.antimobs.AntiMobs;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class YamlStorage extends Storage {

    private File dataFile;
    private YamlConfiguration dataConfig;

    public YamlStorage(AntiMobs plugin) {
        super(plugin);
    }

    @Override
    public void init() {
        dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create data.yml: " + e.getMessage());
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    @Override
    public synchronized void save(UUID uuid, boolean enabled) {
        dataConfig.set(uuid.toString() + ".enabled", enabled);
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save player state to data.yml: " + e.getMessage());
        }
    }

    @Override
    public synchronized boolean load(UUID uuid) {
        return dataConfig.getBoolean(uuid.toString() + ".enabled", false);
    }
}
