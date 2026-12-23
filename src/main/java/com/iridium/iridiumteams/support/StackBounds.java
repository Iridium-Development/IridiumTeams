package com.iridium.iridiumteams.support;

import org.bukkit.Location;

import java.util.Objects;

final class StackBounds {

    private StackBounds() {
    }

    static boolean contains(Location pos1, Location pos2, Location location) {
        return Objects.equals(pos1.getWorld(), location.getWorld())
                && location.getBlockX() >= pos1.getBlockX() && location.getBlockX() <= pos2.getBlockX()
                && location.getBlockZ() >= pos1.getBlockZ() && location.getBlockZ() <= pos2.getBlockZ();
    }
}
