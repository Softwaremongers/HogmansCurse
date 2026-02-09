package com.softwaremongers.hogmansCurse.config;

import org.bukkit.configuration.file.FileConfiguration;

public class HogmansCurseConfig {
    //General Options
    public final boolean immersiveMode;

    // Curse Affliction Options
    public final int radius;
    public final int increasePerPig;
    public final int curseIncreaseCap;
    public final long curseThreshold;
    public final long punchIncrease;
    public final long killIncrease;

    // Curse Healing Options
    public final int decayPerTick;
    public final int decayWhenCursed;
    public final int carrotDecay;
    public final int goldCarrotDecay;
    public final int greatHogMilkDecay;
    public final int greatHogMilkInstantDecay;

    // Curse Symptom Options
    public final int minOinkTimer;
    public final int maxOinkTimer;
    public final int curseSpawnHogOdds;
    public final int curseSpawnGreatHogOdds;

    // World Options
    public final int greatHogBreedingOdds;
    public final int greatHogSpawningOdds;
    public final int greatHogMilkCooldown;
    public final int eyeOfHogDropOdds;

    //Debug Options
    public final boolean debugEnabled;
    public final int tickInterval;
    public final boolean funMode;

    public HogmansCurseConfig(FileConfiguration cfg) {
        //General Options
        this.immersiveMode = cfg.getBoolean("immersive-mode", true);

        // Curse Affliction Options
        this.radius = cfg.getInt("hogmans-curse.radius", 15);
        this.curseThreshold = cfg.getLong("hogmans-curse.curse-threshold", 8192);
        this.increasePerPig = cfg.getInt("hogmans-curse.increase-per-pig", 1);
        this.curseIncreaseCap = cfg.getInt("hogmans-curse.curse-increase-cap", -1); //-1 means no cap
        this.punchIncrease = cfg.getLong("hogmans-curse.punch-increase", 8);
        this.killIncrease = cfg.getLong("hogmans-curse.kill-increase", 16);

        // Curse Healing Options
        this.decayPerTick = cfg.getInt("hogmans-curse.decay-per-tick", 1);
        this.decayWhenCursed = cfg.getInt("hogmans-curse.decay-when-cursed", -1);//-1 means no decay when cursed
        this.carrotDecay = cfg.getInt("hogmans-curse.carrot-decay", 16);
        this.goldCarrotDecay = cfg.getInt("hogmans-curse.gold-carrot-decay", 256);
        this.greatHogMilkDecay = cfg.getInt("hogmans-curse.great-hog-milk-decay", 2048);
        this.greatHogMilkInstantDecay = cfg.getInt("hogmans-curse.great-hog-milk-instant-decay", 2048);

        // Curse Options
        this.minOinkTimer = cfg.getInt("hogmans-curse.pig-sound-min-seconds", 120) * 1000;
        this.maxOinkTimer = cfg.getInt("hogmans-curse.pig-sound-max-seconds", 1200) * 1000;
        this.curseSpawnHogOdds = cfg.getInt("hogmans-curse.curse-spawn-hog-odds", 1);
        this.curseSpawnGreatHogOdds = cfg.getInt("hogmans-curse.curse-spawn-great-hog-odds", 1);


        // World Options
        this.greatHogSpawningOdds = cfg.getInt("hogmans-curse.great-hog-spawn-odds", 512);
        this.greatHogBreedingOdds = cfg.getInt("hogmans-curse.great-hog-breed-odds", 1024);
        this.greatHogMilkCooldown = cfg.getInt("hogmans-curse.great-hog-milk-cooldown-seconds", 1200) * 1000;
        this.eyeOfHogDropOdds = cfg.getInt("hogmans-curse.eye-drop-odds", 8192);

        // Debug Options
        this.debugEnabled = cfg.getBoolean("hogmans-curse.debug", false);
        this.tickInterval = cfg.getInt("hogmans-curse.tick-interval", 20);
        this.funMode = cfg.getBoolean("hogmans-curse.fun-mode", false);
    }
}
