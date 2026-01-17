package com.vireonstudios.betterbounty.commands;

import com.vireonstudios.betterbounty.BetterBounty;
import com.vireonstudios.betterbounty.database.DatabaseManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BountyStatsCommand implements CommandExecutor {

    private final BetterBounty plugin;
    private final DatabaseManager databaseManager;

    public BountyStatsCommand(BetterBounty plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("bounty.stats")) {
            sender.sendMessage(plugin.getConfig().getString("messages.no-permission", "&cBu komutu kullanmak için yetkin yok!"));
            return true;
        }

        if (args.length == 0) {
            showGeneralStats(sender);
        } else if (args.length == 1) {
            showPlayerStats(sender, args[0]);
        } else {
            sender.sendMessage(plugin.getConfig().getString("messages.stats-usage", "&6Kullanım: /bounty stats [oyuncu]"));
        }

        return true;
    }

    private void showGeneralStats(CommandSender sender) {
        Map<String, Object> stats = databaseManager.getGeneralStats();
        
        String header = plugin.getConfig().getString("messages.stats-header", "&6=== Ödül İstatistikleri ===");
        String activeBounties = plugin.getConfig().getString("messages.stats-active-bounties", "&eAktif Ödüller: &f{count}");
        String totalValue = plugin.getConfig().getString("messages.stats-total-value", "&eToplam Değer: &f${amount}");
        String todayBounties = plugin.getConfig().getString("messages.stats-today-bounties", "&eBugünkü Ödüller: &f{count}");
        String topHuntersHeader = plugin.getConfig().getString("messages.stats-top-hunters-header", "&6=== En İyi Avcılar ===");
        String topSettersHeader = plugin.getConfig().getString("messages.stats-top-setters-header", "&6=== En Çok Ödül Koyanlar ===");

        sender.sendMessage(header);
        sender.sendMessage(activeBounties.replace("{count}", String.valueOf(stats.get("activeBounties"))));
        sender.sendMessage(totalValue.replace("{amount}", formatMoney((Long) stats.get("totalValue"))));
        sender.sendMessage(todayBounties.replace("{count}", String.valueOf(stats.get("todayBounties"))));
        sender.sendMessage("");

        sender.sendMessage(topHuntersHeader);
        Map<String, Integer> topHunters = (Map<String, Integer>) stats.get("topHunters");
        int rank = 1;
        for (Map.Entry<String, Integer> entry : topHunters.entrySet()) {
            String format = plugin.getConfig().getString("messages.stats-top-hunter-line", "&e{rank}. &f{player} - &a{count} ödül");
            sender.sendMessage(format
                .replace("{rank}", String.valueOf(rank))
                .replace("{player}", entry.getKey())
                .replace("{count}", String.valueOf(entry.getValue())));
            rank++;
            if (rank > 5) break;
        }

        sender.sendMessage("");
        sender.sendMessage(topSettersHeader);
        Map<String, Integer> topSetters = (Map<String, Integer>) stats.get("topSetters");
        rank = 1;
        for (Map.Entry<String, Integer> entry : topSetters.entrySet()) {
            String format = plugin.getConfig().getString("messages.stats-top-setter-line", "&e{rank}. &f{player} - &a{count} ödül");
            sender.sendMessage(format
                .replace("{rank}", String.valueOf(rank))
                .replace("{player}", entry.getKey())
                .replace("{count}", String.valueOf(entry.getValue())));
            rank++;
            if (rank > 5) break;
        }
    }

    private void showPlayerStats(CommandSender sender, String playerName) {
        Map<String, Object> stats = databaseManager.getPlayerStats(playerName);
        
        if (stats == null) {
            sender.sendMessage(plugin.getConfig().getString("messages.player-not-found", "&cOyuncu bulunamadı: {player}")
                .replace("{player}", playerName));
            return;
        }

        String header = plugin.getConfig().getString("messages.player-stats-header", "&6=== {player} İstatistikleri ===");
        String bountiesPlaced = plugin.getConfig().getString("messages.player-bounties-placed", "&eKoyduğu Ödüller: &f{count}");
        String bountiesClaimed = plugin.getConfig().getString("messages.player-bounties-claimed", "&eAldığı Ödüller: &f{count}");
        String totalPlaced = plugin.getConfig().getString("messages.player-total-placed", "&eToplam Koyduğu: &f${amount}");
        String totalClaimed = plugin.getConfig().getString("messages.player-total-claimed", "&eToplam Aldığı: &f${amount}");
        String currentBounty = plugin.getConfig().getString("messages.player-current-bounty", "&eMevcut Ödülü: &f${amount}");

        sender.sendMessage(header.replace("{player}", playerName));
        sender.sendMessage(bountiesPlaced.replace("{count}", String.valueOf(stats.get("bountiesPlaced"))));
        sender.sendMessage(bountiesClaimed.replace("{count}", String.valueOf(stats.get("bountiesClaimed"))));
        sender.sendMessage(totalPlaced.replace("{amount}", formatMoney((Long) stats.get("totalPlaced"))));
        sender.sendMessage(totalClaimed.replace("{amount}", formatMoney((Long) stats.get("totalClaimed"))));
        
        if (stats.get("currentBounty") != null && (Long) stats.get("currentBounty") > 0) {
            sender.sendMessage(currentBounty.replace("{amount}", formatMoney((Long) stats.get("currentBounty"))));
        } else {
            sender.sendMessage(plugin.getConfig().getString("messages.player-no-bounty", "&eMevcut ödülü yok"));
        }
    }

    private String formatMoney(long amount) {
        return String.format("%,d", amount);
    }
}
