package com.softwaremongers.hogmansCurse.items;

import com.softwaremongers.hogmansCurse.HogmansCursePlugin;
import com.softwaremongers.hogmansCurse.config.HogmansCurseConfig;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class HogMilkItem {

    public static ItemStack create() {
        ItemStack item = new ItemStack(Material.MILK_BUCKET);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ChatColor.WHITE + "Hog Milk");

            meta.getPersistentDataContainer().set(
                    HogmansCursePlugin.HOG_ITEM_KEY,
                    PersistentDataType.STRING,
                    "hog_milk"
            );

            item.setItemMeta(meta);
        }

        return item;
    }

}
