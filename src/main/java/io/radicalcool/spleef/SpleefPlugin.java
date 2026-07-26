package io.radicalcool.spleef;

import java.util.HashMap;
import java.util.Map;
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
    private SpleefArena arena;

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

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("spleef")) {
            return false;
        }

        if (args.length == 0) {
            sender.sendMessage("Use /spleef pos1, /spleef pos2, /spleef arena create, or /spleef arena info.");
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
                sender.sendMessage("Arena is set in world " + arena.getWorldName() + " from X " + arena.getMinX() + " to " + arena.getMaxX() + ", Z " + arena.getMinZ() + " to " + arena.getMaxZ() + ", top floor Y " + arena.getTopFloorY() + ".");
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

        arena = SpleefArena.fromCorners(firstCorner.getWorld().getName(), firstCorner, secondCorner);
        arena.build(firstCorner.getWorld());
        saveArenaToConfig(arena);
        player.sendMessage("Spleef arena created with 6 snow floors.");
        return true;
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

        arena = new SpleefArena(
                world.getName(),
                section.getInt("minX"),
                section.getInt("maxX"),
                section.getInt("minZ"),
                section.getInt("maxZ"),
                section.getInt("topFloorY")
        );
    }

    private void saveArenaToConfig(SpleefArena arena) {
        getConfig().set("arena.world", arena.getWorldName());
        getConfig().set("arena.minX", arena.getMinX());
        getConfig().set("arena.maxX", arena.getMaxX());
        getConfig().set("arena.minZ", arena.getMinZ());
        getConfig().set("arena.maxZ", arena.getMaxZ());
        getConfig().set("arena.topFloorY", arena.getTopFloorY());
        saveConfig();
    }
}