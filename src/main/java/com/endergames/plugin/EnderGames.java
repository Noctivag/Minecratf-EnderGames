package com.endergames.plugin;

import com.endergames.plugin.arena.ArenaManager;
import com.endergames.plugin.commands.EnderGamesCommand;
import com.endergames.plugin.game.GameManager;
import com.endergames.plugin.listeners.*;
import org.bukkit.plugin.java.JavaPlugin;

public class EnderGames extends JavaPlugin {
    private static EnderGames instance;
    private GameManager gameManager;
    private ArenaManager arenaManager;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Initialize managers
        arenaManager = new ArenaManager(this);
        gameManager = new GameManager(this);

        // Register commands
        getCommand("endergames").setExecutor(new EnderGamesCommand(this));

        // Register listeners
        registerListeners();

        getLogger().info("EnderGames plugin has been enabled!");
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            gameManager.shutdown();
        }
        if (arenaManager != null) {
            arenaManager.saveArenas();
        }
        getLogger().info("EnderGames plugin has been disabled!");
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerDamageListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(this), this);
        getServer().getPluginManager().registerEvents(new EnderPearlListener(this), this);
        getServer().getPluginManager().registerEvents(new ChestInteractListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);
    }

    public static EnderGames getInstance() {
        return instance;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public String getMessage(String key) {
        String prefix = getConfig().getString("messages.prefix", "&5[&dEnderGames&5]&r ");
        String message = getConfig().getString("messages." + key, key);
        return colorize(prefix + message);
    }

    public String getMessageRaw(String key) {
        return colorize(getConfig().getString("messages." + key, key));
    }

    public String colorize(String message) {
        return message.replace("&", "§");
    }
}
