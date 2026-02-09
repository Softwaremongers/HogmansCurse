package com.softwaremongers.hogmansCurse.util;
import com.softwaremongers.hogmansCurse.HogmansCursePlugin;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class ItemUtils {

    public static boolean isHogMilk(ItemStack item) {
        if (item == null) return false;
        if (item.getType() != Material.MILK_BUCKET) return false;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        String value = meta.getPersistentDataContainer().get(
                HogmansCursePlugin.HOG_ITEM_KEY,
                PersistentDataType.STRING
        );

        return "hog_milk".equals(value);
    }

    public static boolean isCurseMeter(ItemStack item) {
        if (item == null) return false;
        if (item.getType() != Material.COMPASS) return false;

        if (!(item.getItemMeta() instanceof CompassMeta meta)) return false;

        String value = meta.getPersistentDataContainer().get(
                HogmansCursePlugin.HOG_ITEM_KEY,
                PersistentDataType.STRING
        );

        return "curse_meter".equals(value);
    }

    public static boolean isHogEye(ItemStack item) {
        if (item == null) return false;
        if (item.getType() != Material.SPIDER_EYE) return false;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        String value = meta.getPersistentDataContainer().get(
                HogmansCursePlugin.HOG_ITEM_KEY,
                PersistentDataType.STRING
        );

        return "curse_meter".equals(value);
    }

}
