package com.softwaremongers.hogmansCurse.data;

import com.softwaremongers.hogmansCurse.HogmansCursePlugin;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/**
 * Handles ALL saving/loading of Hog Madness data.
 * No game logic belongs here.
 */
public class HogmansCurseStorage {

    public long getMadness(Player player) {
        PersistentDataContainer pdc = player.getPersistentDataContainer();
        return pdc.getOrDefault(
                HogmansCursePlugin.HOG_MADNESS_KEY,
                PersistentDataType.LONG,
                0L
        );
    }

    public void setMadness(Player player, long value) {
        player.getPersistentDataContainer().set(
                HogmansCursePlugin.HOG_MADNESS_KEY,
                PersistentDataType.LONG,
                Math.max(0L, value) // safety clamp
        );
    }

    public boolean isCursed(Player player) {
        Byte value = player.getPersistentDataContainer().get(
                HogmansCursePlugin.HOG_CURSED_KEY,
                PersistentDataType.BYTE
        );
        return value != null && value == (byte) 1;
    }

    public void setCursed(Player player, boolean cursed) {
        player.getPersistentDataContainer().set(
                HogmansCursePlugin.HOG_CURSED_KEY,
                PersistentDataType.BYTE,
                (byte) (cursed ? 1 : 0)
        );
    }

    public void clearMadness(Player player) {
        player.getPersistentDataContainer().remove(
                HogmansCursePlugin.HOG_MADNESS_KEY
        );
    }
}
