package io.radicalcool.spleef;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

public final class SpleefArena {

    private static final int LEVEL_COUNT = 6;
    private static final int DEFAULT_MAX_PLAYERS = 10;
    private static final int SIDE_LENGTH = 12;

    private final String worldName;
    private final int minX;
    private final int maxX;
    private final int minZ;
    private final int maxZ;
    private final int topFloorY;
    private final int maxPlayers;

    public SpleefArena(String worldName, int minX, int maxX, int minZ, int maxZ, int topFloorY) {
        this(worldName, minX, maxX, minZ, maxZ, topFloorY, DEFAULT_MAX_PLAYERS);
    }

    public SpleefArena(String worldName, int minX, int maxX, int minZ, int maxZ, int topFloorY, int maxPlayers) {
        this.worldName = worldName;
        this.minX = minX;
        this.maxX = maxX;
        this.minZ = minZ;
        this.maxZ = maxZ;
        this.topFloorY = topFloorY;
        this.maxPlayers = maxPlayers;
    }

    public String getWorldName() {
        return worldName;
    }

    public int getMinX() {
        return minX;
    }

    public int getMaxX() {
        return maxX;
    }

    public int getMinZ() {
        return minZ;
    }

    public int getMaxZ() {
        return maxZ;
    }

    public int getTopFloorY() {
        return topFloorY;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public int getBottomFloorY() {
        return topFloorY - (LEVEL_COUNT - 1);
    }

    public boolean contains(Location location) {
        if (location.getWorld() == null || !worldName.equals(location.getWorld().getName())) {
            return false;
        }

        int blockX = location.getBlockX();
        int blockY = location.getBlockY();
        int blockZ = location.getBlockZ();
        return blockX >= minX && blockX <= maxX && blockZ >= minZ && blockZ <= maxZ && blockY >= getBottomFloorY() && blockY <= topFloorY;
    }

    public void build(World world) {
        int lavaY = getBottomFloorY() - 1;

        for (int level = 0; level < LEVEL_COUNT; level++) {
            int y = topFloorY - level;
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    world.getBlockAt(x, y, z).setType(Material.SNOW_BLOCK, false);
                    if (level == LEVEL_COUNT - 1) {
                        world.getBlockAt(x, lavaY, z).setType(Material.LAVA, false);
                    }
                }
            }
        }
    }

    public static SpleefArena fromCorners(String worldName, Location firstCorner, Location secondCorner) {
        int minX = Math.min(firstCorner.getBlockX(), secondCorner.getBlockX());
        int minZ = Math.min(firstCorner.getBlockZ(), secondCorner.getBlockZ());
        int maxX = minX + SIDE_LENGTH - 1;
        int maxZ = minZ + SIDE_LENGTH - 1;
        int topFloorY = Math.max(firstCorner.getBlockY(), secondCorner.getBlockY());
        return new SpleefArena(worldName, minX, maxX, minZ, maxZ, topFloorY, DEFAULT_MAX_PLAYERS);
    }
}