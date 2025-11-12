package com.endergames.plugin.listeners;

import com.endergames.plugin.EnderGames;
import com.endergames.plugin.game.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PlayerDeathListener implements Listener {
    private final EnderGames plugin;

    public PlayerDeathListener(EnderGames plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getPlayer();

        if (!plugin.getGameManager().isInGame(player.getUniqueId())) {
            return;
        }

        GameState state = plugin.getGameManager().getState();
        if (state != GameState.ACTIVE && state != GameState.GRACE_PERIOD) {
            return;
        }

        // Clear drops if configured
        if (!plugin.getConfig().getBoolean("combat.keep-inventory", false)) {
            event.setKeepInventory(false);
        } else {
            event.setKeepInventory(true);
            event.getDrops().clear();
        }

        // Eliminate player
        Player killer = player.getKiller();
        plugin.getGameManager().eliminatePlayer(player, killer);

        // Prevent respawn screen
        event.setCancelled(false);
    }
}
