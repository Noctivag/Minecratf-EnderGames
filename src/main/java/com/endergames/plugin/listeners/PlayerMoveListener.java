package com.endergames.plugin.listeners;

import com.endergames.plugin.EnderGames;
import com.endergames.plugin.arena.Arena;
import com.endergames.plugin.game.GameState;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerMoveListener implements Listener {
    private final EnderGames plugin;

    public PlayerMoveListener(EnderGames plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (!plugin.getGameManager().isInGame(player.getUniqueId())) {
            return;
        }

        GameState state = plugin.getGameManager().getState();
        Arena arena = plugin.getGameManager().getCurrentArena();

        // Prevent movement during starting countdown
        if (state == GameState.STARTING) {
            Location from = event.getFrom();
            Location to = event.getTo();

            if (to != null && (from.getX() != to.getX() || from.getZ() != to.getZ())) {
                event.setCancelled(true);
            }
        }

        // Check arena bounds
        if ((state == GameState.ACTIVE || state == GameState.GRACE_PERIOD) && arena != null) {
            Location to = event.getTo();
            if (to != null && !arena.isInBounds(to)) {
                player.sendMessage(plugin.colorize("&cYou can't leave the arena!"));
                event.setCancelled(true);
            }
        }
    }
}
