package org.kim.rankSystem.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.objects.PlayerRank;

import java.util.HashMap;
import java.util.UUID;

public class SignCommand implements CommandExecutor {
    public static HashMap<UUID, PlayerRank> signHashmap = new HashMap<>();
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if(!(commandSender instanceof Player player)) {
            commandSender.sendMessage("§cThis command can only be executed by a player.");
            return true;
        }
        if(strings.length != 1) {
            player.sendMessage("§cUsage: /sign <player>");
            return true;
        }
        LoadData loadData = new LoadData();
        String targetPlayerName = strings[0];
        Player targetPlayer = Bukkit.getPlayer(targetPlayerName);
        if(targetPlayer == null) {
            player.sendMessage("§cPlayer " + targetPlayerName + " is not online.");
            return true;
        }
        PlayerRank playerRank = LoadData.playerRankHashMap.get(targetPlayer.getUniqueId());
        signHashmap.put(player.getUniqueId(), playerRank);
        player.sendMessage("§aRight click a sign to set it to " + targetPlayerName + "'s rank.");
        return false;
    }
}
