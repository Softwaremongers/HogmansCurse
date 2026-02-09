package com.softwaremongers.hogmansCurse.items;

import com.softwaremongers.hogmansCurse.HogmansCursePlugin;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class CurseMeterItem {

    public static ItemStack create(JavaPlugin plugin) {
        ItemStack item = new ItemStack(Material.COMPASS);
        CompassMeta meta = (CompassMeta) item.getItemMeta();
        if (meta == null) return item;

        meta.setDisplayName(ChatColor.DARK_PURPLE + "Curse Meter");
        meta.setLore(List.of(
                ChatColor.GRAY + "Its needle trembles with Hogman's gaze.",
                ChatColor.DARK_GRAY + "The madness always points somewhere."
        ));

        meta.getPersistentDataContainer().set(
                HogmansCursePlugin.HOG_ITEM_KEY,
                PersistentDataType.STRING,
                "curse_meter"
        );

        item.setItemMeta(meta);
        return item;
    }
}
