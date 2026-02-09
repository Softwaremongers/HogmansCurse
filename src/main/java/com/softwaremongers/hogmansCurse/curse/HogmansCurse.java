package com.softwaremongers.hogmansCurse.curse;

import com.softwaremongers.hogmansCurse.config.HogmansCurseConfig;
import com.softwaremongers.hogmansCurse.data.HogmansCurseStorage;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class HogmansCurse {

    private final JavaPlugin plugin;
    private final Map<UUID, Long> cursedPlayers = new HashMap<>();
    // New Map to track when the NEXT sound should play for each player
    private final Map<UUID, Long> nextSoundTick = new HashMap<>();
    private final Random random = new Random();

    private final HogmansCurseStorage storage;
    private final HogmansCurseConfig config;

    public HogmansCurse(JavaPlugin plugin, HogmansCurseStorage storage, HogmansCurseConfig config) {
        this.plugin = plugin;
        this.storage = storage;
        this.config = config;

        startHauntingSounds();
    }

    /** Apply the curse */
    public void apply(Player player) {
        //return if player is already cursed.
        if (storage.isCursed(player)) {
            return;
        }

        UUID uuid = player.getUniqueId();
        cursedPlayers.put(uuid, System.currentTimeMillis());
        storage.setCursed(player, true);

        storage.setMadness(player, (storage.getMadness(player) * 2));

        // Schedule the first sound immediately so the logic starts tracking them
        long minMs = config.minOinkTimer;
        long maxMs = config.maxOinkTimer;
        scheduleNext(uuid, System.currentTimeMillis(), minMs, maxMs);

        //player.sendMessage("§5You have been afflicted by Hogman's Curse!");
        plugin.getLogger().info(player.getName() + " is now afflicted by the Hogman's Curse.");
    }

    /** Check if a player is cursed */
    public boolean isCursed(Player player) {
        return storage.isCursed(player);
    }

    /** Remove the curse */
    public void remove(Player player) {
        // --- Persisted curse state ---
        storage.setCursed(player, false);
        UUID uuid = player.getUniqueId();
        // --- In-memory bookkeeping ---
        cursedPlayers.remove(uuid);      // Stop considering this player cursed in memory
        nextSoundTick.remove(uuid);      // Stop scheduling random pig sounds
        // --- Logging ---
        plugin.getLogger().info(player.getName() + " is no longer afflicted by the Hogman's Curse.");
    }


    /** Haunting pig sound task */
    private void startHauntingSounds() {
        // Convert config seconds to milliseconds
        long minMs = config.minOinkTimer;
        long maxMs = config.maxOinkTimer;

        new BukkitRunnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();

                for (Player player : Bukkit.getOnlinePlayers()) {
                    UUID uuid = player.getUniqueId();

                    // ✅ Source of truth: PersistentDataContainer
                    if (!storage.isCursed(player)) {
                        nextSoundTick.remove(uuid); // cleanup if curse lifted
                        continue;
                    }

                    // 1. If no sound scheduled yet, schedule one
                    if (!nextSoundTick.containsKey(uuid)) {
                        scheduleNext(uuid, now, minMs, maxMs);
                        continue;
                    }

                    // 2. If it's time to play the sound
                    if (now >= nextSoundTick.get(uuid)) {
                        float randomPitch = 0.4f + (float) (Math.random() * (1.2 - 0.4));
                        player.playSound(
                                player.getLocation(),
                                Sound.ENTITY_PIG_AMBIENT,
                                0.5f,
                                randomPitch
                        );

                        plugin.getLogger().info(player.getName() + " hears an ominous oink.");

                        // 3. Schedule the next sound
                        scheduleNext(uuid, now, minMs, maxMs);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 20L); // every second
    }


    private void scheduleNext(UUID uuid, long now, long min, long max) {
        // Random delay between min and max milliseconds
        long delay = (long) (random.nextDouble() * (max - min) + min);
        nextSoundTick.put(uuid, now + delay);
    }
}