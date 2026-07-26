package io.radicalcool.spleef;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class SpleefPlugin extends JavaPlugin {

    private final Map<UUID, Location> cornerOneSelections = new HashMap<>();
    private final Map<UUID, Location> cornerTwoSelections = new HashMap<>();
    private final Map<UUID, Integer> playerSlots = new HashMap<>();
    private final Set<UUID> joinedPlayers = new HashSet<>();
    private final Set<UUID> activePlayers = new HashSet<>();
    private final Set<UUID> playersInLobby = new HashSet<>();
    private SpleefArena arena;
    private Location arenaCornerOne;
    private Location arenaCornerTwo;
    private UUID hostId;
    private int pendingSideLength = 12;
    private int pendingLevelCount = 6;
    private boolean gameStarted;

    @Override
    public void onEnable() {
        loadArenaFromConfig();

        PluginManager pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new SpleefListener(this), this);
        getLogger().info("Spleef plugin enabled for MC.Radical.Cool.");
    }

    @Override
    public void onDisable() {
        getLogger().info("Spleef plugin disabled.");
    }

    public SpleefArena getArena() {
        return arena;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public boolean isJoined(UUID playerId) {
        return joinedPlayers.contains(playerId);
    }

    public boolean isActivePlayer(UUID playerId) {
        return activePlayers.contains(playerId);
    }

    public boolean isInLobby(UUID playerId) {
        return playersInLobby.contains(playerId);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("spleef")) {
            return false;
        }

        if (args.length == 0) {
            sender.sendMessage("Use /spleef pos1, /spleef pos2, /spleef join, /spleef leave, /spleef size, /spleef levels, /spleef start, or /spleef arena info.");
            return true;
        }

        String subcommand = args[0].toLowerCase();
        if (subcommand.equals("arena")) {
            return handleArenaCommand(sender, args);
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command must be run by a player.");
            return true;
        }

        if (subcommand.equals("pos1")) {
            cornerOneSelections.put(player.getUniqueId(), player.getLocation().getBlock().getLocation());
            player.sendMessage("Set arena corner 1.");
            return true;
        }

        if (subcommand.equals("pos2")) {
            cornerTwoSelections.put(player.getUniqueId(), player.getLocation().getBlock().getLocation());
            player.sendMessage("Set arena corner 2.");
            return true;
        }

        if (subcommand.equals("join")) {
            return handleJoin(player);
        }

        if (subcommand.equals("leave")) {
            return handleLeave(player);
        }

        if (subcommand.equals("size")) {
            return handleSize(player, args);
        }

        if (subcommand.equals("levels")) {
            return handleLevels(player, args);
        }

        if (subcommand.equals("start")) {
            return handleStart(player);
        }

        sender.sendMessage("Unknown spleef command.");
        return true;
    }

    private boolean handleArenaCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("Use /spleef arena create or /spleef arena info.");
            return true;
        }

        String action = args[1].toLowerCase();
        if (action.equals("info")) {
            if (arena == null) {
                sender.sendMessage("No arena is set.");
            } else {
                sender.sendMessage("Lobby/arena is in world " + arena.getWorldName() + ", size " + arena.getSideLength() + "x" + arena.getSideLength() + ", levels " + arena.getLevelCount() + ", max players " + arena.getMaxPlayers() + ".");
            }
            return true;
        }

        if (!action.equals("create")) {
            sender.sendMessage("Use /spleef arena create or /spleef arena info.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command must be run by a player.");
            return true;
        }

        Location firstCorner = cornerOneSelections.get(player.getUniqueId());
        Location secondCorner = cornerTwoSelections.get(player.getUniqueId());
        if (firstCorner == null || secondCorner == null) {
            player.sendMessage("Set both corners first with /spleef pos1 and /spleef pos2.");
            return true;
        }

        if (!firstCorner.getWorld().equals(secondCorner.getWorld())) {
            player.sendMessage("Both arena corners must be in the same world.");
            return true;
        }

        hostId = player.getUniqueId();
        arenaCornerOne = firstCorner;
        arenaCornerTwo = secondCorner;
        arena = SpleefArena.fromCorners(firstCorner.getWorld().getName(), firstCorner, secondCorner, pendingSideLength, pendingLevelCount, 10);
        arena.buildLobbyRoom(firstCorner.getWorld());
        playerSlots.clear();
        joinedPlayers.clear();
        activePlayers.clear();
        playersInLobby.clear();
        gameStarted = false;
        saveArenaToConfig(arena);
        player.sendMessage("Spleef lobby created. Use /spleef join, /spleef size, /spleef levels, then /spleef start.");
        return true;
    }

    private boolean handleJoin(Player player) {
        if (arena == null) {
            player.sendMessage("No arena is set.");
            return true;
        }

        if (gameStarted) {
            player.sendMessage("The game has already started.");
            return true;
        }

        if (!joinedPlayers.contains(player.getUniqueId()) && playerSlots.size() >= arena.getMaxPlayers()) {
            player.sendMessage("The arena is full.");
            return true;
        }

        int slot = playerSlots.computeIfAbsent(player.getUniqueId(), ignored -> findNextOpenSlot());
        joinedPlayers.add(player.getUniqueId());
        playersInLobby.add(player.getUniqueId());

        World world = getServer().getWorld(arena.getWorldName());
        if (world == null) {
            player.sendMessage("The arena world is not loaded.");
            return true;
        }

        arena.buildLobbyRoom(world);

        player.teleport(arena.getSpawnLocation(world, slot));
        player.sendMessage("Joined the Spleef lobby in slot " + (slot + 1) + ".");
        return true;
    }

    private boolean handleLeave(Player player) {
        UUID playerId = player.getUniqueId();
        joinedPlayers.remove(playerId);
        activePlayers.remove(playerId);
        playersInLobby.remove(playerId);
        playerSlots.remove(playerId);

        World world = player.getWorld();
        player.teleport(world.getSpawnLocation());
        player.sendMessage("You left the Spleef gamemode.");
        return true;
    }

    private boolean handleSize(Player player, String[] args) {
        if (!isHost(player)) {
            player.sendMessage("Only the host can change lobby settings.");
            return true;
        }

        if (args.length < 2) {
            player.sendMessage("Use /spleef size <number>.");
            return true;
        }

        int size = parsePositiveInt(args[1], -1);
        if (size < 6 || size > 32) {
            player.sendMessage("Size must be between 6 and 32.");
            return true;
        }

        pendingSideLength = size;
        rebuildLobbyRoom();
        player.sendMessage("Spleef size set to " + size + "x" + size + ".");
        return true;
    }

    private boolean handleLevels(Player player, String[] args) {
        if (!isHost(player)) {
            player.sendMessage("Only the host can change lobby settings.");
            return true;
        }

        if (args.length < 2) {
            player.sendMessage("Use /spleef levels <number>.");
            return true;
        }

        int levels = parsePositiveInt(args[1], -1);
        if (levels < 1 || levels > 20) {
            player.sendMessage("Levels must be between 1 and 20.");
            return true;
        }

        pendingLevelCount = levels;
        rebuildLobbyRoom();
        player.sendMessage("Spleef levels set to " + levels + ".");
        return true;
    }

    private boolean handleStart(Player player) {
        if (arena == null) {
            player.sendMessage("No arena is set.");
            return true;
        }

        if (!isHost(player)) {
            player.sendMessage("Only the host can start the game.");
            return true;
        }

        if (joinedPlayers.isEmpty()) {
            player.sendMessage("No players have joined the arena.");
            return true;
        }

        World world = getServer().getWorld(arena.getWorldName());
        if (world == null) {
            player.sendMessage("The arena world is not loaded.");
            return true;
        }

        arena = new SpleefArena(
                arena.getWorldName(),
                arena.getMinX(),
                arena.getMaxX(),
                arena.getMinZ(),
                arena.getMaxZ(),
                arena.getTopFloorY(),
                pendingSideLength,
                pendingLevelCount,
                arena.getMaxPlayers()
        );

        arena.buildGame(world);
        arena.clearLobbyWalls(world);
        gameStarted = true;
        activePlayers.clear();
        activePlayers.addAll(joinedPlayers);
        arena.clearSpawnLayer(world);

        for (Map.Entry<UUID, Integer> entry : playerSlots.entrySet()) {
            Player player = getServer().getPlayer(entry.getKey());
            if (player != null && player.isOnline()) {
                player.teleport(arena.getSpawnLocation(world, entry.getValue()));
                player.sendMessage("The game has started. Fall to the first level!");
            }
        }

        player.sendMessage("Spleef started.");
        return true;
    }

    private boolean isHost(Player player) {
        return hostId != null && hostId.equals(player.getUniqueId());
    }

    private int parsePositiveInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private void rebuildLobbyRoom() {
        if (arenaCornerOne == null || arenaCornerTwo == null) {
            return;
        }

        World world = getServer().getWorld(arenaCornerOne.getWorld().getName());
        if (world == null) {
            return;
        }

        arena = SpleefArena.fromCorners(world.getName(), arenaCornerOne, arenaCornerTwo, pendingSideLength, pendingLevelCount, arena == null ? 10 : arena.getMaxPlayers());
        arena.buildLobbyRoom(world);
        saveArenaToConfig(arena);
    }

    private int findNextOpenSlot() {
        int maxPlayers = arena.getMaxPlayers();
        for (int slot = 0; slot < maxPlayers; slot++) {
            if (!playerSlots.containsValue(slot)) {
                return slot;
            }
        }

        return maxPlayers - 1;
    }

    private void loadArenaFromConfig() {
        ConfigurationSection section = getConfig().getConfigurationSection("arena");
        if (section == null) {
            return;
        }

        World world = getServer().getWorld(section.getString("world", ""));
        if (world == null) {
            getLogger().warning("Configured Spleef arena world is not loaded.");
            return;
        }

        pendingSideLength = section.getInt("sideLength", 12);
        pendingLevelCount = section.getInt("levelCount", 6);
        arena = new SpleefArena(
                world.getName(),
                section.getInt("minX"),
                section.getInt("maxX"),
                section.getInt("minZ"),
                section.getInt("maxZ"),
                section.getInt("topFloorY"),
                pendingSideLength,
                pendingLevelCount,
                section.getInt("maxPlayers", 10)
        );
            arenaCornerOne = new Location(world, arena.getMinX(), arena.getTopFloorY(), arena.getMinZ());
            arenaCornerTwo = new Location(world, arena.getMaxX(), arena.getTopFloorY(), arena.getMaxZ());
        String hostValue = section.getString("hostId", "");
        if (!hostValue.isEmpty()) {
            hostId = UUID.fromString(hostValue);
        }

        arena.buildLobbyRoom(world);
    }

    private void saveArenaToConfig(SpleefArena arena) {
        getConfig().set("arena.world", arena.getWorldName());
        getConfig().set("arena.minX", arena.getMinX());
        getConfig().set("arena.maxX", arena.getMaxX());
        getConfig().set("arena.minZ", arena.getMinZ());
        getConfig().set("arena.maxZ", arena.getMaxZ());
        getConfig().set("arena.topFloorY", arena.getTopFloorY());
        getConfig().set("arena.sideLength", arena.getSideLength());
        getConfig().set("arena.levelCount", arena.getLevelCount());
        getConfig().set("arena.maxPlayers", arena.getMaxPlayers());
        if (hostId != null) {
            getConfig().set("arena.hostId", hostId.toString());
        }
        saveConfig();
    }
}