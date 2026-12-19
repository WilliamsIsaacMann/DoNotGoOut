package com.donotgoout.event;

import com.donotgoout.DngoConfig;
import com.donotgoout.GloomManager;
import com.donotgoout.LightEvaluator;
import com.donotgoout.LightRules;
import com.donotgoout.entity.EntitySoul;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Server-side gameplay: light burns/repels hostile mobs and the player gloom
 * clock runs here.
 *
 * <p>Mob "AI override": while a hostile mob stands in real light we clear its
 * attack target, its revenge target and its path every tick, zero its movement
 * input and push it away from the light source. That suppresses the vanilla AI
 * decisions around light without touching unrelated behaviour.</p>
 */
public final class CommonEvents {

    @SubscribeEvent
    public void onLivingUpdate(LivingUpdateEvent event) {
        EntityLivingBase mob = event.getEntityLiving();
        if (mob.world.isRemote || !mob.isEntityAlive()) {
            return;
        }
        if (!(mob instanceof IMob) || mob instanceof EntitySoul) {
            return;
        }
        DngoConfig.Values cfg = DngoConfig.get();
        if (!cfg.enabled) {
            return;
        }
        if (mob.world.getClosestPlayerToEntity(mob, 64.0D) == null) {
            return;
        }
        LightEvaluator.Sample sample = LightEvaluator.safeLightCached(mob.world, mob);
        if (!LightRules.burns(sample.level, cfg.light_damage_threshold)) {
            return;
        }
        if (cfg.mob_light_damage) {
            applyLightDamage(mob, sample.level, cfg);
        }
        if (cfg.mobs_avoid_light) {
            repel(mob, sample);
        }
    }

    private void applyLightDamage(EntityLivingBase mob, int light, DngoConfig.Values cfg) {
        if (LightRules.instantlyLethal(light, cfg.instant_death_light)) {
            hurt(mob, Float.MAX_VALUE);
            return;
        }
        // Vanilla hurt immunity lasts a second for most mobs, so hit once a second.
        if (mob.ticksExisted % 20 != 0) {
            return;
        }
        hurt(mob, LightRules.damagePerSecond(light, cfg.light_damage_threshold, cfg.hearts_per_second));
    }

    private void hurt(EntityLivingBase mob, float amount) {
        boolean applied = mob.attackEntityFrom(DamageSource.MAGIC, amount);
        if (!applied && mob.isEntityAlive()) {
            // Magic-immune mobs (and the residual immunity window) still take the light.
            mob.setHealth(Math.max(0.0F, mob.getHealth() - amount));
            if (mob.getHealth() <= 0.0F) {
                mob.onDeath(DamageSource.MAGIC);
            }
        }
    }

    private void repel(EntityLivingBase mob, LightEvaluator.Sample sample) {
        if (mob instanceof EntityLiving) {
            EntityLiving living = (EntityLiving) mob;
            living.setAttackTarget(null);
            living.setRevengeTarget(null);
            PathNavigate navigator = living.getNavigator();
            if (navigator != null) {
                navigator.clearPath();
            }
        }
        mob.moveForward = 0.0F;
        mob.moveStrafing = 0.0F;
        if (sample.source != null) {
            double dx = mob.posX - (sample.source.getX() + 0.5D);
            double dz = mob.posZ - (sample.source.getZ() + 0.5D);
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length > 0.001D) {
                // Small push, clamped so a mob cannot be launched across the room.
                mob.motionX = clampMotion(mob.motionX + dx / length * 0.06D);
                mob.motionZ = clampMotion(mob.motionZ + dz / length * 0.06D);
            }
        }
    }

    private static double clampMotion(double motion) {
        return Math.max(-0.4D, Math.min(0.4D, motion));
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        if (event.player.world.isRemote) {
            return;
        }
        GloomManager.tick(event.player);
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        GloomManager.forget(event.player.getUniqueID());
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        GloomManager.forget(event.player.getUniqueID());
    }
}
