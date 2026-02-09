package com.softwaremongers.hogmansCurse.meter;

import com.softwaremongers.hogmansCurse.HogmansCursePlugin;
import com.softwaremongers.hogmansCurse.config.HogmansCurseConfig;
import com.softwaremongers.hogmansCurse.madness.HogmansCurseManager;
import static com.softwaremongers.hogmansCurse.util.ItemUtils.isCurseMeter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;



public class CurseMeterManager {

    private final JavaPlugin plugin;
    private final HogmansCurseManager madnessManager;

    // Cached config values
    private final long updateIntervalTicks = 10L;
    private final HogmansCurseConfig config;

    public CurseMeterManager(JavaPlugin plugin, HogmansCurseManager curseManager, HogmansCurseConfig config) {
        this.plugin = plugin;
        this.madnessManager = curseManager;
        this.config = config;
    }

    /** Starts the repeating meter update task */
    public void start() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    updatePlayerMeter(player);
                }
            }
        }.runTaskTimer(plugin, 0L, updateIntervalTicks);
    }

    /** Updates a single player's compass */
    private void updatePlayerMeter(Player player) {
        // Loop through main inventory
        for (ItemStack item : player.getInventory().getContents()) {
            if (isCurseMeter(item)) {
                updateCompass(item, player);
            }
        }

        // Check offhand as well
        ItemStack offhand = player.getInventory().getItemInOffHand();
        if (isCurseMeter(offhand)) {
            updateCompass(offhand, player);
            player.getInventory().setItemInOffHand(offhand);
        }
    }

    private void updateCompass(ItemStack item, Player player) {
        if (item == null || item.getType() != Material.COMPASS) return;

        long madness = madnessManager.getMadness(player);
        Location target = computeTargetLocation(player, madness);

        CompassMeta meta = (CompassMeta) item.getItemMeta();
        if (meta == null) return;

        meta.setLodestone(target);
        meta.setLodestoneTracked(false);

        item.setItemMeta(meta);

        // Must set back into inventory to force client update
        int slot = player.getInventory().first(item);
        if (slot != -1) {
            player.getInventory().setItem(slot, item);
        }
    }


    /** Converts madness → angle → lodestone position */
    private Location computeTargetLocation(Player player, long madness) {
        double clamped = Math.max(0, Math.min(madness, config.curseThreshold));
        double progress = clamped / (double) config.curseThreshold;

        // Base angle: left (-90°) → right (+90°)
        double offsetDegrees = -90.0 + (progress * 180.0);

        // Player yaw in degrees
        float yaw = player.getLocation().getYaw();

        // Convert to world angle
        double worldDegrees = yaw + offsetDegrees;
        double radians = Math.toRadians(worldDegrees);

        Location base = player.getLocation();

        double x = base.getX() - Math.sin(radians) * config.radius;
        double z = base.getZ() + Math.cos(radians) * config.radius;

        return new Location(base.getWorld(), x, base.getY(), z);
    }

}
