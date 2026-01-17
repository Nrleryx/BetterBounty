package com.vireonstudios.betterbounty;

import com.vireonstudios.betterbounty.commands.BountyStatsCommand;
import com.vireonstudios.betterbounty.database.DatabaseManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class BetterBounty extends JavaPlugin {

    private DatabaseManager databaseManager;
    private BountyStatsCommand bountyStatsCommand;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        try {
            Connection connection = DriverManager.getConnection("jdbc:sqlite:" + getDataFolder() + "/database.db");
            databaseManager = new DatabaseManager(connection);
            createTables();
        } catch (SQLException e) {
            getLogger().severe("Veritabanı bağlantısı başarısız: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        bountyStatsCommand = new BountyStatsCommand(this, databaseManager);
        getCommand("bounty").setExecutor(bountyStatsCommand);
        
        getLogger().info("BetterBounty başarıyla aktif edildi!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            try {
                databaseManager.close();
            } catch (SQLException e) {
                getLogger().warning("Veritabanı kapatılırken hata: " + e.getMessage());
            }
        }
        getLogger().info("BetterBounty kapatıldı.");
    }

    private void createTables() throws SQLException {
        String createBountiesTable = "CREATE TABLE IF NOT EXISTS bounties (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "setter_uuid TEXT NOT NULL," +
                "setter_name TEXT NOT NULL," +
                "target_uuid TEXT NOT NULL," +
                "target_name TEXT NOT NULL," +
                "killer_uuid TEXT," +
                "killer_name TEXT," +
                "amount INTEGER NOT NULL," +
                "claimed BOOLEAN DEFAULT 0," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "claimed_at TIMESTAMP" +
                ")";

        String createPlayersTable = "CREATE TABLE IF NOT EXISTS players (" +
                "uuid TEXT PRIMARY KEY," +
                "name TEXT NOT NULL," +
                "last_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";

        try (Connection conn = databaseManager.getConnection()) {
            try (var stmt = conn.createStatement()) {
                stmt.execute(createBountiesTable);
                stmt.execute(createPlayersTable);
            }
        }
    }
}
