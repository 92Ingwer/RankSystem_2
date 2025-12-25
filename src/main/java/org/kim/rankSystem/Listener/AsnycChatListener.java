package org.kim.rankSystem.Listener;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.objects.PlayerRank;
import org.kim.rankSystem.service.RankService;

import java.awt.*;

public class AsnycChatListener implements Listener {

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        PlayerRank playerRank = LoadData.playerRankHashMap.get(player.getUniqueId());
        Component message = event.message();
        Component prefix = MiniMessage.miniMessage().deserialize(playerRank.getGroup().getPrefix());
        Component name = Component.text(player.getName()).color(net.kyori.adventure.text.format.NamedTextColor.GRAY);
        Component arrow = Component.text(" » ").color(net.kyori.adventure.text.format.NamedTextColor.GRAY);
        Component formattedMessage = Component.empty().append(prefix).append(Component.space()).append(name).append(arrow).append(message.color(net.kyori.adventure.text.format.NamedTextColor.GRAY));
        event.renderer((source, sourceDisplayName, msg, viewer) -> formattedMessage);
    }

}
