package com.softwaremongers.hogmansCurse;

import com.softwaremongers.hogmansCurse.config.HogmansCurseConfig;
import com.softwaremongers.hogmansCurse.data.HogmansCurseStorage;
import com.softwaremongers.hogmansCurse.items.CurseMeterRecipe;
import com.softwaremongers.hogmansCurse.listeners.PlayerListener;
import com.softwaremongers.hogmansCurse.madness.HogmansCurseManager;
import com.softwaremongers.hogmansCurse.curse.HogmansCurse;
import com.softwaremongers.hogmansCurse.listeners.PigListener;
import com.softwaremongers.hogmansCurse.items.CurseMeterItem;
import com.softwaremongers.hogmansCurse.meter.CurseMeterManager;
import com.softwaremongers.hogmansCurse.tasks.HogMadnessTask;
import com.softwaremongers.hogmansCurse.util.RandomScaleUtil;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.craftbukkit.v1_21_R7.CraftWorld;
import org.bukkit.craftbukkit.v1_21_R7.entity.CraftPig;
import org.bukkit.craftbukkit.v1_21_R7.entity.CraftZombie;
import org.bukkit.entity.Pig;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.logging.Logger;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;


//TODO:
//2. add hog helmet that displays boss bar indicating current hog-madness increase rate.
//3. Add new way to counter / remove the curse
//4. Make pigs spawn sometimes when oink curse plays
//TODO 2:
//1. Add random curse zones?
//2. Hog shrines?
//3. Change skin to pig, and/or werehog on fullmoons
// Great hogs give 10x the madness when killed
// great hog scale is 1.4 to 1.8, and has 10x the protection power as its scale (bigger pigs = better protectors)
// maybe used as protection to ward off the hogmans curse?
// blocks more from being absorbed but does not increase decay
// maybe a guarenteed drop for the eye of hog -> eye ONLY drops from great hogs or no?
// skin hogs are 2x more madness per tick
//

public final class HogmansCursePlugin extends JavaPlugin {

    private static HogmansCursePlugin instance;
    private static Logger logger;

    public static NamespacedKey HOG_MADNESS_KEY;
    public static NamespacedKey HOG_CURSED_KEY;

    public static NamespacedKey HOG_ITEM_KEY;

    public static NamespacedKey GREAT_HOG_KEY;
    public static NamespacedKey GREAT_HOG_LAST_MILKED_KEY;


    private HogmansCurse hogmansCurse;
    private HogmansCurseManager curseManager;
    private CurseMeterManager curseMeterManager;
    private HogmansCurseStorage storage;
    private HogmansCurseConfig config;


    @Override
    public void onEnable() {
        instance = this;
        logger = getLogger();

        //Player Keys
        HOG_MADNESS_KEY = new NamespacedKey(this, "hog_madness_level");
        HOG_CURSED_KEY = new NamespacedKey(this, "hog_curse_enabled");
        //Item Keys
        HOG_ITEM_KEY = new NamespacedKey(this, "hog_items");
        //Entity Keys
        GREAT_HOG_KEY = new NamespacedKey(this, "great_hog");
        GREAT_HOG_LAST_MILKED_KEY = new NamespacedKey(this, "great_hog_last_milked");

        saveDefaultConfig();

        config = new HogmansCurseConfig(getConfig());
        storage = new HogmansCurseStorage();
        hogmansCurse = new HogmansCurse(this, storage, config);
        curseManager = new HogmansCurseManager(this, hogmansCurse, storage, config);
        curseMeterManager = new CurseMeterManager(this, curseManager, config);

        int interval = config.tickInterval;

        new HogMadnessTask(curseManager)
                .runTaskTimer(this, 0L, interval);

        getServer().getPluginManager().registerEvents(
                new PigListener(this, curseManager, config),this
        );
        getServer().getPluginManager().registerEvents(
                new PlayerListener(hogmansCurse, config, curseManager),this
        );

        CurseMeterRecipe.register(this);
        curseMeterManager.start();

        logger.info("Hogman's Curse enabled");
    }

    @Override
    public void onDisable() {
        logger.info("Hogman's Curse disabled");
    }

    public static HogmansCursePlugin getInstance() {
        return instance;
    }

    public static Logger log() {
        return logger;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (command.getName().equalsIgnoreCase("hml")) {
            if (sender instanceof Player player) {
                if (!player.isOp()) {
                    player.sendMessage("§cYou must be an operator to use this command.");
                    return true;
                }
                // OP player: run command
                printHogMadnessToConsole();
                // Private feedback ONLY to this player
                player.sendMessage("§aYour HML:" + storage.getMadness(player));
                return true;
            }
            // Console sender
            printHogMadnessToConsole();
            return true;
        }
        else if (command.getName().equalsIgnoreCase("gc")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("This command can only be used by a player.");
                return true;
            }
            if (!player.isOp()) {
                player.sendMessage("§cYou must be an operator to use this command.");
                return true;
            }

            player.getInventory().addItem(CurseMeterItem.create(this));
            player.sendMessage("§5You have received a Curse Meter!");
            return true;
        }
        else if (command.getName().equalsIgnoreCase("gh")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("This command can only be used by a player.");
                return true;
            }
            if (!player.isOp()) {
                player.sendMessage("§cYou must be an operator to use this command.");
                return true;
            }

            Pig pig = player.getWorld().spawn(player.getLocation(), Pig.class);

            double scale = RandomScaleUtil.generateGreatHogScale();
            if (pig.getAttribute(Attribute.SCALE) != null) {
                pig.getAttribute(Attribute.SCALE).setBaseValue(scale);
            }
            //pig.setCustomName(ChatColor.LIGHT_PURPLE + "Great Hog: " + scale );
            //pig.setCustomNameVisible(false);

            pig.getPersistentDataContainer().set(
                    GREAT_HOG_KEY,
                    PersistentDataType.BYTE,
                    (byte) 1
            );

            player.sendMessage("§5A great hog has been summoned.");

            return true;
        }
        else if (command.getName().equalsIgnoreCase("tp")){
            if (!(sender instanceof Player player)) {
                sender.sendMessage("This command can only be used by a player.");
                return true;
            }
            if (!player.isOp()) {
                player.sendMessage("§cYou must be an operator to use this command.");
                return true;
            }

            Pig pig = player.getWorld().spawn(player.getLocation(), Pig.class);

            double scale = RandomScaleUtil.generateGreatHogScale();
            if (pig.getAttribute(Attribute.SCALE) != null) {
                pig.getAttribute(Attribute.SCALE).setBaseValue(scale);
            }
            //pig.setCustomName(ChatColor.LIGHT_PURPLE + "Great Hog: " + scale );
            //pig.setCustomNameVisible(false);

            pig.getPersistentDataContainer().set(
                    GREAT_HOG_KEY,
                    PersistentDataType.BYTE,
                    (byte) 1
            );

            player.sendMessage("§5A great hog has been summoned.");

            net.minecraft.world.entity.animal.pig.Pig nmsPig = ((CraftPig) pig).getHandle();

            nmsPig.goalSelector.removeAllGoals(goal -> true);
            nmsPig.goalSelector.addGoal(0, new ParkourPigGoal(nmsPig));

            return  true;
        }

        return false;
    }

    private void printHogMadnessToConsole() {
        getLogger().info("======== Hog Madness Levels ========");

        for (Player player : Bukkit.getOnlinePlayers()) {
            long madness = curseManager.getMadness(player);

            getLogger().info(
                    String.format("%-16s : %d", player.getName(), madness)
            );
        }

        getLogger().info("===================================");
    }
}
