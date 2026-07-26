package io.radicalcool.spleef;

import java.util.HashSet;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public final class SpleefListener implements Listener {

    private static final int SHAKE_DURATION_TICKS = 8;
    private static final int SHAKE_PERIOD_TICKS = 2;

    private final JavaPlugin plugin;
    private final Set<String> pendingBreaks = new HashSet<>();

    public SpleefListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getTo() == null) {
            return;
        }

        if (event.getFrom().getBlockX() == event.getTo().getBlockX()
                && event.getFrom().getBlockY() == event.getTo().getBlockY()
                && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();
        SpleefArena arena = plugin.getArena();
        if (arena == null || !arena.contains(event.getTo())) {
            return;
        }

        if (!plugin.isActivePlayer(player.getUniqueId())) {
            return;
        }

        if (!player.isOnGround()) {
            return;
        }

        Block floorBlock = event.getTo().clone().subtract(0, 1, 0).getBlock();
        if (!arena.contains(floorBlock.getLocation())) {
            return;
        }

        if (floorBlock.getType() != Material.SNOW_BLOCK) {
            return;
        }

        String blockKey = toKey(floorBlock.getLocation());
        if (!pendingBreaks.add(blockKey)) {
            return;
        }

        Location blockLocation = floorBlock.getLocation();
        floorBlock.getWorld().playSound(blockLocation, Sound.BLOCK_SNOW_BREAK, 1.0f, 1.0f);

        new BukkitRunnable() {
            private int pulseCount;

            @Override
            public void run() {
                if (floorBlock.getType() != Material.SNOW_BLOCK) {
                    pendingBreaks.remove(blockKey);
                    cancel();
                    return;
                }

                if (pulseCount < SHAKE_DURATION_TICKS / SHAKE_PERIOD_TICKS) {
                    floorBlock.getWorld().spawnParticle(
                            Particle.SNOWFLAKE,
                            blockLocation.clone().add(0.5, 0.85, 0.5),
                            12,
                            0.25,
                            0.15,
                            0.25,
                            0.01
                    );
                    pulseCount++;
                    return;
                }

                floorBlock.setType(Material.AIR, false);
                pendingBreaks.remove(blockKey);
                cancel();
            }
        }.runTaskTimer(plugin, 0L, SHAKE_PERIOD_TICKS);
    }

    private static String toKey(Location location) {
        return location.getWorld().getName() + ':' + location.getBlockX() + ':' + location.getBlockY() + ':' + location.getBlockZ();
    }
}