package org.kim.rankSystem.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.objects.Group;
import org.kim.rankSystem.objects.PlayerRank;
import org.kim.rankSystem.service.RankService;

public class PermissionCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if(!(commandSender instanceof Player player)) {
            commandSender.sendMessage("§cThis command can only be executed by a player.");
            return true;
        }
        if(strings.length == 0) {
            player.sendMessage("§cUsage: /permission <add|remove|list|create>");
            return true;
        }
        RankService rankService = new RankService();
        LoadData loadData = new LoadData();
        switch (strings[0].toLowerCase()) {
            case "add" -> {
                if (strings.length != 4) {
                    player.sendMessage("§cUsage: /permission add <Group/Player> <name> <permission>");
                    return true;
                }
                String type = strings[1];
                String name = strings[2];
                String permission = strings[3];
                if(!LoadData.loadedPermissions.contains(permission) && !permission.equals("*")) {
                    player.sendMessage("§cPermission " + permission + " does not exists.");
                    return true;
                }
                if(type.equalsIgnoreCase("group")) {
                    Group group = rankService.getGroupByName(name);
                    if(group == null) {
                        player.sendMessage("§cGroup " + name + " does not exist.");
                        return true;
                    }
                    if(group.getPermissions().contains(permission)) {
                        player.sendMessage("§cGroup " + name + " already has permission " + permission + ".");
                        return true;
                    }
                    if(permission.equals("*")) {
                        group.getPermissions().clear();
                        for(String perm : LoadData.loadedPermissions) {
                            loadData.addPermissionToGroup(group.getId(), perm);
                            group.getPermissions().add(perm);
                            rankService.addPermission(group.getId(), permission);
                        }
                        player.sendMessage("§aAll permissions added to group " + name + ".");
                        return true;
                    }
                    group.getPermissions().add(permission);
                    rankService.addPermission(group.getId(), permission);
                    player.sendMessage("§aPermission " + permission + " added to group " + name + ".");
                    loadData.addPermissionToGroup(group.getId(), permission);
                } else if(type.equalsIgnoreCase("player")) {
                    Player target = Bukkit.getPlayer(name);
                    if(target == null) {
                        player.sendMessage("§cPlayer " + name + " is not online.");
                        return true;
                    }
                    if(LoadData.playerRankHashMap.get(target.getUniqueId()).getAdditionalPermissions().contains(permission)) {
                        player.sendMessage("§cPlayer " + name + " already has permission " + permission + ".");
                        return true;
                    }
                    if(permission.equals("*")) {
                        PlayerRank playerRank = LoadData.playerRankHashMap.get(target.getUniqueId());
                        playerRank.getAdditionalPermissions().clear();
                        for(String perm : LoadData.loadedPermissions) {
                            loadData.addPermissionToPlayer(target.getUniqueId(), perm);
                            playerRank.getAdditionalPermissions().add(perm);
                        }
                        player.sendMessage("§aAll permissions added to player " + name + ".");
                        return true;
                    }
                    loadData.addPermissionToPlayer(target.getUniqueId(), permission);
                    PlayerRank playerRank = LoadData.playerRankHashMap.get(target.getUniqueId());
                    playerRank.getAdditionalPermissions().add(permission);
                    player.sendMessage("§aPermission " + permission + " added to player " + name + ".");
                } else {
                    player.sendMessage("§cInvalid type. Use 'Group' or 'Player'.");
                }
                return true;
            }
            case "remove" -> {
                if (strings.length != 4) {
                    player.sendMessage("§cUsage: /permission remove <Group/Player> <name> <permission>");
                    return true;
                }
                String type = strings[1];
                String name = strings[2];
                String permission = strings[3];
                if(!LoadData.loadedPermissions.contains(permission)) {
                    player.sendMessage("§cPermission " + permission + " does not exists.");
                    return true;
                }
                if(type.equalsIgnoreCase("group")) {
                    Group group = rankService.getGroupByName(name);
                    if(group == null) {
                        player.sendMessage("§cGroup " + name + " does not exist.");
                        return true;
                    }
                    group.getPermissions().remove(permission);
                    player.sendMessage("§aPermission " + permission + " removed from group " + name + ".");
                    rankService.removePermission(group.getId(), permission);
                    loadData.removePermissionFromGroup(group.getId(), permission);
                } else if(type.equalsIgnoreCase("player")) {
                    Player target = Bukkit.getPlayer(name);
                    if(target == null) {
                        player.sendMessage("§cPlayer " + name + " is not online.");
                        return true;
                    }
                    loadData.removePermissionFromPlayer(target.getUniqueId(), permission);
                    PlayerRank playerRank = LoadData.playerRankHashMap.get(target.getUniqueId());
                    playerRank.getAdditionalPermissions().remove(permission);
                    player.sendMessage("§aPermission " + permission + " removed from player " + name + ".");
                } else {
                    player.sendMessage("§cInvalid type. Use 'Group' or 'Player'.");
                }
                return true;
            }
            case "list" -> {
                if(strings.length == 1) {
                    player.sendMessage("§aAll loaded permissions:");
                    for(String perm : LoadData.loadedPermissions) {
                        player.sendMessage("§e- " + perm);
                    }
                    return true;
                }
                if (strings.length != 3) {
                    player.sendMessage("§cUsage: /permission list <Group/Player> <name>");
                    return true;
                }
                String type = strings[1];
                String name = strings[2];
                if(type.equalsIgnoreCase("group")) {
                    Group group = rankService.getGroupByName(name);
                    if(group == null) {
                        player.sendMessage("§cGroup " + name + " does not exist.");
                        return true;
                    }
                    player.sendMessage("§aPermissions for group " + name + ":");
                    for(String perm : group.getPermissions()) {
                        player.sendMessage("§e- " + perm);
                    }
                } else if(type.equalsIgnoreCase("player")) {
                    Player target = Bukkit.getPlayer(name);
                    if(target == null) {
                        player.sendMessage("§cPlayer " + name + " is not online.");
                        return true;
                    }
                    PlayerRank playerRank = LoadData.playerRankHashMap.get(target.getUniqueId());
                    player.sendMessage("§aAdditional permissions for player " + name + ":");
                    for(String perm : playerRank.getAdditionalPermissions()) {
                        player.sendMessage("§e- " + perm);
                    }
                } else {
                    player.sendMessage("§cInvalid type. Use 'Group' or 'Player'.");
                }
                return true;
            }
            case "create" -> {
                if (strings.length != 2) {
                    player.sendMessage("§cUsage: /permission create <permission>");
                    return true;
                }
                String permission = strings[1];
                if(LoadData.loadedPermissions.contains(permission)) {
                    player.sendMessage("§cPermission " + permission + " already exists.");
                    return true;
                }
                loadData.addPermissionIfNotExists(permission).thenRun(() -> {
                    LoadData.loadedPermissions.add(permission);
                    player.sendMessage("§aPermission " + permission + " created.");
                });
                return true;
            }
            case "delete" -> {
                if (strings.length != 2) {
                    player.sendMessage("§cUsage: /permission delete <permission>");
                    return true;
                }
                String permission = strings[1];
                if(!LoadData.loadedPermissions.contains(permission)) {
                    player.sendMessage("§cPermission " + permission + " does not exist.");
                    return true;
                }
                loadData.deletePermission(permission).thenRun(() -> {
                    LoadData.loadedPermissions.remove(permission);
                    player.sendMessage("§aPermission " + permission + " deleted.");
                });
                return true;
            }
        }
        return false;
    }
}
