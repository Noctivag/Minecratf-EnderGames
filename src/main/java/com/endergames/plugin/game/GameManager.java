package com.endergames.plugin.game;

import com.endergames.plugin.EnderGames;
import com.endergames.plugin.arena.Arena;
import com.endergames.plugin.player.GamePlayer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.*;

import java.util.*;
import java.util.stream.Collectors;

public class GameManager {
    private final EnderGames plugin;
    private GameState state;
    private Arena currentArena;
    private final Map<UUID, GamePlayer> players;
    private final Set<UUID> spectators;
    private int countdown;
    private int gracePeriod;
    private int gameTime;
    private BukkitTask gameTask;
    private BukkitTask chestRefillTask;

    public GameManager(EnderGames plugin) {
        this.plugin = plugin;
        this.state = GameState.WAITING;
        this.players = new HashMap<>();
        this.spectators = new HashSet<>();
    }

    public void joinGame(Player player) {
        if (players.containsKey(player.getUniqueId())) {
            player.sendMessage(plugin.getMessage("already-in-game"));
            return;
        }

        if (currentArena == null) {
            currentArena = plugin.getArenaManager().getFirstEnabledArena();
            if (currentArena == null) {
                player.sendMessage(plugin.colorize("&cNo arena available!"));
                return;
            }
        }

        int maxPlayers = plugin.getConfig().getInt("game.max-players", 24);
        if (players.size() >= maxPlayers) {
            player.sendMessage(plugin.getMessage("game-full"));
            return;
        }

        if (state != GameState.WAITING && state != GameState.STARTING) {
            player.sendMessage(plugin.colorize("&cGame already in progress!"));
            return;
        }

        GamePlayer gamePlayer = new GamePlayer(player);
        players.put(player.getUniqueId(), gamePlayer);

        // Save inventory
        gamePlayer.saveInventory(player.getInventory().getContents(), player.getInventory().getArmorContents());
        player.getInventory().clear();

        // Teleport to lobby
        player.teleport(currentArena.getLobby());
        player.setGameMode(GameMode.ADVENTURE);

        String message = plugin.getMessageRaw("joined-game")
                .replace("{current}", String.valueOf(players.size()))
                .replace("{max}", String.valueOf(maxPlayers));
        player.sendMessage(plugin.getMessage("prefix") + message);

        // Broadcast to all players
        broadcastToPlayers(plugin.colorize("&e" + player.getName() + " joined! &7(" + players.size() + "/" + maxPlayers + ")"));

        // Check if we can start
        int minPlayers = plugin.getConfig().getInt("game.min-players", 2);
        if (players.size() >= minPlayers && state == GameState.WAITING) {
            startCountdown();
        }

        updateScoreboard(player);
    }

    public void leaveGame(Player player) {
        if (!players.containsKey(player.getUniqueId())) {
            player.sendMessage(plugin.getMessage("not-in-game"));
            return;
        }

        GamePlayer gamePlayer = players.remove(player.getUniqueId());

        // Restore inventory
        if (gamePlayer.getSavedInventory() != null) {
            player.getInventory().setContents(gamePlayer.getSavedInventory());
            player.getInventory().setArmorContents(gamePlayer.getSavedArmor());
        }

        player.setGameMode(GameMode.SURVIVAL);
        player.sendMessage(plugin.getMessage("left-game"));

        // Check if game should end
        if (state == GameState.ACTIVE || state == GameState.GRACE_PERIOD) {
            checkWinCondition();
        }

        // Cancel countdown if not enough players
        int minPlayers = plugin.getConfig().getInt("game.min-players", 2);
        if (players.size() < minPlayers && state == GameState.STARTING) {
            cancelCountdown();
        }

        removeScoreboard(player);
    }

