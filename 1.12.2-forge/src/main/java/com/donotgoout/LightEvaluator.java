package com.donotgoout;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * One authoritative place that decides how lit a position is.
 *
 * <p>There are two different questions:</p>
 * <ul>
 *   <li><b>visualLight</b> - how bright the world actually is. Night sky light
 *       counts as zero ("true darkness"). Used only by the screen overlay.</li>
 *   <li><b>safeLight</b> - how much <em>real</em> light is present. Cold emitters
 *       (sea lantern, redstone lamp, portal blocks...) are ignored, so they
 *       neither protect nor burn. Used by mob damage and by the gloom clock.</li>
 * </ul>
 */
public final class LightEvaluator {
    /** A light source further than this cannot matter: 15 - 8 = 7 > 6. */
    public static final int SCAN_RADIUS = 8;
    private static final int CACHE_TICKS = 5;
    /** Shared by the server and the client thread in single player, hence the lock. */
    private static final Map<Entity, Cached> CACHE = new WeakHashMap<>();

    private LightEvaluator() {
    }

    public static final class Sample {
        public final int level;
        /** Nearest contributing (non-exempt) emitter, or null. */
        public final BlockPos source;

        public Sample(int level, BlockPos source) {
            this.level = level;
            this.source = source;
        }
    }

    private static final class Cached {
        final BlockPos pos;
        final long tick;
        final Sample sample;

        Cached(BlockPos pos, long tick, Sample sample) {
            this.pos = pos;
            this.tick = tick;
            this.sample = sample;
        }
    }

    /** Brightness of the world; at night the sky contributes nothing. */
    public static int visualLight(World world, BlockPos pos) {
        int block = world.getLightFor(EnumSkyBlock.BLOCK, pos);
        return Math.max(block, skyLight(world, pos));
    }

    /** Sky light, but zero at night: darkness is truly dark. */
    public static int skyLight(World world, BlockPos pos) {
        if (!DngoConfig.get().sky_light_protects || !world.isDaytime()) {
            return 0;
        }
        return Math.max(0, world.getLightFor(EnumSkyBlock.SKY, pos) - world.getSkylightSubtracted());
    }

    public static Sample safeLight(World world, BlockPos pos) {
        return scan(world, pos);
    }

    /** Same as {@link #safeLight} but cached per entity for a few ticks. */
    public static Sample safeLightCached(World world, Entity entity) {
        BlockPos pos = new BlockPos(entity.getPositionEyes(1.0F));
        long now = world.getTotalWorldTime();
        synchronized (CACHE) {
            Cached cached = CACHE.get(entity);
            if (cached != null && cached.pos.equals(pos) && now - cached.tick <= CACHE_TICKS) {
                return cached.sample;
            }
            Sample sample = scan(world, pos);
            CACHE.put(entity, new Cached(pos, now, sample));
            return sample;
        }
    }

    private static Sample scan(World world, BlockPos origin) {
        int block = world.getLightFor(EnumSkyBlock.BLOCK, origin);
        int sky = skyLight(world, origin);
        int best = 0;
        BlockPos bestPos = null;
        if (block > 0) {
            for (int dx = -SCAN_RADIUS; dx <= SCAN_RADIUS; dx++) {
                for (int dy = -SCAN_RADIUS; dy <= SCAN_RADIUS; dy++) {
                    for (int dz = -SCAN_RADIUS; dz <= SCAN_RADIUS; dz++) {
                        int distance = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
                        if (LightRules.MAX_LIGHT - distance <= best) {
                            continue;
                        }
                        BlockPos pos = origin.add(dx, dy, dz);
                        if (!world.isBlockLoaded(pos, false)) {
                            // Unknown chunks must not be read (and must not be force-loaded).
                            continue;
                        }
                        IBlockState state = world.getBlockState(pos);
                        Block blockAt = state.getBlock();
                        if (blockAt == Blocks.AIR) {
                            continue;
                        }
                        int emission = blockAt.getLightValue(state, world, pos);
                        if (emission <= 0) {
                            continue;
                        }
                        if (DngoConfig.isExempt(blockAt)) {
                            continue;
                        }
                        int contribution = emission - distance;
                        if (contribution > best) {
                            best = contribution;
                            bestPos = pos;
                        }
                    }
                }
            }
        }
        int effectiveBlock = Math.min(block, best);
        return new Sample(Math.max(effectiveBlock, sky), bestPos);
    }
}
