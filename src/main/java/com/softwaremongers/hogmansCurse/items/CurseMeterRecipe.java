package com.softwaremongers.hogmansCurse.items;

import com.softwaremongers.hogmansCurse.items.CurseMeterItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class CurseMeterRecipe {

    /** Registers the Curse Meter crafting recipe */
    public static void register(JavaPlugin plugin) {
        // Result: the Curse Meter
        ItemStack result = CurseMeterItem.create(plugin);

        // NamespacedKey for the recipe
        NamespacedKey key = new NamespacedKey(plugin, "curse_meter_recipe");

        // Shaped recipe
        ShapedRecipe recipe = new ShapedRecipe(key, result);

        // Shape of the recipe
        recipe.shape(
                " I ",
                "IEI",
                " I "
        );

        // Ingredients:
        // I = Iron Ingot
        // E = Eye of Hog
        recipe.setIngredient('I', Material.IRON_INGOT);

        // Eye of Hog must match exactly
        RecipeChoice eyeChoice = new RecipeChoice.ExactChoice(EyeOfHogItem.create(plugin));
        recipe.setIngredient('E', eyeChoice);

        // Add the recipe to the server
        Bukkit.addRecipe(recipe);
    }
}
