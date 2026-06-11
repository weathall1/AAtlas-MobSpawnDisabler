package com.aatlas.antimobs.storage;

import com.aatlas.antimobs.AntiMobs;

import java.util.UUID;

public abstract class Storage {

    protected final AntiMobs plugin;

    public Storage(AntiMobs plugin) {
        this.plugin = plugin;
    }

    public abstract void init();

    public abstract void save(UUID uuid, boolean enabled);

    public abstract boolean load(UUID uuid);

    public void shutdown() {
        // Optional, can be overridden if needed
    }
}
