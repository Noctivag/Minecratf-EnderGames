package com.endergames.plugin.listeners;

import com.endergames.plugin.EnderGames;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {
    private final EnderGames plugin;

    public PlayerJoinListener(EnderGames plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Auto-join can be implemented here if desired
    }
}