    private void startCountdown() {
        state = GameState.STARTING;
        countdown = plugin.getConfig().getInt("game.countdown-seconds", 30);

        gameTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (countdown <= 0) {
                    startGame();
                    cancel();
                    return;
                }

                if (countdown <= 10 || countdown % 10 == 0) {
                    String message = plugin.getMessageRaw("game-starting")
                            .replace("{seconds}", String.valueOf(countdown));
                    broadcastToPlayers(message);
                    playersPlaySound(Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                }

                countdown--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void cancelCountdown() {
        if (gameTask != null) {
            gameTask.cancel();
            gameTask = null;
        }
        state = GameState.WAITING;
        broadcastToPlayers(plugin.colorize("&cCountdown cancelled - not enough players!"));
    }

    private void startGame() {
        state = GameState.GRACE_PERIOD;
        gracePeriod = plugin.getConfig().getInt("game.grace-period-seconds", 15);
        gameTime = 0;

        // Teleport players to spawn points
        List<Location> spawns = new ArrayList<>(currentArena.getSpawnPoints());
        Collections.shuffle(spawns);

        int spawnIndex = 0;
        for (UUID uuid : players.keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                Location spawn = spawns.get(spawnIndex % spawns.size());
                player.teleport(spawn);
                player.setGameMode(GameMode.SURVIVAL);
                player.setHealth(20);
                player.setFoodLevel(20);
                player.getInventory().clear();
                giveStarterKit(player);
                spawnIndex++;
            }
        }

        String message = plugin.getMessageRaw("game-started")
                .replace("{grace}", String.valueOf(gracePeriod));
        broadcastToPlayers(message);
        playersPlaySound(Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.0f);

        // Setup world border
        setupWorldBorder();

        // Fill chests
        fillChests();

        // Start game timer
        startGameTimer();
    }

    private void startGameTimer() {
        gameTask = new BukkitRunnable() {
            @Override
            public void run() {
                gameTime++;

                // Grace period end
                if (state == GameState.GRACE_PERIOD && gameTime >= gracePeriod) {
                    state = GameState.ACTIVE;
                    broadcastToPlayers(plugin.getMessage("grace-ended"));
                    playersPlaySound(Sound.ENTITY_WITHER_SPAWN, 1.0f, 1.0f);
                }

                // Border shrink
                if (plugin.getConfig().getBoolean("game.border-shrink-enabled", true)) {
                    int shrinkStart = plugin.getConfig().getInt("game.border-shrink-start-minutes", 10) * 60;
                    if (gameTime == shrinkStart) {
                        shrinkWorldBorder();
                    }
                }

                // Update scoreboards
                updateAllScoreboards();
            }
        }.runTaskTimer(plugin, 0L, 20L);

        // Chest refill task
        int refillInterval = plugin.getConfig().getInt("supply-chests.refill-interval-minutes", 5) * 60 * 20;
        chestRefillTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (state == GameState.ACTIVE) {
                    fillChests();
                    broadcastToPlayers(plugin.getMessage("chest-refilled"));
                    playersPlaySound(Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);
                }
            }
        }.runTaskTimer(plugin, refillInterval, refillInterval);
    }

    public void eliminatePlayer(Player player, Player killer) {
        GamePlayer gamePlayer = players.get(player.getUniqueId());
        if (gamePlayer == null || !gamePlayer.isAlive()) return;

        gamePlayer.setAlive(false);
        spectators.add(player.getUniqueId());

        if (killer != null) {
            GamePlayer killerGamePlayer = players.get(killer.getUniqueId());
            if (killerGamePlayer != null) {
                killerGamePlayer.addKill();
            }
        }

        player.setGameMode(GameMode.SPECTATOR);

        long remaining = players.values().stream().filter(GamePlayer::isAlive).count();
        String message = plugin.getMessageRaw("player-eliminated")
                .replace("{player}", player.getName())
                .replace("{remaining}", String.valueOf(remaining));
        broadcastToPlayers(message);

        checkWinCondition();
    }

    private void checkWinCondition() {
        List<GamePlayer> alivePlayers = players.values().stream()
                .filter(GamePlayer::isAlive)
                .collect(Collectors.toList());

        if (alivePlayers.size() == 1) {
            GamePlayer winner = alivePlayers.get(0);
            Player winnerPlayer = Bukkit.getPlayer(winner.getUuid());
            if (winnerPlayer != null) {
                endGame(winnerPlayer);
            }
        } else if (alivePlayers.isEmpty()) {
            endGame(null);
        }
    }

    private void endGame(Player winner) {
        state = GameState.ENDING;

        if (winner != null) {
            String message = plugin.getMessageRaw("winner-announced")
                    .replace("{player}", winner.getName());
            broadcastToPlayers(message);
            playersPlaySound(Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

            // Execute winner commands
            List<String> commands = plugin.getConfig().getStringList("rewards.winner-commands");
            for (String command : commands) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                        command.replace("{player}", winner.getName()));
            }
        }

        // Cleanup after 10 seconds
        new BukkitRunnable() {
            @Override
            public void run() {
                resetGame();
            }
        }.runTaskLater(plugin, 200L);
    }

    private void resetGame() {
        // Stop tasks
        if (gameTask != null) {
            gameTask.cancel();
            gameTask = null;
        }
        if (chestRefillTask != null) {
            chestRefillTask.cancel();
            chestRefillTask = null;
        }

        // Restore players
        for (UUID uuid : new HashSet<>(players.keySet())) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                GamePlayer gamePlayer = players.get(uuid);
                if (gamePlayer.getSavedInventory() != null) {
                    player.getInventory().setContents(gamePlayer.getSavedInventory());
                    player.getInventory().setArmorContents(gamePlayer.getSavedArmor());
                }
                player.setGameMode(GameMode.SURVIVAL);
                removeScoreboard(player);
            }
        }

        players.clear();
        spectators.clear();
        state = GameState.WAITING;
        currentArena = null;
        countdown = 0;
        gracePeriod = 0;
        gameTime = 0;
    }

    private void setupWorldBorder() {
        if (currentArena.getCenter() == null) return;

        WorldBorder border = currentArena.getWorld().getWorldBorder();
        border.setCenter(currentArena.getCenter());
        border.setSize(currentArena.getBorderSize() * 2);
    }

    private void shrinkWorldBorder() {
        WorldBorder border = currentArena.getWorld().getWorldBorder();
        int finalSize = plugin.getConfig().getInt("game.border-final-size", 50);
        border.setSize(finalSize * 2, 300); // 5 minutes

        String message = plugin.getMessageRaw("border-shrinking")
                .replace("{size}", String.valueOf(finalSize));
        broadcastToPlayers(message);
        playersPlaySound(Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 0.5f);
    }

    private void fillChests() {
        // Implementation for chest filling with loot
        // This would be expanded with proper loot tables
    }

    private void giveStarterKit(Player player) {
        player.getInventory().addItem(new org.bukkit.inventory.ItemStack(Material.STONE_SWORD));
        player.getInventory().addItem(new org.bukkit.inventory.ItemStack(Material.BREAD, 5));
        player.getInventory().addItem(new org.bukkit.inventory.ItemStack(Material.ENDER_PEARL, 2));
    }

    private void updateScoreboard(Player player) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        Scoreboard board = manager.getNewScoreboard();
        Objective objective = board.registerNewObjective("endergames", Criteria.DUMMY,
                plugin.colorize(plugin.getConfig().getString("scoreboard.title", "&5&lENDER GAMES")));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        GamePlayer gamePlayer = players.get(player.getUniqueId());
        long alive = players.values().stream().filter(GamePlayer::isAlive).count();

        List<String> lines = plugin.getConfig().getStringList("scoreboard.lines");
        int score = lines.size();

        for (String line : lines) {
            line = plugin.colorize(line)
                    .replace("{alive}", String.valueOf(alive))
                    .replace("{total}", String.valueOf(players.size()))
                    .replace("{state}", state.getDisplayName())
                    .replace("{kills}", String.valueOf(gamePlayer != null ? gamePlayer.getKills() : 0))
                    .replace("{time}", formatTime(gameTime));

            objective.getScore(line).setScore(score--);
        }

        player.setScoreboard(board);
    }

    private void updateAllScoreboards() {
        for (UUID uuid : players.keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                updateScoreboard(player);
            }
        }
    }

    private void removeScoreboard(Player player) {
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }

    private void broadcastToPlayers(String message) {
        for (UUID uuid : players.keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.sendMessage(plugin.colorize(message));
            }
        }
    }

    private void playersPlaySound(Sound sound, float volume, float pitch) {
        for (UUID uuid : players.keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.playSound(player.getLocation(), sound, volume, pitch);
            }
        }
    }

    public void shutdown() {
        if (state != GameState.WAITING) {
            resetGame();
        }
    }

    public GameState getState() {
        return state;
    }

    public Map<UUID, GamePlayer> getPlayers() {
        return players;
    }

    public GamePlayer getGamePlayer(UUID uuid) {
        return players.get(uuid);
    }

    public boolean isInGame(UUID uuid) {
        return players.containsKey(uuid);
    }

    public boolean isSpectator(UUID uuid) {
        return spectators.contains(uuid);
    }

    public Arena getCurrentArena() {
        return currentArena;
    }
}
