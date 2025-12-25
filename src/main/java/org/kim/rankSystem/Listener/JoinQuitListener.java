package org.kim.rankSystem.Listener;

import com.destroystokyo.paper.profile.PlayerProfile;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.objects.PlayerRank;
import org.kim.rankSystem.service.RankService;
import org.kim.rankSystem.service.TablistService;

import java.util.ArrayList;
import java.util.UUID;

public class JoinQuitListener implements Listener {

    @EventHandler
    public void onLogin(AsyncPlayerPreLoginEvent event) {
        PlayerProfile profile = event.getPlayerProfile();
        UUID uuid = profile.getId();
        LoadData loadData = new LoadData();
        loadData.existsPlayer(uuid).thenAccept(exists -> {
            if (!exists) {
                loadData.addNewPlayer(uuid, profile.getName());
            }
            PlayerRank playerRank = loadData.loadPlayerData(uuid).join();
            LoadData.playerRankHashMap.put(uuid, playerRank);
        });
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerRank playerRank = LoadData.playerRankHashMap.get(player.getUniqueId());
        RankService rankService = new RankService();
        if (playerRank == null) {
            playerRank = new PlayerRank(rankService.getGroupById(1), null, new ArrayList<>());
        }
        TablistService tablistService = new TablistService();
        tablistService.applyTablist(player, playerRank);
        event.joinMessage(MiniMessage.miniMessage().deserialize("<green>Welcome " + playerRank.getGroup().getPrefix() + " " + player.getName() + " to the server!"));
    }

}
