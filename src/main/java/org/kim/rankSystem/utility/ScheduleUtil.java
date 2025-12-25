package org.kim.rankSystem.utility;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.objects.PlayerRank;
import org.kim.rankSystem.service.RankService;
import org.kim.rankSystem.service.TablistService;

import java.util.UUID;

public class ScheduleUtil {
    public void startRankCheck() {
        new BukkitRunnable() {
            @Override
            public void run() {
                LoadData loadData = new LoadData();
                TablistService tablistService = new TablistService();
                for (PlayerRank playerRank : LoadData.playerRankHashMap.values()) {
                    if (playerRank.getExpirationDate() != null && playerRank.getExpirationDate().isBefore(java.time.LocalDateTime.now())) {
                        RankService rankService = new RankService();
                        playerRank.setGroup(rankService.getGroupById(1));
                        playerRank.setExpirationDate(null);
                        UUID uuid = LoadData.playerRankHashMap.entrySet().stream().filter(entry -> entry.getValue().equals(playerRank)).map(java.util.Map.Entry::getKey).findFirst().orElse(null);
                        tablistService.applyTablist(Bukkit.getPlayer(uuid), playerRank);
                        loadData.updatePlayerRank(uuid, 1, null);
                    }
                }
            }
        }.runTaskTimer(org.kim.rankSystem.RankSystem.getInstance(), 0L, 20L);
    }
}
