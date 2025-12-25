package org.kim.rankSystem.service;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.objects.Group;
import org.kim.rankSystem.objects.PlayerRank;

public class TablistService {

    public void applyTablist(Player player, PlayerRank rank) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Group group = rank.getGroup();
        int priority = group.getPriority();
        String teamName = String.format("%06d_%s", 999999 - priority, group.getName().toLowerCase());
        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
            team.prefix(MiniMessage.miniMessage().deserialize(group.getPrefix() + " "));
            team.color(NamedTextColor.GRAY);
            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
        }
        for (Team t : scoreboard.getTeams()) {
            if (t.hasEntry(player.getName())) {
                t.removeEntry(player.getName());
            }
        }
        team.addEntry(player.getName());
    }

    public void onRankPriorityChange(Group group, int newPriority) {
        int oldPriority = group.getPriority();
        group.setPriority(newPriority);
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        String oldTeamName = buildTeamName(group.getName(), oldPriority);
        String newTeamName = buildTeamName(group.getName(), newPriority);
        Team oldTeam = scoreboard.getTeam(oldTeamName);
        Team newTeam = scoreboard.getTeam(newTeamName);
        if (newTeam == null) {
            newTeam = scoreboard.registerNewTeam(newTeamName);
            newTeam.prefix(MiniMessage.miniMessage()
                    .deserialize(group.getPrefix() + " "));
            newTeam.color(NamedTextColor.GRAY);
        }
        if (oldTeam != null) {
            for (String entry : oldTeam.getEntries()) {
                newTeam.addEntry(entry);
            }
            oldTeam.unregister();
        }
    }

    private String buildTeamName(String groupName, int priority) {
        return String.format("%06d_%s", 999999 - priority, groupName.toLowerCase());
    }

}
