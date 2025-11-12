package com.endergames.plugin.arena;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class Arena {
    private final String name;
    private Location lobby;
    private World world;
    private List<Location> spawnPoints;
    private List<Location> chestLocations;
    private Location center;
    private int borderSize;
    private int minX, maxX, minZ, maxZ;
    private boolean enabled;

    public Arena(String name) {
        this.name = name;
        this.spawnPoints = new ArrayList<>();
        this.chestLocations = new ArrayList<>();
        this.enabled = false;
        this.borderSize = 200;
    }

    public String getName() {
        return name;
    }

    public Location getLobby() {
        return lobby;
    }

    public void setLobby(Location lobby) {
        this.lobby = lobby;
        this.world = lobby.getWorld();
    }

    public World getWorld() {
        return world;
    }

    public List<Location> getSpawnPoints() {
        return spawnPoints;
    }

    public void addSpawnPoint(Location location) {
        this.spawnPoints.add(location);
    }

    public void clearSpawnPoints() {
        this.spawnPoints.clear();
    }

    public List<Location> getChestLocations() {
        return chestLocations;
    }

    public void addChestLocation(Location location) {
        this.chestLocations.add(location);
    }

    public void clearChestLocations() {
        this.chestLocations.clear();
    }

    public Location getCenter() {
        return center;
    }

    public void setCenter(Location center) {
        this.center = center;
    }

    public int getBorderSize() {
        return borderSize;
    }

    public void setBorderSize(int borderSize) {
        this.borderSize = borderSize;
    }

    public void setBounds(int minX, int maxX, int minZ, int maxZ) {
        this.minX = minX;
        this.maxX = maxX;
        this.minZ = minZ;
        this.maxZ = maxZ;
    }

    public boolean isInBounds(Location location) {
        if (location.getWorld() != world) return false;
        int x = location.getBlockX();
        int z = location.getBlockZ();
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isSetup() {
        return lobby != null && !spawnPoints.isEmpty() && center != null;
    }

    public void saveToConfig(ConfigurationSection section) {
        section.set("enabled", enabled);
        section.set("border-size", borderSize);

        if (lobby != null) {
            section.set("lobby.world", lobby.getWorld().getName());
            section.set("lobby.x", lobby.getX());
            section.set("lobby.y", lobby.getY());
            section.set("lobby.z", lobby.getZ());
            section.set("lobby.yaw", lobby.getYaw());
            section.set("lobby.pitch", lobby.getPitch());
        }

        if (center != null) {
            section.set("center.x", center.getX());
            section.set("center.y", center.getY());
            section.set("center.z", center.getZ());
        }

        ConfigurationSection spawns = section.createSection("spawns");
        for (int i = 0; i < spawnPoints.size(); i++) {
            Location loc = spawnPoints.get(i);
            spawns.set(i + ".x", loc.getX());
            spawns.set(i + ".y", loc.getY());
            spawns.set(i + ".z", loc.getZ());
            spawns.set(i + ".yaw", loc.getYaw());
            spawns.set(i + ".pitch", loc.getPitch());
        }

        ConfigurationSection chests = section.createSection("chests");
        for (int i = 0; i < chestLocations.size(); i++) {
            Location loc = chestLocations.get(i);
            chests.set(i + ".x", loc.getX());
            chests.set(i + ".y", loc.getY());
            chests.set(i + ".z", loc.getZ());
        }

        section.set("bounds.minX", minX);
        section.set("bounds.maxX", maxX);
        section.set("bounds.minZ", minZ);
        section.set("bounds.maxZ", maxZ);
    }
}
