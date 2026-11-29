package com.friendbot;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

public class AIFollowPlayer extends EntityAIBase {
    private final EntityCreature e;
    private final double speed;
    private final float minDist;
    private final double seeDist;
    private EntityPlayer target;
    private int delay;

    public AIFollowPlayer(EntityCreature e, double speed, float minDist, double seeDist) {
        this.e = e;
        this.speed = speed;
        this.minDist = minDist;
        this.seeDist = seeDist;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityPlayer p = e.world.getClosestPlayerToEntity(e, seeDist);
        if (p == null || p.isSpectator()) return false;
        if (e.getDistanceSq(p) < minDist * minDist) return false;
        target = p;
        return true;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return target != null && target.isEntityAlive() && e.getDistanceSq(target) > minDist * minDist
                && e.getDistanceSq(target) < seeDist * seeDist;
    }

    @Override
    public void startExecuting() {
        delay = 0;
    }

    @Override
    public void resetTask() {
        target = null;
        e.getNavigator().clearPath();
    }

    @Override
    public void updateTask() {
        e.getLookHelper().setLookPositionWithEntity(target, 10.0F, (float) e.getVerticalFaceSpeed());
        if (--delay <= 0) {
            delay = 10;
            e.getNavigator().tryMoveToEntityLiving(target, speed);
        }
    }
}
