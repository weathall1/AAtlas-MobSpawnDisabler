package com.aatlas.antimobs.storage;

import com.aatlas.antimobs.AntiMobs;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class SQLiteStorage extends Storage {
    private Connection connection;

    public SQLiteStorage(AntiMobs plugin) {
        super(plugin);
    }

    @Override
    public synchronized void init() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + plugin.getDataFolder() + "/data.db");
            String createTable = "CREATE TABLE IF NOT EXISTS player_states (uuid TEXT PRIMARY KEY, enabled INTEGER NOT NULL);";
            try (PreparedStatement stmt = connection.prepareStatement(createTable)) {
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to initialize SQLite: " + e.getMessage());
            throw new RuntimeException("Failed to initialize SQLite", e);
        }
    }

    @Override
    public synchronized void save(UUID uuid, boolean enabled) {
        String sql = "INSERT OR REPLACE INTO player_states (uuid, enabled) VALUES (?, ?);";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setInt(2, enabled ? 1 : 0);
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to save player state to SQLite: " + e.getMessage());
            throw new RuntimeException("Failed to save player state to SQLite", e);
        }
    }

    @Override
    public synchronized boolean load(UUID uuid) {
        String sql = "SELECT enabled FROM player_states WHERE uuid = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("enabled") == 1;
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to load player state from SQLite: " + e.getMessage());
            throw new RuntimeException("Failed to load player state from SQLite", e);
        }
        return false; // Default to false if not found
    }

    @Override
    public synchronized void shutdown() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to close SQLite connection: " + e.getMessage());
            }
        }
    }
}
