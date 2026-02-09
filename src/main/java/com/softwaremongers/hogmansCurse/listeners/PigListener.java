package com.softwaremongers.hogmansCurse.listeners;

import com.softwaremongers.hogmansCurse.HogmansCursePlugin;
import com.softwaremongers.hogmansCurse.config.HogmansCurseConfig;
import com.softwaremongers.hogmansCurse.items.EyeOfHogItem;
import com.softwaremongers.hogmansCurse.items.HogMilkItem;
import com.softwaremongers.hogmansCurse.madness.HogmansCurseManager;
import com.softwaremongers.hogmansCurse.util.RandomScaleUtil;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Random;

public class PigListener implements Listener {

    private final HogmansCurseManager madnessManager;
    private final JavaPlugin plugin;
    private final HogmansCurseConfig config;

    private final Random random = new Random();

    public PigListener(JavaPlugin plugin, HogmansCurseManager madnessManager, HogmansCurseConfig config) {
        this.plugin = plugin;
        this.madnessManager = madnessManager;
        this.config = config;
    }

    /* ---------------- PIG DAMAGING ---------------- */

    @EventHandler
    public void onPigPunch(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (event.getEntity().getType() != EntityType.PIG) return;

        long increment = madnessManager.getPunchIncrease();
        madnessManager.addMadness(player, increment);
    }

    /* ---------------- PIG KILLING ---------------- */

    @EventHandler
    public void onPigDeath(EntityDeathEvent event) {
        if (event.getEntityType() != EntityType.PIG) return;

        Pig pig = (Pig) event.getEntity();
        NamespacedKey greatHogKey = new NamespacedKey(plugin, "great_hog");
        boolean isGreatHog = pig.getPersistentDataContainer().has(
                greatHogKey,
                PersistentDataType.BYTE
        );

        if (isGreatHog) {
            pig.getWorld().dropItemNaturally(
                    pig.getLocation(),
                    EyeOfHogItem.create(plugin)
            );
            return;
        }

        // 1 / dropMulti chance
        if (random.nextInt(config.eyeOfHogDropOdds) != 0) return;

        event.getEntity().getWorld().dropItemNaturally(
                pig.getLocation(),
                EyeOfHogItem.create(plugin)
        );
    }

    /* ---------------- GREAT HOG BREEDING ---------------- */

    @EventHandler
    public void onPigBreed(EntityBreedEvent event) {
        if (event.getEntityType() != EntityType.PIG) return;

        if (random.nextInt(config.greatHogBreedingOdds) != 0) return;

        plugin.getLogger().info("A Great Hog is Born!");
        Pig pig = (Pig) event.getEntity();

        // Tag as Great Hog
        pig.getPersistentDataContainer().set(
                HogmansCursePlugin.GREAT_HOG_KEY,
                PersistentDataType.BYTE,
                (byte) 1
        );

        // Scale up
        double scale = RandomScaleUtil.generateGreatHogScale();
        if (pig.getAttribute(Attribute.SCALE) != null) {
            pig.getAttribute(Attribute.SCALE).setBaseValue(scale);
        }
        //pig.setCustomName(ChatColor.LIGHT_PURPLE + "Great Hog: " + scale );
        //pig.setCustomNameVisible(false);

        pig.getWorld().playSound(
                pig.getLocation(),
                org.bukkit.Sound.ENTITY_PIG_AMBIENT,
                1.5f,
                0.6f
        );
    }

    /* ---------------- GREAT HOG MILKING ---------------- */
    @EventHandler
    public void onPigMilk(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof Pig pig)) return;

        Player player = event.getPlayer();

        if (player.getInventory().getItemInMainHand().getType() != Material.BUCKET) return;

        PersistentDataContainer pdc = pig.getPersistentDataContainer();

        // Only Great Hogs
        if (!pdc.has(HogmansCursePlugin.GREAT_HOG_KEY, PersistentDataType.BYTE)) return;
        event.setCancelled(true);

        long now = System.currentTimeMillis();

        long lastMilked = pdc.getOrDefault(
                HogmansCursePlugin.GREAT_HOG_LAST_MILKED_KEY,
                PersistentDataType.LONG,
                0L
        );

        long cooldown = config.greatHogMilkCooldown;

        if (now - lastMilked < cooldown) {
            player.playSound(
                    player.getLocation(),
                    Sound.ENTITY_PIG_HURT,
                    1,
                    1
            );

            //implement with immersive mode
            //long remaining = (cooldown - (now - lastMilked)) / 1000;
            //player.sendMessage("§7The Great Hog recoils. Try again in §c" + remaining + "s§7.");
            return;
        }

        // Consume bucket
        ItemStack bucket = player.getInventory().getItemInMainHand();
        bucket.setAmount(bucket.getAmount() - 1);

        // Give milk
        player.getInventory().addItem(new ItemStack(HogMilkItem.create()));

        // Store timestamp
        pdc.set(
                HogmansCursePlugin.GREAT_HOG_LAST_MILKED_KEY,
                PersistentDataType.LONG,
                now
        );

        // Sound & feedback
        pig.getWorld().playSound(
                pig.getLocation(),
                Sound.ENTITY_PIG_AMBIENT,
                1.4f,
                0.5f
        );

        // non-immersive text here
        //player.sendMessage("§dYou milk the Great Hog. It will not forget this.");
    }

}
