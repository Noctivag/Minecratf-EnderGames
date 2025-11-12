package com.endergames.plugin.listeners;

import com.endergames.plugin.EnderGames;
import com.endergames.plugin.game.GameState;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

public class ChestInteractListener implements Listener {
    private final EnderGames plugin;
    private final Random random;

    public ChestInteractListener(EnderGames plugin) {
        this.plugin = plugin;
        this.random = new Random();
    }

    @EventHandler
    public void onChestOpen(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.CHEST) {
            return;
        }

        Player player = event.getPlayer();

        if (!plugin.getGameManager().isInGame(player.getUniqueId())) {
            return;
        }

        GameState state = plugin.getGameManager().getState();
        if (state != GameState.ACTIVE && state != GameState.GRACE_PERIOD) {
            event.setCancelled(true);
            return;
        }

        // Supply chest filling logic would go here
        // For now, we'll add basic loot
        if (plugin.getConfig().getBoolean("supply-chests.enabled", true)) {
            Chest chest = (Chest) block.getState();
            fillSupplyChest(chest.getInventory());
        }
    }

    private void fillSupplyChest(Inventory inventory) {
        // Clear existing items
        inventory.clear();

        // Determine tier
        int roll = random.nextInt(100);
        int tier1 = plugin.getConfig().getInt("supply-chests.tier1-percentage", 60);
        int tier2 = plugin.getConfig().getInt("supply-chests.tier2-percentage", 30);

        int tier;
        if (roll < tier1) {
            tier = 1;
        } else if (roll < tier1 + tier2) {
            tier = 2;
        } else {
            tier = 3;
        }

        // Add items based on tier
        switch (tier) {
            case 1: // Basic loot
                addRandomItem(inventory, Material.STONE_SWORD, 1, 1);
                addRandomItem(inventory, Material.BREAD, 3, 8);
                addRandomItem(inventory, Material.LEATHER_CHESTPLATE, 1, 1);
                addRandomItem(inventory, Material.ARROW, 8, 16);
                break;

            case 2: // Medium loot
                addRandomItem(inventory, Material.IRON_SWORD, 1, 1);
                addRandomItem(inventory, Material.COOKED_BEEF, 5, 10);
                addRandomItem(inventory, Material.IRON_CHESTPLATE, 1, 1);
                addRandomItem(inventory, Material.BOW, 1, 1);
                addRandomItem(inventory, Material.ARROW, 16, 32);
                addRandomItem(inventory, Material.ENDER_PEARL, 2, 4);
                break;

            case 3: // Epic loot
                addRandomItem(inventory, Material.DIAMOND_SWORD, 1, 1);
                addRandomItem(inventory, Material.GOLDEN_APPLE, 2, 4);
                addRandomItem(inventory, Material.DIAMOND_CHESTPLATE, 1, 1);
                addRandomItem(inventory, Material.BOW, 1, 1);
                addRandomItem(inventory, Material.ARROW, 32, 64);
                addRandomItem(inventory, Material.ENDER_PEARL, 5, 8);
                addRandomItem(inventory, Material.ENCHANTED_GOLDEN_APPLE, 1, 1);
                break;
        }
    }

    private void addRandomItem(Inventory inventory, Material material, int minAmount, int maxAmount) {
        if (random.nextDouble() < 0.7) { // 70% chance to add item
            int amount = minAmount + random.nextInt(maxAmount - minAmount + 1);
            int slot = random.nextInt(27);
            inventory.setItem(slot, new ItemStack(material, amount));
        }
    }
}
