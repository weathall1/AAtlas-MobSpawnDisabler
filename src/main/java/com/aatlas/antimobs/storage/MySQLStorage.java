package com.aatlas.antimobs.storage;

import com.aatlas.antimobs.AntiMobs;
import com.aatlas.antimobs.managers.ConfigManager;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * MySQL Storage implementation using HikariCP for high-performance connection pooling.
 */
public class MySQLStorage extends Storage {
    private HikariDataSource dataSource;
    private final String table;

    public MySQLStorage(AntiMobs plugin) {
        super(plugin);
        this.table = plugin.getConfigManager().getMysqlTablePrefix() + "player_states";
    }

    @Override
    public void init() {
        ConfigManager config = plugin.getConfigManager();
        
        HikariConfig hikariConfig = new HikariConfig();
        String url = String.format("jdbc:mysql://%s:%d/%s",
                config.getMysqlHost(), config.getMysqlPort(), config.getMysqlDatabase());
        
        hikariConfig.setJdbcUrl(url);
        hikariConfig.setUsername(config.getMysqlUsername());
        hikariConfig.setPassword(config.getMysqlPassword());
        
        // Performance & Stability optimizations
        hikariConfig.addDataSourceProperty("cachePrepStmts", "true");
        hikariConfig.addDataSourceProperty("prepStmtCacheSize", "250");
        hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        hikariConfig.addDataSourceProperty("useServerPrepStmts", "true");
        hikariConfig.addDataSourceProperty("useLocalSessionState", "true");
        hikariConfig.addDataSourceProperty("rewriteBatchedStatements", "true");
        hikariConfig.addDataSourceProperty("cacheResultSetMetadata", "true");
        hikariConfig.addDataSourceProperty("cacheServerConfiguration", "true");
        hikariConfig.addDataSourceProperty("elideSetAutoCommits", "true");
        hikariConfig.addDataSourceProperty("maintainTimeStats", "false");
        
        hikariConfig.addDataSourceProperty("useSSL", String.valueOf(config.isMysqlUseSSL()));
        hikariConfig.addDataSourceProperty("allowPublicKeyRetrieval", "true");
        
        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setMinimumIdle(2);
        hikariConfig.setIdleTimeout(600000);
        hikariConfig.setMaxLifetime(1800000);
        hikariConfig.setConnectionTimeout(5000);
        
        hikariConfig.setPoolName("xAntiMobs-Pool");

        try {
            dataSource = new HikariDataSource(hikariConfig);
            
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "CREATE TABLE IF NOT EXISTS " + table + " (" +
                         "uuid VARCHAR(36) PRIMARY KEY, " +
                         "enabled TINYINT(1) NOT NULL);")) {
                stmt.executeUpdate();
            }
            plugin.getLogger().info("Successfully connected to MySQL database using HikariCP.");
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to initialize MySQL HikariCP: " + e.getMessage());
            throw new RuntimeException("Failed to initialize MySQL HikariCP", e);
        }
    }

    @Override
    public void save(UUID uuid, boolean enabled) {
        String sql = "INSERT INTO " + table + " (uuid, enabled) VALUES (?, ?) ON DUPLICATE KEY UPDATE enabled = ?;";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setInt(2, enabled ? 1 : 0);
            stmt.setInt(3, enabled ? 1 : 0);
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to save player state to MySQL: " + e.getMessage());
            throw new RuntimeException("Failed to save player state to MySQL", e);
        }
    }

    @Override
    public boolean load(UUID uuid) {
        String sql = "SELECT enabled FROM " + table + " WHERE uuid = ?;";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("enabled") == 1;
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to load player state from MySQL: " + e.getMessage());
            throw new RuntimeException("Failed to load player state from MySQL", e);
        }
        return false;
    }

    @Override
    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
