package com.endergames.plugin.listeners;

import com.endergames.plugin.EnderGames;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {
    private final EnderGames plugin;

    public PlayerQuitListener(EnderGames plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (plugin.getGameManager().isInGame(player.getUniqueId())) {
            plugin.getGameManager().leaveGame(player);
        }
    }
}
