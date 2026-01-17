package com.vireonstudios.betterbounty.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class DatabaseManager {

    private final Connection connection;

    public DatabaseManager(Connection connection) {
        this.connection = connection;
    }

    public Map<String, Object> getGeneralStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            stats.put("activeBounties", getActiveBountiesCount());
            stats.put("totalValue", getTotalBountyValue());
            stats.put("todayBounties", getTodayBountiesCount());
            stats.put("topHunters", getTopHunters());
            stats.put("topSetters", getTopSetters());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return stats;
    }

    public Map<String, Object> getPlayerStats(String playerName) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            UUID playerUuid = getPlayerUUID(playerName);
            if (playerUuid == null) {
                return null;
            }
            
            stats.put("bountiesPlaced", getBountiesPlacedCount(playerUuid));
            stats.put("bountiesClaimed", getBountiesClaimedCount(playerUuid));
            stats.put("totalPlaced", getTotalPlacedAmount(playerUuid));
            stats.put("totalClaimed", getTotalClaimedAmount(playerUuid));
            stats.put("currentBounty", getCurrentBountyAmount(playerUuid));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return stats;
    }

    private int getActiveBountiesCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM bounties WHERE claimed = 0";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private long getTotalBountyValue() throws SQLException {
        String sql = "SELECT SUM(amount) FROM bounties WHERE claimed = 0";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() && rs.getObject(1) != null ? rs.getLong(1) : 0L;
        }
    }

    private int getTodayBountiesCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM bounties WHERE DATE(created_at) = DATE('now')";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Map<String, Integer> getTopHunters() throws SQLException {
        Map<String, Integer> topHunters = new LinkedHashMap<>();
        String sql = "SELECT killer_name, COUNT(*) as kills FROM bounties WHERE claimed = 1 AND killer_name IS NOT NULL GROUP BY killer_name ORDER BY kills DESC LIMIT 5";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                topHunters.put(rs.getString("killer_name"), rs.getInt("kills"));
            }
        }
        return topHunters;
    }

    private Map<String, Integer> getTopSetters() throws SQLException {
        Map<String, Integer> topSetters = new LinkedHashMap<>();
        String sql = "SELECT setter_name, COUNT(*) as bounties FROM bounties GROUP BY setter_name ORDER BY bounties DESC LIMIT 5";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                topSetters.put(rs.getString("setter_name"), rs.getInt("bounties"));
            }
        }
        return topSetters;
    }

    private UUID getPlayerUUID(String playerName) throws SQLException {
        String sql = "SELECT uuid FROM players WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerName);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? UUID.fromString(rs.getString("uuid")) : null;
            }
        }
    }

    private int getBountiesPlacedCount(UUID playerUuid) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bounties WHERE setter_uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerUuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int getBountiesClaimedCount(UUID playerUuid) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bounties WHERE killer_uuid = ? AND claimed = 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerUuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private long getTotalPlacedAmount(UUID playerUuid) throws SQLException {
        String sql = "SELECT SUM(amount) FROM bounties WHERE setter_uuid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerUuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getObject(1) != null ? rs.getLong(1) : 0L;
            }
        }
    }

    private long getTotalClaimedAmount(UUID playerUuid) throws SQLException {
        String sql = "SELECT SUM(amount) FROM bounties WHERE killer_uuid = ? AND claimed = 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerUuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getObject(1) != null ? rs.getLong(1) : 0L;
            }
        }
    }

    private long getCurrentBountyAmount(UUID playerUuid) throws SQLException {
        String sql = "SELECT amount FROM bounties WHERE target_uuid = ? AND claimed = 0 LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, playerUuid.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getLong("amount") : 0L;
            }
        }
    }
}
