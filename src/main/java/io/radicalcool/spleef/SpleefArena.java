package io.radicalcool.spleef;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

public final class SpleefArena {

    private static final int DEFAULT_MAX_PLAYERS = 10;
    private static final int DEFAULT_SIDE_LENGTH = 12;
    private static final int DEFAULT_LEVEL_COUNT = 6;
    private static final int SIDE_LENGTH = 12;

    private final String worldName;
    private final int minX;
    private final int maxX;
    private final int minZ;
    private final int maxZ;
    private final int topFloorY;
    private final int sideLength;
    private final int levelCount;
    private final int maxPlayers;

    public SpleefArena(String worldName, int minX, int maxX, int minZ, int maxZ, int topFloorY) {
        this(worldName, minX, maxX, minZ, maxZ, topFloorY, DEFAULT_SIDE_LENGTH, DEFAULT_LEVEL_COUNT, DEFAULT_MAX_PLAYERS);
    }

    public SpleefArena(String worldName, int minX, int maxX, int minZ, int maxZ, int topFloorY, int maxPlayers) {
        this(worldName, minX, maxX, minZ, maxZ, topFloorY, DEFAULT_SIDE_LENGTH, DEFAULT_LEVEL_COUNT, maxPlayers);
    }

    public SpleefArena(String worldName, int minX, int maxX, int minZ, int maxZ, int topFloorY, int sideLength, int levelCount, int maxPlayers) {
        this.worldName = worldName;
        this.minX = minX;
        this.maxX = maxX;
        this.minZ = minZ;
        this.maxZ = maxZ;
        this.topFloorY = topFloorY;
        this.sideLength = sideLength;
        this.levelCount = levelCount;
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

    public int getSideLength() {
        return sideLength;
    }

    public int getLevelCount() {
        return levelCount;
    }

    public int getSpawnLayerY() {
        return topFloorY + 1;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public int getBottomFloorY() {
        return topFloorY - (levelCount - 1);
    }

    public boolean contains(Location location) {
        if (location.getWorld() == null || !worldName.equals(location.getWorld().getName())) {
            return false;
        }

        int blockX = location.getBlockX();
        int blockY = location.getBlockY();
        int blockZ = location.getBlockZ();
        return blockX >= minX && blockX <= maxX && blockZ >= minZ && blockZ <= maxZ && blockY >= getBottomFloorY() && blockY <= getSpawnLayerY();
    }

    public void build(World world) {
        buildGame(world);
        buildLobbyRoom(world);
    }

    public void buildGame(World world) {
        int lavaY = getBottomFloorY() - 1;

        for (int level = 0; level < levelCount; level++) {
            int y = topFloorY - level;
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    world.getBlockAt(x, y, z).setType(Material.SNOW_BLOCK, false);
                    if (level == levelCount - 1) {
                        world.getBlockAt(x, lavaY, z).setType(Material.LAVA, false);
                    }
                }
            }
        }
    }

    public void buildLobbyRoom(World world) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                world.getBlockAt(x, getSpawnLayerY(), z).setType(Material.GLASS, false);
                world.getBlockAt(x, getSpawnLayerY() + 5, z).setType(Material.SMOOTH_QUARTZ, false);
            }
        }

        for (int y = getSpawnLayerY() + 1; y <= getSpawnLayerY() + 4; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    boolean edge = x == minX || x == maxX || z == minZ || z == maxZ;
                    if (edge) {
                        world.getBlockAt(x, y, z).setType(y % 2 == 0 ? Material.POLISHED_ANDESITE : Material.DARK_OAK_PLANKS, false);
                    } else {
                        world.getBlockAt(x, y, z).setType(Material.AIR, false);
                    }
                }
            }
        }

        for (int x = minX; x <= maxX; x++) {
            world.getBlockAt(x, getSpawnLayerY() + 5, minZ).setType(Material.SMOOTH_QUARTZ, false);
            world.getBlockAt(x, getSpawnLayerY() + 5, maxZ).setType(Material.SMOOTH_QUARTZ, false);
        }

        for (int z = minZ; z <= maxZ; z++) {
            world.getBlockAt(minX, getSpawnLayerY() + 5, z).setType(Material.SMOOTH_QUARTZ, false);
            world.getBlockAt(maxX, getSpawnLayerY() + 5, z).setType(Material.SMOOTH_QUARTZ, false);
        }

        for (int x = minX; x <= maxX; x += sideLength - 1) {
            for (int z = minZ; z <= maxZ; z += sideLength - 1) {
                for (int y = getSpawnLayerY() + 1; y <= getSpawnLayerY() + 5; y++) {
                    world.getBlockAt(x, y, z).setType(Material.QUARTZ_PILLAR, false);
                }
            }
        }
    }

    public void clearLobbyWalls(World world) {
        for (int y = getSpawnLayerY() + 1; y <= getSpawnLayerY() + 4; y++) {
            for (int x = minX; x <= maxX; x++) {
                world.getBlockAt(x, y, minZ).setType(Material.AIR, false);
                world.getBlockAt(x, y, maxZ).setType(Material.AIR, false);
            }

            for (int z = minZ; z <= maxZ; z++) {
                world.getBlockAt(minX, y, z).setType(Material.AIR, false);
                world.getBlockAt(maxX, y, z).setType(Material.AIR, false);
            }
        }
    }

    public void clearSpawnLayer(World world) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                world.getBlockAt(x, getSpawnLayerY(), z).setType(Material.AIR, false);
            }
        }
    }

    public Location getSpawnLocation(World world, int slotIndex) {
        int columns = Math.max(1, Math.min(5, sideLength));
        int xOffset = 1 + (slotIndex % columns) * 2;
        int zOffset = 1 + (slotIndex / columns) * 2;
        return new Location(world, minX + xOffset + 0.5, getSpawnLayerY(), minZ + zOffset + 0.5);
    }

    public static SpleefArena fromCorners(String worldName, Location firstCorner, Location secondCorner, int sideLength, int levelCount, int maxPlayers) {
        int minX = Math.min(firstCorner.getBlockX(), secondCorner.getBlockX());
        int minZ = Math.min(firstCorner.getBlockZ(), secondCorner.getBlockZ());
        int maxX = minX + sideLength - 1;
        int maxZ = minZ + sideLength - 1;
        int topFloorY = Math.max(firstCorner.getBlockY(), secondCorner.getBlockY());
        return new SpleefArena(worldName, minX, maxX, minZ, maxZ, topFloorY, sideLength, levelCount, maxPlayers);
    }
}