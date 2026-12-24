package com.iridium.iridiumteams.database;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A location which stays valid while its world is unloaded or replaced by a new world with the same name.
 */
public class NamedWorldLocation extends Location {

    private final String worldName;

    public NamedWorldLocation(@Nullable String worldName, double x, double y, double z, float yaw, float pitch) {
        super(null, x, y, z, yaw, pitch);
        this.worldName = worldName;
    }

    public static @Nullable Location of(@Nullable Location location) {
        if (location == null) return null;
        return new NamedWorldLocation(getWorldName(location), location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
    }

    public static @Nullable String getWorldName(@NotNull Location location) {
        if (location instanceof NamedWorldLocation) return ((NamedWorldLocation) location).worldName;
        return location.getWorld() == null ? null : location.getWorld().getName();
    }

    public static @NotNull String serialize(@NotNull Location location) {
        return getWorldName(location) + "," + location.getX() + "," + location.getY() + "," + location.getZ() + "," + location.getPitch() + "," + location.getYaw();
    }

    public static @NotNull Location deserialize(@NotNull String value) {
        String[] params = value.split(",");
        return new NamedWorldLocation(params[0], Double.parseDouble(params[1]), Double.parseDouble(params[2]), Double.parseDouble(params[3]),
                Float.parseFloat(params[5]), Float.parseFloat(params[4]));
    }

    @Override
    public @Nullable World getWorld() {
        return worldName == null ? null : Bukkit.getWorld(worldName);
    }

    @Override
    public boolean isWorldLoaded() {
        return getWorld() != null;
    }
}
