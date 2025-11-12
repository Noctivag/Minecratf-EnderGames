package com.endergames.plugin.listeners;

import com.endergames.plugin.EnderGames;
import com.endergames.plugin.game.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockBreakListener implements Listener {
    private final EnderGames plugin;

    public BlockBreakListener(EnderGames plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (!plugin.getGameManager().isInGame(player.getUniqueId())) {
            return;
        }

        GameState state = plugin.getGameManager().getState();

        // Only allow breaking during active game
        if (state != GameState.ACTIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        if (!plugin.getGameManager().isInGame(player.getUniqueId())) {
            return;
        }

        GameState state = plugin.getGameManager().getState();

        // Only allow placing during active game
        if (state != GameState.ACTIVE) {
            event.setCancelled(true);
        }
    }
}
