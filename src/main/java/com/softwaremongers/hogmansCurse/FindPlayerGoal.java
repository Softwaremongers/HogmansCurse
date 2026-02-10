package com.softwaremongers.hogmansCurse;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class FindPlayerGoal extends Goal {

    private final Mob mob;
    private ServerPlayer target;

    public FindPlayerGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!(mob.level() instanceof ServerLevel level)) {
            return false;
        }

        if (level.players().isEmpty()) {
            return false;
        }

        // Pick the first player once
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

        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        mob.getNavigation().moveTo(target, 1.2);

        if (mob.horizontalCollision) {
            mob.getJumpControl().jump();
        }

    }

    @Override
    public void stop() {
        target = null;
        mob.getNavigation().stop();
    }
}
