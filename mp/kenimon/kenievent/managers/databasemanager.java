/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.plugin.Plugin
 */
package mp.kenimon.kenievent.managers;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class databasemanager {
    private final kenievent plugin;
    private Connection connection;

    public databasemanager(kenievent plugin) {
        this.plugin = plugin;
        this.connect();
        this.createTables();
    }

    private void connect() {
        try {
            String dbFile = this.plugin.getConfig().getString("database.file", "data.db");
            File dbPath = new File(this.plugin.getDataFolder(), dbFile);
            if (!this.plugin.getDataFolder().exists()) {
                this.plugin.getDataFolder().mkdirs();
            }
            String url = "jdbc:sqlite:" + dbPath.getAbsolutePath();
            this.connection = DriverManager.getConnection(url);
            this.plugin.getLogger().info("SQLite database connected.");
        }
        catch (SQLException e) {
            this.plugin.getLogger().severe("Failed to connect to SQLite database: " + e.getMessage());
        }
    }

    private void createTables() {
        String eventLog = "CREATE TABLE IF NOT EXISTS event_log (id INTEGER PRIMARY KEY AUTOINCREMENT,event_name TEXT NOT NULL,started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,ended_at TIMESTAMP,started_by TEXT);";
        String playerStats = "CREATE TABLE IF NOT EXISTS player_stats (uuid TEXT NOT NULL,player_name TEXT NOT NULL,event_name TEXT NOT NULL,kills INTEGER DEFAULT 0,money_earned REAL DEFAULT 0,PRIMARY KEY (uuid, event_name));";
        this.executeAsync(eventLog, new Object[0]);
        this.executeAsync(playerStats, new Object[0]);
    }

    public void executeAsync(String sql, Object ... params) {
        Bukkit.getScheduler().runTaskAsynchronously((Plugin)this.plugin, () -> {
            try (PreparedStatement stmt = this.connection.prepareStatement(sql);){
                for (int i = 0; i < params.length; ++i) {
                    stmt.setObject(i + 1, params[i]);
                }
                stmt.executeUpdate();
            }
            catch (SQLException e) {
                this.plugin.getLogger().warning("SQL Error: " + e.getMessage());
            }
        });
    }

    public void logEventStart(String eventName, String startedBy) {
        this.executeAsync("INSERT INTO event_log (event_name, started_by) VALUES (?, ?)", eventName, startedBy);
    }

    public void logEventEnd(String eventName) {
        this.executeAsync("UPDATE event_log SET ended_at = CURRENT_TIMESTAMP WHERE event_name = ? AND ended_at IS NULL", eventName);
    }

    public void updatePlayerStats(UUID uuid, String playerName, String eventName, int kills, double moneyEarned) {
        String sql = "INSERT INTO player_stats (uuid, player_name, event_name, kills, money_earned) VALUES (?, ?, ?, ?, ?) ON CONFLICT(uuid, event_name) DO UPDATE SET player_name = excluded.player_name, kills = kills + excluded.kills, money_earned = money_earned + excluded.money_earned";
        this.executeAsync(sql, uuid.toString(), playerName, eventName, kills, moneyEarned);
    }

    public void close() {
        try {
            if (this.connection != null && !this.connection.isClosed()) {
                this.connection.close();
                this.plugin.getLogger().info("SQLite database connection closed.");
            }
        }
        catch (SQLException e) {
            this.plugin.getLogger().warning("Error closing database: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        return this.connection;
    }
}

