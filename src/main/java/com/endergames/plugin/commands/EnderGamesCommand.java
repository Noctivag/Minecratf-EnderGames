package com.endergames.plugin.commands;

import com.endergames.plugin.EnderGames;
import com.endergames.plugin.arena.Arena;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EnderGamesCommand implements CommandExecutor, TabCompleter {
    private final EnderGames plugin;

    public EnderGamesCommand(EnderGames plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "join":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(plugin.colorize("&cOnly players can use this command!"));
                    return true;
                }
                plugin.getGameManager().joinGame((Player) sender);
                break;

            case "leave":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(plugin.colorize("&cOnly players can use this command!"));
                    return true;
                }
                plugin.getGameManager().leaveGame((Player) sender);
                break;

            case "arena":
                if (!sender.hasPermission("endergames.admin")) {
                    sender.sendMessage(plugin.colorize("&cYou don't have permission!"));
                    return true;
                }
                handleArenaCommand(sender, args);
                break;

            case "setup":
                if (!sender.hasPermission("endergames.setup")) {
                    sender.sendMessage(plugin.colorize("&cYou don't have permission!"));
                    return true;
                }
                if (!(sender instanceof Player)) {
                    sender.sendMessage(plugin.colorize("&cOnly players can use this command!"));
                    return true;
                }
                handleSetupCommand((Player) sender, args);
                break;

            case "reload":
                if (!sender.hasPermission("endergames.admin")) {
                    sender.sendMessage(plugin.colorize("&cYou don't have permission!"));
                    return true;
                }
                plugin.reloadConfig();
                plugin.getArenaManager().loadArenas();
                sender.sendMessage(plugin.colorize("&aConfiguration reloaded!"));
                break;

            case "list":
                listArenas(sender);
                break;

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void handleArenaCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.colorize("&cUsage: /eg arena <create|delete|enable|disable> <name>"));
            return;
        }

        String action = args[1].toLowerCase();
        if (args.length < 3) {
            sender.sendMessage(plugin.colorize("&cPlease specify an arena name!"));
            return;
        }

        String arenaName = args[2];

        switch (action) {
            case "create":
                plugin.getArenaManager().createArena(arenaName);
                sender.sendMessage(plugin.colorize("&aArena '" + arenaName + "' created!"));
                break;

            case "delete":
                plugin.getArenaManager().deleteArena(arenaName);
                sender.sendMessage(plugin.colorize("&cArena '" + arenaName + "' deleted!"));
                break;

            case "enable":
                Arena enableArena = plugin.getArenaManager().getArena(arenaName);
                if (enableArena != null) {
                    if (!enableArena.isSetup()) {
                        sender.sendMessage(plugin.colorize("&cArena is not fully setup! Use /eg setup"));
                        return;
                    }
                    enableArena.setEnabled(true);
                    plugin.getArenaManager().saveArenas();
                    sender.sendMessage(plugin.colorize("&aArena '" + arenaName + "' enabled!"));
                } else {
                    sender.sendMessage(plugin.colorize("&cArena not found!"));
                }
                break;

            case "disable":
                Arena disableArena = plugin.getArenaManager().getArena(arenaName);
                if (disableArena != null) {
                    disableArena.setEnabled(false);
                    plugin.getArenaManager().saveArenas();
                    sender.sendMessage(plugin.colorize("&cArena '" + arenaName + "' disabled!"));
                } else {
                    sender.sendMessage(plugin.colorize("&cArena not found!"));
                }
                break;

            default:
                sender.sendMessage(plugin.colorize("&cInvalid action! Use: create, delete, enable, disable"));
                break;
        }
    }

    private void handleSetupCommand(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(plugin.colorize("&cUsage: /eg setup <arena> <setlobby|addspawn|setcenter|addbounds>"));
            return;
        }

        String arenaName = args[1];
        Arena arena = plugin.getArenaManager().getArena(arenaName);

        if (arena == null) {
            player.sendMessage(plugin.colorize("&cArena not found!"));
            return;
        }

        String action = args[2].toLowerCase();

        switch (action) {
            case "setlobby":
                arena.setLobby(player.getLocation());
                plugin.getArenaManager().saveArenas();
                player.sendMessage(plugin.colorize("&aLobby set for arena '" + arenaName + "'!"));
                break;

            case "addspawn":
                arena.addSpawnPoint(player.getLocation());
                plugin.getArenaManager().saveArenas();
                player.sendMessage(plugin.colorize("&aSpawn point added! Total: " + arena.getSpawnPoints().size()));
                break;

            case "clearspawns":
                arena.clearSpawnPoints();
                plugin.getArenaManager().saveArenas();
                player.sendMessage(plugin.colorize("&aAll spawn points cleared!"));
                break;

            case "setcenter":
                arena.setCenter(player.getLocation());
                plugin.getArenaManager().saveArenas();
                player.sendMessage(plugin.colorize("&aCenter set for arena '" + arenaName + "'!"));
                break;

            case "addbounds":
                if (args.length < 7) {
                    player.sendMessage(plugin.colorize("&cUsage: /eg setup <arena> addbounds <minX> <maxX> <minZ> <maxZ>"));
                    return;
                }
                try {
                    int minX = Integer.parseInt(args[3]);
                    int maxX = Integer.parseInt(args[4]);
                    int minZ = Integer.parseInt(args[5]);
                    int maxZ = Integer.parseInt(args[6]);
                    arena.setBounds(minX, maxX, minZ, maxZ);
                    plugin.getArenaManager().saveArenas();
                    player.sendMessage(plugin.colorize("&aBounds set for arena '" + arenaName + "'!"));
                } catch (NumberFormatException e) {
                    player.sendMessage(plugin.colorize("&cInvalid numbers!"));
                }
                break;

            case "addchest":
                arena.addChestLocation(player.getLocation());
                plugin.getArenaManager().saveArenas();
                player.sendMessage(plugin.colorize("&aChest location added! Total: " + arena.getChestLocations().size()));
                break;

            default:
                player.sendMessage(plugin.colorize("&cInvalid setup action!"));
                break;
        }
    }

    private void listArenas(CommandSender sender) {
        sender.sendMessage(plugin.colorize("&5&l=== EnderGames Arenas ==="));
        for (Arena arena : plugin.getArenaManager().getArenas().values()) {
            String status = arena.isEnabled() ? "&a✓" : "&c✗";
            String setup = arena.isSetup() ? "&aSetup" : "&cIncomplete";
            sender.sendMessage(plugin.colorize(status + " &d" + arena.getName() + " &7- " + setup));
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(plugin.colorize("&5&l=== EnderGames Commands ==="));
        sender.sendMessage(plugin.colorize("&d/eg join &7- Join the game"));
        sender.sendMessage(plugin.colorize("&d/eg leave &7- Leave the game"));
        sender.sendMessage(plugin.colorize("&d/eg list &7- List all arenas"));
        if (sender.hasPermission("endergames.admin")) {
            sender.sendMessage(plugin.colorize("&d/eg arena <create|delete|enable|disable> <name>"));
            sender.sendMessage(plugin.colorize("&d/eg setup <arena> <action>"));
            sender.sendMessage(plugin.colorize("&d/eg reload &7- Reload configuration"));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("join", "leave", "list", "arena", "setup", "reload"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("arena")) {
            completions.addAll(Arrays.asList("create", "delete", "enable", "disable"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("setup")) {
            completions.addAll(plugin.getArenaManager().getArenas().keySet());
        } else if (args.length == 3 && args[0].equalsIgnoreCase("setup")) {
            completions.addAll(Arrays.asList("setlobby", "addspawn", "clearspawns", "setcenter", "addbounds", "addchest"));
        }

        return completions;
    }
}
