package com.softwaremongers.hogmansCurse.items;

import com.softwaremongers.hogmansCurse.HogmansCursePlugin;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class EyeOfHogItem {

    /** Returns a fresh Eye of Hog ItemStack */
    public static ItemStack create(JavaPlugin plugin) {
        ItemStack item = new ItemStack(Material.SPIDER_EYE, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.setDisplayName(ChatColor.DARK_RED + "Eye of Hog");
        meta.setLore(List.of(
                ChatColor.DARK_GRAY + "It's still warm to the touch."
        ));

        meta.getPersistentDataContainer().set(
                HogmansCursePlugin.HOG_ITEM_KEY,
                PersistentDataType.STRING,
                "eye_of_hog"
        );

        item.setItemMeta(meta);
        return item;
    }
}
