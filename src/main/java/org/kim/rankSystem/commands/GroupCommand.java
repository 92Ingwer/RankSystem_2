package org.kim.rankSystem.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.objects.Group;
import org.kim.rankSystem.service.RankService;
import org.kim.rankSystem.service.TablistService;

public class GroupCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage("§cThis command can only be executed by a player.");
            return true;
        }
        if (strings.length == 0) {
            player.sendMessage("§cUsage: /group <create|delete|list> [groupName] [prefix] [priority]");
            return true;
        }
        TablistService tablistService = new TablistService();
        String subCommand = strings[0];
        LoadData loadData = new LoadData();
        RankService rankService = new RankService();
        switch (subCommand.toLowerCase()) {
            case "create" -> {
                if (strings.length != 4) {
                    player.sendMessage("§cUsage: /group create <groupName> <prefix> <priority>");
                    return true;
                }
                String groupName = strings[1];
                if(LoadData.loadedGroups.stream().anyMatch(g -> g.getName().equalsIgnoreCase(groupName))) {
                    player.sendMessage("§cGroup " + groupName + " already exists.");
                    return true;
                }
                String prefix = strings[2];
                int priority;
                try {
                    priority = Integer.parseInt(strings[3]);
                } catch (NumberFormatException e) {
                    player.sendMessage("§cPriority must be a number.");
                    return true;
                }
                player.sendMessage("§aGroup " + groupName + " with prefix " + prefix + " and priority " + priority + "  created.");
                loadData.addGroup(groupName, prefix, priority).thenRun(() -> player.sendMessage("§aGroup " + groupName + " with prefix " + prefix + " and priority " + priority + "  created."));
                return true;
            }
            case "delete" -> {
                if (strings.length != 2) {
                    player.sendMessage("§cUsage: /group delete <groupName>");
                    return true;
                }
                String groupName = strings[1];
                int groupId = rankService.getGroupIdByName(groupName);
                if (groupId == -1) {
                    player.sendMessage("§cGroup " + groupName + " does not exist.");
                    return true;
                }
                if (groupId == 1) {
                    player.sendMessage("§cYou cannot delete the default group.");
                    return true;
                }
                loadData.deleteGroup(groupId).thenRun(() -> player.sendMessage("§aGroup " + groupName + " deleted."));
                return true;
            }
            case "list" -> {
                player.sendMessage("§aListing all groups:");
                for (Group group : LoadData.loadedGroups) {
                    player.sendMessage("§eName: " + group.getName() + ", Prefix: " + group.getPrefix() + ", Priority: " + group.getPriority());
                }
                return true;
            }
            case "edit" -> {
                if (strings.length != 5) {
                    player.sendMessage("§cUsage: /group edit <groupName> <newName> <newPrefix> <newPriority>");
                    return true;
                }
                String groupName = strings[1];
                String newName = strings[2];
                String newPrefix = strings[3];
                int newPriority;
                try {
                    newPriority = Integer.parseInt(strings[4]);
                } catch (NumberFormatException e) {
                    player.sendMessage("§cPriority must be a number.");
                    return true;
                }
                int groupId = rankService.getGroupIdByName(groupName);
                if (groupId == -1) {
                    player.sendMessage("§cGroup " + groupName + " does not exist.");
                    return true;
                }
                Group group = rankService.getGroupById(groupId);
                tablistService.onRankPriorityChange(group, newPriority);
                rankService.editGroup(groupId, newName, newPrefix, newPriority);
                loadData.editGroup(groupId, newName, newPrefix, newPriority).thenRun(() -> {
                    player.sendMessage("§aGroup " + groupName + " edited to Name: " + newName + ", Prefix: " + newPrefix + ", Priority: " + newPriority);
                });
            }
            default -> {
                player.sendMessage("§cUnknown subcommand. Usage: /group <create|delete|list> [groupName] [prefix]");
                return true;
            }
        }
        return false;
    }
}
