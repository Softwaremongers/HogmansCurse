package com.softwaremongers.hogmansCurse.tasks;

import com.softwaremongers.hogmansCurse.madness.HogmansCurseManager;
import org.bukkit.scheduler.BukkitRunnable;

public class HogMadnessTask extends BukkitRunnable {

    private final HogmansCurseManager madnessManager;

    public HogMadnessTask(HogmansCurseManager madnessManager) {
        this.madnessManager = madnessManager;
    }

    @Override
    public void run() {
        madnessManager.tick();
    }
}
