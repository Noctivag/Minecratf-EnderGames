package com.endergames.plugin.listeners;

import com.endergames.plugin.EnderGames;
import com.endergames.plugin.game.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class PlayerDamageListener implements Listener {
    private final EnderGames plugin;

    public PlayerDamageListener(EnderGames plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getEntity();

        if (!plugin.getGameManager().isInGame(player.getUniqueId())) {
            return;
        }

        GameState state = plugin.getGameManager().getState();

        // Cancel damage during waiting/starting/ending
        if (state == GameState.WAITING || state == GameState.STARTING || state == GameState.ENDING) {
            event.setCancelled(true);
            return;
        }

        // Grace period - cancel PvP damage only
        if (state == GameState.GRACE_PERIOD) {
            if (event instanceof EntityDamageByEntityEvent) {
                EntityDamageByEntityEvent damageEvent = (EntityDamageByEntityEvent) event;
                if (damageEvent.getDamager() instanceof Player) {
                    event.setCancelled(true);
                    damageEvent.getDamager().sendMessage(plugin.colorize("&cGrace period is active! PvP disabled."));
                }
            }
        }
    }

    @EventHandler
    public void onPlayerDamageByPlayer(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player)) {
            return;
        }

        Player victim = (Player) event.getEntity();
        Player attacker = (Player) event.getDamager();

        // Check if both players are in game
        if (!plugin.getGameManager().isInGame(victim.getUniqueId()) ||
            !plugin.getGameManager().isInGame(attacker.getUniqueId())) {
            return;
        }

        GameState state = plugin.getGameManager().getState();

        // Friendly fire check
        if (state == GameState.ACTIVE && !plugin.getConfig().getBoolean("combat.friendly-fire", false)) {
            // This plugin doesn't have teams, but you could expand it
        }
    }
}
