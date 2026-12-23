package com.iridium.iridiumcore.multiversion;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

/**
 * Replaces the IridiumCore class, which is compiled against a Bukkit version where InventoryView is an interface.
 * MockBukkit also returns null when nothing is open, where a real server returns an inventory that is not a chest.
 */
public class IridiumInventoryDefault extends IridiumInventory {
    @Override
    public Inventory getTopInventory(Player player) {
        Inventory topInventory = player.getOpenInventory().getTopInventory();
        return topInventory != null ? topInventory : Bukkit.createInventory(null, InventoryType.DISPENSER);
    }
}
