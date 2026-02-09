package com.softwaremongers.hogmansCurse.madness;

import com.softwaremongers.hogmansCurse.config.HogmansCurseConfig;
import com.softwaremongers.hogmansCurse.curse.HogmansCurse;
import com.softwaremongers.hogmansCurse.data.HogmansCurseStorage;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class HogmansCurseManager {

    private final JavaPlugin plugin;
    private final HogmansCurse curse;
    private final HogmansCurseStorage storage;
    private final HogmansCurseConfig config;

    private long debugTickCounter = 0;

    public HogmansCurseManager(
            JavaPlugin plugin,
            HogmansCurse curse,
            HogmansCurseStorage storage,
            HogmansCurseConfig config
    ) {
        this.plugin = plugin;
        this.curse = curse;
        this.storage = storage;
        this.config = config;
    }

    /** Called by scheduled task */
    public void tick() {
        debugTickCounter++;

        boolean sendDebug = config.debugEnabled && debugTickCounter % 5 == 0;

        for (Player player : Bukkit.getOnlinePlayers()) {

            long madness;
            madness = storage.getMadness(player);

            // ---- Natural increase from pigs ----
            long delta = calculateMadnessDelta(player, config.radius);
            madness += delta * config.increasePerPig;

            // ---- Natural decay ----
            madness -= config.decayPerTick;
            //check if curse may be lifted
            if(storage.isCursed(player)) {
                if( madness < config.curseThreshold / 2){
                    curse.remove(player);
                }
            }

            if (madness < 0) {
                madness = 0;
            }

            // ---- Persist immediately ----
            storage.setMadness(player, madness);

            // ---- Curse activation ----
            if (madness >= config.curseThreshold && !storage.isCursed(player)) {
                curse.apply(player);
                player.playSound(
                        player.getLocation(),
                        Sound.AMBIENT_CAVE,
                        1.0f,
                        1.0f
                );
            }

            // ---- Debug ----
            if (sendDebug) {
                player.sendMessage("§6[Hog Madness] §f" + madness);
            }
        }
    }

    /** Used by pig punch listener */
    public void addMadness(Player player, long amount) {
        long madness = storage.getMadness(player);
        madness += amount;

        storage.setMadness(player, madness);

        if (madness >= config.curseThreshold && !curse.isCursed(player)) {
            curse.apply(player);
            player.playSound(
                    player.getLocation(),
                    Sound.AMBIENT_CAVE,
                    1.0f,
                    1.0f
            );
        }
    }

    public long getMadness(Player player) {
        return storage.getMadness(player);
    }

    public boolean isCursed(Player player) {return storage.isCursed(player);}

    public long getPunchIncrease() {
        return config.punchIncrease;
    }

    private int countNearbyPigs(Player player, int radius) {
        int count = 0;

        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (entity.getType() == EntityType.PIG) {
                count++;
            }
        }
        return count;
    }

    private long calculateMadnessDelta(Player player, int radius) {
        long delta = 0;

        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (entity.getType() != EntityType.PIG) continue;

            Pig pig = (Pig) entity;

            // Check if Great Hog
            if (isGreatHog(pig)) {
                double scale = pig.getAttribute(Attribute.SCALE) != null
                        ? pig.getAttribute(Attribute.SCALE).getBaseValue()
                        : 1.0;

                long reduction = Math.round(10 * scale);
                delta -= reduction;
            } else {
                delta += 1;
            }
        }

        return Math.max(0, delta);
    }

    private boolean isGreatHog(Pig pig) {
        return pig.getPersistentDataContainer().has(
                new NamespacedKey(plugin, "great_hog"),
                PersistentDataType.BYTE
        );
    }

}
