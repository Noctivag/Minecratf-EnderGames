package com.endergames.plugin.listeners;

import com.endergames.plugin.EnderGames;
import com.endergames.plugin.game.GameState;
import com.endergames.plugin.player.GamePlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class EnderPearlListener implements Listener {
    private final EnderGames plugin;

    public EnderPearlListener(EnderGames plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEnderPearlThrow(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getEntity().getShooter();

        if (!plugin.getGameManager().isInGame(player.getUniqueId())) {
            return;
        }

        GameState state = plugin.getGameManager().getState();
        if (state != GameState.ACTIVE && state != GameState.GRACE_PERIOD) {
            event.setCancelled(true);
            return;
        }

        GamePlayer gamePlayer = plugin.getGameManager().getGamePlayer(player.getUniqueId());
        if (gamePlayer == null) return;

        // Check cooldown
        int cooldown = plugin.getConfig().getInt("ender-features.enderpearl-cooldown-seconds", 3);
        long currentTime = System.currentTimeMillis() / 1000;
        long lastUse = gamePlayer.getLastEnderPearlUse();

        if (currentTime - lastUse < cooldown) {
            long remaining = cooldown - (currentTime - lastUse);
            player.sendMessage(plugin.colorize("&cEnderpearl on cooldown! " + remaining + "s remaining"));
            event.setCancelled(true);
            return;
        }

        gamePlayer.setLastEnderPearlUse(currentTime);
    }

    @EventHandler
    public void onEnderPearlTeleport(PlayerTeleportEvent event) {
        if (event.getCause() != PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {
            return;
        }

        Player player = event.getPlayer();

        if (!plugin.getGameManager().isInGame(player.getUniqueId())) {
            return;
        }

        // Remove enderpearl damage if configured
        int damage = plugin.getConfig().getInt("ender-features.enderpearl-damage", 0);
        if (damage == 0) {
            player.setFallDistance(0);
        }
    }
}
