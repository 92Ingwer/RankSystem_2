package org.kim.rankSystem.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.objects.PlayerRank;
import org.kim.rankSystem.service.RankService;
import org.kim.rankSystem.service.TablistService;

import java.time.LocalDateTime;

public class SetRankCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if(!(commandSender instanceof Player player)) {
            commandSender.sendMessage("§cThis command can only be executed by a player.");
            return true;
        }
        if(strings.length != 2 && strings.length != 6) {
            player.sendMessage("§cUsage: /setrank <playerName> <groupName> [days] [hours] [minutes] [seconds]");
            return true;
        }
        RankService rankService = new RankService();
        LoadData loadData = new LoadData();
        String targetPlayerName = strings[0];
        String groupName = strings[1];
        int groupId = rankService.getGroupIdByName(groupName);
        if(groupId == -1) {
            player.sendMessage("§cGroup " + groupName + " does not exist.");
            return true;
        }
        Player targetPlayer = Bukkit.getPlayer(targetPlayerName);
        if(targetPlayer == null) {
            player.sendMessage("§cPlayer " + targetPlayerName + " is not online.");
            return true;
        }
        PlayerRank playerRank = LoadData.playerRankHashMap.get(targetPlayer.getUniqueId());
        playerRank.setGroup(rankService.getGroupById(groupId));
        if(strings.length == 6) {
            long days, hours, minutes, seconds;
            try {
                days = Long.parseLong(strings[2]);
                hours = Long.parseLong(strings[3]);
                minutes = Long.parseLong(strings[4]);
                seconds = Long.parseLong(strings[5]);
            } catch (NumberFormatException e) {
                player.sendMessage("§cDays, hours, minutes, and seconds must be numbers.");
                return true;
            }
            long durationInSeconds = days * 86400 + hours * 3600 + minutes * 60 + seconds;
            LocalDateTime expirationDate = LocalDateTime.now().plusSeconds(durationInSeconds);
            playerRank.setExpirationDate(expirationDate);
        } else {
            playerRank.setExpirationDate(null);
        }
        TablistService tablistService = new TablistService();
        tablistService.applyTablist(targetPlayer, playerRank);
        loadData.updatePlayerRank(targetPlayer.getUniqueId(), groupId, playerRank.getExpirationDate());
        player.sendMessage("§aSet " + targetPlayerName + "'s rank to " + groupName + ".");
        return false;
    }
}
