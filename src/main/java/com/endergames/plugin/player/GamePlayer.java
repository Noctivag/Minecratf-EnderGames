package com.endergames.plugin.player;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class GamePlayer {
    private final UUID uuid;
    private final String name;
    private int kills;
    private long lastEnderPearlUse;
    private long lastTeleportUse;
    private boolean alive;
    private ItemStack[] savedInventory;
    private ItemStack[] savedArmor;

    public GamePlayer(Player player) {
        this.uuid = player.getUniqueId();
        this.name = player.getName();
        this.kills = 0;
        this.lastEnderPearlUse = 0;
        this.lastTeleportUse = 0;
        this.alive = true;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public int getKills() {
        return kills;
    }

    public void addKill() {
        this.kills++;
    }

    public long getLastEnderPearlUse() {
        return lastEnderPearlUse;
    }

    public void setLastEnderPearlUse(long time) {
        this.lastEnderPearlUse = time;
    }

    public long getLastTeleportUse() {
        return lastTeleportUse;
    }

    public void setLastTeleportUse(long time) {
        this.lastTeleportUse = time;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public void saveInventory(ItemStack[] inventory, ItemStack[] armor) {
        this.savedInventory = inventory;
        this.savedArmor = armor;
    }

    public ItemStack[] getSavedInventory() {
        return savedInventory;
    }

    public ItemStack[] getSavedArmor() {
        return savedArmor;
    }
}
