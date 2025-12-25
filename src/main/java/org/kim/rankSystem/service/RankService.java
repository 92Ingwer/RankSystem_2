package org.kim.rankSystem.service;

import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.objects.Group;
import org.kim.rankSystem.objects.PlayerRank;

import java.util.UUID;

public class RankService {

    public int getGroupIdByName(String name) {
        for(Group group : LoadData.loadedGroups) {
            if(group.getName().equalsIgnoreCase(name)) {
                return group.getId();
            }
        }
        return -1;
    }
    public Group getGroupByName(String name) {
        for(Group group : LoadData.loadedGroups) {
            if(group.getName().equalsIgnoreCase(name)) {
                return group;
            }
        }
        return null;
    }
    public Group getGroupById(int id) {
        for(Group group : LoadData.loadedGroups) {
            if(group.getId() == id) {
                return group;
            }
        }
        return null;
    }
    public void editGroup(int groupId,String newName, String newPrefix, int newPriority) {
        for(Group group : LoadData.loadedGroups) {
            if(group.getId() == groupId) {
                group.setName(newName);
                group.setPrefix(newPrefix);
                group.setPriority(newPriority);
                break;
            }
        }
        for(PlayerRank playerRank : LoadData.playerRankHashMap.values()) {
            if(playerRank.getGroup().getId() == groupId) {
                playerRank.getGroup().setName(newName);
                playerRank.getGroup().setPrefix(newPrefix);
                playerRank.getGroup().setPriority(newPriority);
            }
        }
    }
    public void removePermission(int groupId, String permission) {
        for(PlayerRank playerRank : LoadData.playerRankHashMap.values()) {
            if(playerRank.getGroup().getId() == groupId) {
                playerRank.getGroup().getPermissions().remove(permission);
            }
        }
    }
    public void addPermission(int groupId, String permission) {
        for(PlayerRank playerRank : LoadData.playerRankHashMap.values()) {
            if(playerRank.getGroup().getId() == groupId) {
                playerRank.getGroup().getPermissions().add(permission);
            }
        }
    }
    public static boolean hasPermission(UUID uuid, String permission) {
        PlayerRank playerRank = LoadData.playerRankHashMap.get(uuid);
        if(playerRank != null) {
            return (playerRank.getGroup().getPermissions().contains(permission) || playerRank.getAdditionalPermissions().contains(permission));
        }
        return false;
    }
}
