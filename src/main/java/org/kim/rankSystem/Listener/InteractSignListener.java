package org.kim.rankSystem.Listener;

import io.papermc.paper.event.player.PlayerOpenSignEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.kim.rankSystem.commands.SignCommand;
import org.kim.rankSystem.objects.PlayerRank;

import java.awt.*;
import java.util.UUID;

public class InteractSignListener implements Listener {

    @EventHandler
    public void onSignInteract(PlayerOpenSignEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        if (!SignCommand.signHashmap.containsKey(uuid)) {
            return;
        }
        event.setCancelled(true);
        PlayerRank playerRank = SignCommand.signHashmap.remove(uuid);
        Sign sign = event.getSign();
        String prefix = playerRank.getGroup().getPrefix();
        String name = event.getPlayer().getName();
        Component prefixComponent = MiniMessage.miniMessage()
                .deserialize(prefix != null ? prefix : "");
        sign.getSide(Side.FRONT).line(2, prefixComponent.append(Component.text(name).color(TextColor.color(Color.GRAY.getRGB()))));
        sign.update();
        event.getPlayer().sendMessage("§aSign has been set to " + name + "'s rank.");
    }

}
