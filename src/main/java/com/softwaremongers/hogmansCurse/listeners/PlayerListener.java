package com.softwaremongers.hogmansCurse.listeners;

import com.softwaremongers.hogmansCurse.config.HogmansCurseConfig;
import com.softwaremongers.hogmansCurse.curse.HogmansCurse;
import com.softwaremongers.hogmansCurse.madness.HogmansCurseManager;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import static com.softwaremongers.hogmansCurse.util.ItemUtils.isHogMilk;

public class PlayerListener implements Listener {

    private final HogmansCurse curse;
    private final HogmansCurseManager madnessManager;
    private final HogmansCurseConfig config;

    public PlayerListener(HogmansCurse curse, HogmansCurseConfig config, HogmansCurseManager manager) {
        this.curse = curse;
        this.config = config;
        this.madnessManager = manager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        // Check if player was already cursed
        if (madnessManager.isCursed(player)) {
            // Re-apply curse silently (no sound)
            curse.apply(player);
        }
    }

    @EventHandler
    public void onPlayerConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if(isHogMilk(item)){
            event.setCancelled(true);
            event.getPlayer().getInventory().setItem(
                    event.getHand(),
                    new ItemStack(Material.BUCKET)
            );

            //give strength 2 for 2 mins
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.STRENGTH,
                    20 * 120,
                    1
            ));

            //remove madness from player instantly
            if(madnessManager.isCursed(player)){
                madnessManager.addMadness(player, -1 * config.greatHogMilkInstantDecay);
            }

            //add value to decay queue (need to implement)
        }

        //update logic to decay over time instead of instant
        if(item.getType() != Material.CARROT){
            if(madnessManager.isCursed(player)){
                madnessManager.addMadness(player, -1 * config.carrotDecay);
            }
        }
        if(item.getType() != Material.GOLDEN_CARROT){
            if(madnessManager.isCursed(player)){
                madnessManager.addMadness(player, -1 * config.carrotDecay);
            }
        }


    }
}
