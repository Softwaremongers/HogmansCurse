package com.softwaremongers.hogmansCurse;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class ParkourPigGoal extends Goal {

    private final Mob mob;
    private ServerPlayer target;

    private int stuckTicks = 0;

    public ParkourPigGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!(mob.level() instanceof ServerLevel level)) return false;
        if (level.players().isEmpty()) return false;

        target = level.players().get(0);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return target != null && target.isAlive();
    }

    @Override
    public void tick() {
        if (target == null) return;

        mob.getLookControl().setLookAt(target, 30f, 30f);
        mob.getNavigation().moveTo(target, 1.3);

        // --- Stuck detection ---
        if (mob.horizontalCollision) {
            stuckTicks++;
        } else {
            stuckTicks = 0;
        }

        // --- Normal jump ---
        if (mob.horizontalCollision && mob.onGround()) {
            mob.getJumpControl().jump();
        }

        // --- Parkour jump (2-block+) ---
        if (stuckTicks > 10 && mob.onGround()) {
            Vec3 motion = mob.getDeltaMovement();

            mob.setDeltaMovement(
                    motion.x,
                    0.65, // vertical boost (tune this)
                    motion.z
            );

            stuckTicks = 0;

            // force path recalculation
            mob.getNavigation().stop();
        }
    }

    @Override
    public void stop() {
        target = null;
        mob.getNavigation().stop();
        stuckTicks = 0;
    }
}
