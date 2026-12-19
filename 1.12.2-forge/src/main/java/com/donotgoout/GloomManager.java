package com.donotgoout;

import com.donotgoout.entity.EntitySoul;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Server-side gloom sessions: one clock per player, the staged sounds sent
 * only to that player, and the Soul summon.
 */
public final class GloomManager {
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    private GloomManager() {
    }

    private static final class Session {
        final GloomClock clock = new GloomClock(
                DngoConfig.get().gloom_voices_seconds * 20,
                DngoConfig.get().gloom_view_seconds * 20,
                DngoConfig.get().gloom_manifest_seconds * 20);
        EntitySoul soul;
        int nextSoundTick;
    }

    public static void tick(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP mp = (EntityPlayerMP) player;
        Session session = session(mp);
        DngoConfig.Values cfg = DngoConfig.get();
        if (!cfg.enabled || !cfg.player_gloom || !mp.isEntityAlive()) {
            reset(session);
            return;
        }
        int light = LightEvaluator.safeLightCached(mp.world, mp).level;
        GloomClock.Stage before = session.clock.stage();
        session.clock.advance(light <= cfg.gloom_max_light, light >= cfg.safe_light);
        GloomClock.Stage after = session.clock.stage();
        if (after != before) {
            onStageChanged(mp, session, after);
        }
        if (session.clock.stage() == GloomClock.Stage.MANIFESTED
                && (session.soul == null || !session.soul.isEntityAlive())) {
            // The Soul is gone (banished by light or admin kill): restart the cycle.
            session.clock.reset();
            session.soul = null;
        }
        GloomClock.Stage stage = session.clock.stage();
        if ((stage == GloomClock.Stage.VOICES || stage == GloomClock.Stage.RITUAL)
                && session.clock.ticks() >= session.nextSoundTick) {
            playAmbience(mp, session);
        }
    }

    public static void forget(UUID playerId) {
        SESSIONS.remove(playerId);
    }

    /** Summons the Soul at the player; used by the stage change and by /dngo soul. */
    public static EntitySoul spawnSoulFor(EntityPlayer player) {
        Session session = session(player);
        if (session.soul != null && session.soul.isEntityAlive()) {
            return session.soul;
        }
        EntitySoul soul = new EntitySoul(player.world);
        soul.setPosition(player.posX, player.posY, player.posZ);
        soul.setAttackTarget(player);
        if (!player.world.spawnEntity(soul)) {
            return null;
        }
        session.soul = soul;
        player.world.playSound(null, player.getPosition(), SoundEvents.ENTITY_WITHER_SPAWN,
                SoundCategory.HOSTILE, 0.8F, 0.8F);
        return soul;
    }

    /** /dngo gloom: fast-forward the server clock. */
    public static void forceGloom(EntityPlayer player, int seconds) {
        session(player).clock.setTicks(seconds * 20);
    }

    private static Session session(EntityPlayer player) {
        Session session = SESSIONS.get(player.getUniqueID());
        if (session == null) {
            session = new Session();
            SESSIONS.put(player.getUniqueID(), session);
        }
        return session;
    }

    private static void reset(Session session) {
        session.clock.reset();
        session.nextSoundTick = 0;
    }

    private static void onStageChanged(EntityPlayerMP player, Session session, GloomClock.Stage stage) {
        switch (stage) {
            case VOICES:
                play(player, SoundEvents.ENTITY_ENDERMEN_STARE, 0.8F, 0.55F);
                play(player, SoundEvents.AMBIENT_CAVE, 1.0F, 0.6F);
                session.nextSoundTick = session.clock.ticks() + 60;
                break;
            case RITUAL:
                play(player, SoundEvents.BLOCK_PORTAL_AMBIENT, 0.7F, 0.5F);
                session.nextSoundTick = session.clock.ticks() + 30;
                break;
            case MANIFESTED:
                if (DngoConfig.get().soul_enabled) {
                    spawnSoulFor(player);
                }
                break;
            default:
                break;
        }
    }

    private static void playAmbience(EntityPlayerMP player, Session session) {
        GloomClock.Stage stage = session.clock.stage();
        Random rand = player.world.rand;
        if (stage == GloomClock.Stage.VOICES) {
            SoundEvent[] pool = {SoundEvents.AMBIENT_CAVE, SoundEvents.ENTITY_ENDERMEN_STARE};
            play(player, pool[rand.nextInt(pool.length)], 0.8F, 0.5F + rand.nextFloat() * 0.2F);
            session.nextSoundTick = session.clock.ticks() + 60 + rand.nextInt(60);
        } else if (stage == GloomClock.Stage.RITUAL) {
            SoundEvent[] pool = {
                    SoundEvents.BLOCK_PORTAL_AMBIENT,
                    SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE,
                    SoundEvents.ENTITY_GHAST_SCREAM,
                    SoundEvents.ENTITY_ENDERMEN_SCREAM,
                    SoundEvents.AMBIENT_CAVE,
                    SoundEvents.ENTITY_WITHER_AMBIENT
            };
            play(player, pool[rand.nextInt(pool.length)], 0.55F, 0.5F + rand.nextFloat() * 0.3F);
            session.nextSoundTick = session.clock.ticks() + 40 + rand.nextInt(60);
        }
    }

    /** Sound heard only by this player. */
    private static void play(EntityPlayerMP player, SoundEvent sound, float volume, float pitch) {
        player.connection.sendPacket(new SPacketSoundEffect(sound, SoundCategory.HOSTILE,
                player.posX, player.posY, player.posZ, volume, pitch));
    }
}
