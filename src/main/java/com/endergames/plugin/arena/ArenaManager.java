package com.endergames.plugin.arena;

import com.endergames.plugin.EnderGames;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ArenaManager {
    private final EnderGames plugin;
    private final Map<String, Arena> arenas;
    private final File arenasFile;
    private FileConfiguration arenasConfig;

    public ArenaManager(EnderGames plugin) {
        this.plugin = plugin;
        this.arenas = new HashMap<>();
        this.arenasFile = new File(plugin.getDataFolder(), "arenas.yml");
        loadArenas();
    }

    public void loadArenas() {
        if (!arenasFile.exists()) {
            plugin.saveResource("arenas.yml", false);
        }

        arenasConfig = YamlConfiguration.loadConfiguration(arenasFile);

        ConfigurationSection arenasSection = arenasConfig.getConfigurationSection("arenas");
        if (arenasSection == null) return;

        for (String arenaName : arenasSection.getKeys(false)) {
            ConfigurationSection section = arenasSection.getConfigurationSection(arenaName);
            if (section == null) continue;

            Arena arena = new Arena(arenaName);
            arena.setEnabled(section.getBoolean("enabled", false));
            arena.setBorderSize(section.getInt("border-size", 200));

            // Load lobby
            if (section.contains("lobby")) {
                World world = Bukkit.getWorld(section.getString("lobby.world"));
                if (world != null) {
                    Location lobby = new Location(
                            world,
                            section.getDouble("lobby.x"),
                            section.getDouble("lobby.y"),
                            section.getDouble("lobby.z"),
                            (float) section.getDouble("lobby.yaw"),
                            (float) section.getDouble("lobby.pitch")
                    );
                    arena.setLobby(lobby);
                }
            }

            // Load center
            if (section.contains("center") && arena.getWorld() != null) {
                Location center = new Location(
                        arena.getWorld(),
                        section.getDouble("center.x"),
                        section.getDouble("center.y"),
                        section.getDouble("center.z")
                );
                arena.setCenter(center);
            }

            // Load spawn points
            ConfigurationSection spawns = section.getConfigurationSection("spawns");
            if (spawns != null && arena.getWorld() != null) {
                for (String key : spawns.getKeys(false)) {
                    Location loc = new Location(
                            arena.getWorld(),
                            spawns.getDouble(key + ".x"),
                            spawns.getDouble(key + ".y"),
                            spawns.getDouble(key + ".z"),
                            (float) spawns.getDouble(key + ".yaw"),
                            (float) spawns.getDouble(key + ".pitch")
                    );
                    arena.addSpawnPoint(loc);
                }
            }

            // Load chest locations
            ConfigurationSection chests = section.getConfigurationSection("chests");
            if (chests != null && arena.getWorld() != null) {
                for (String key : chests.getKeys(false)) {
                    Location loc = new Location(
                            arena.getWorld(),
                            chests.getDouble(key + ".x"),
                            chests.getDouble(key + ".y"),
                            chests.getDouble(key + ".z")
                    );
                    arena.addChestLocation(loc);
                }
            }

            // Load bounds
            if (section.contains("bounds")) {
                arena.setBounds(
                        section.getInt("bounds.minX"),
                        section.getInt("bounds.maxX"),
                        section.getInt("bounds.minZ"),
                        section.getInt("bounds.maxZ")
                );
            }

            arenas.put(arenaName, arena);
        }

        plugin.getLogger().info("Loaded " + arenas.size() + " arenas");
    }

    public void saveArenas() {
        ConfigurationSection arenasSection = arenasConfig.createSection("arenas");

        for (Arena arena : arenas.values()) {
            ConfigurationSection section = arenasSection.createSection(arena.getName());
            arena.saveToConfig(section);
        }

        try {
            arenasConfig.save(arenasFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save arenas: " + e.getMessage());
        }
    }

    public Arena getArena(String name) {
        return arenas.get(name);
    }

    public void createArena(String name) {
        arenas.put(name, new Arena(name));
    }

    public void deleteArena(String name) {
        arenas.remove(name);
        saveArenas();
    }

    public Map<String, Arena> getArenas() {
        return arenas;
    }

    public Arena getFirstEnabledArena() {
        return arenas.values().stream()
                .filter(Arena::isEnabled)
                .filter(Arena::isSetup)
                .findFirst()
                .orElse(null);
    }
}
