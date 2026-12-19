package com.donotgoout.entity;

import com.donotgoout.DngoConfig;
import com.donotgoout.LightEvaluator;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * The Soul: manifests at the player's position after 73 seconds of gloom.
 * Immune to every ordinary weapon; only real light banishes it.
 */
public class EntitySoul extends EntityMob {
    /** Ticks spent in a lit area before it dissolves. */
    private static final int BANISH_TICKS = 40;
    private static final int LONELY_TICKS = 100;

    private int lightTicks;
    private int goneTicks;

    public EntitySoul(World world) {
        super(world);
        setSize(0.6F, 1.95F);
        isImmuneToFire = true;
        experienceValue = 0;
        enablePersistence();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(120.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.36D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(7.0D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(80.0D);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0D);
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(0, new EntityAIAttackMelee(this, 1.25D, true));
        tasks.addTask(1, new EntityAIWanderAvoidWater(this, 0.8D));
        targetTasks.addTask(0, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.OUT_OF_WORLD) {
            return super.attackEntityFrom(source, amount);
        }
        // Normal weapons do nothing: hide in the light instead.
        return false;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        fallDistance = 0.0F;
        if (world.isRemote) {
            return;
        }
        EntityPlayer nearest = world.getClosestPlayerToEntity(this, 80.0D);
        if (nearest == null || !nearest.isEntityAlive()) {
            if (++goneTicks > LONELY_TICKS) {
                setDead();
            }
            return;
        }
        goneTicks = 0;
        setAttackTarget(nearest);
        int light = LightEvaluator.safeLightCached(world, nearest).level;
        if (light >= DngoConfig.get().safe_light) {
            if (++lightTicks >= BANISH_TICKS) {
                setDead();
            }
        } else {
            lightTicks = 0;
        }
    }

    @Override
    protected boolean canDropLoot() {
        return false;
    }
}
