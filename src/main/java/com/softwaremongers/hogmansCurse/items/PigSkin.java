package com.softwaremongers.hogmansCurse.items;

import com.softwaremongers.hogmansCurse.HogmansCursePlugin;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class PigSkin {

    public static ItemStack createPigSkin() {
        ItemStack item = new ItemStack(Material.LEATHER);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ChatColor.WHITE + "Pig Skin");

            meta.getPersistentDataContainer().set(
                    HogmansCursePlugin.HOG_ITEM_KEY,
                    PersistentDataType.STRING,
                    "pig_skin"
            );

            item.setItemMeta(meta);
        }

        return item;
    }

}
