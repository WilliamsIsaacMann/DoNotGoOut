package com.donotgoout;

/**
 * Pure gloom state machine. The same clock runs on the server (authoritative,
 * spawns the Soul) and on the client (purely cosmetic). No Minecraft classes.
 */
public final class GloomClock {
    public enum Stage {
        /** Fully safe: no exposure. */
        CALM,
        /** In the dark, nothing heard yet. */
        WATCHED,
        /** Voices start at 13 seconds. */
        VOICES,
        /** View stretches and ritual noises start at 18 seconds. */
        RITUAL,
        /** The Soul manifests at 1 minute 13 seconds. */
        MANIFESTED
    }

    public static final int DEFAULT_VOICES_TICKS = 13 * 20;
    public static final int DEFAULT_VIEW_TICKS = 18 * 20;
    public static final int DEFAULT_MANIFEST_TICKS = 73 * 20;

    private final int voicesAt;
    private final int viewAt;
    private final int manifestAt;
    private int ticks;

    public GloomClock() {
        this(DEFAULT_VOICES_TICKS, DEFAULT_VIEW_TICKS, DEFAULT_MANIFEST_TICKS);
    }

    public GloomClock(int voicesAt, int viewAt, int manifestAt) {
        this.voicesAt = Math.max(1, voicesAt);
        this.viewAt = Math.max(this.voicesAt, viewAt);
        this.manifestAt = Math.max(this.viewAt, manifestAt);
    }

    public int ticks() {
        return ticks;
    }

    public int voicesAt() {
        return voicesAt;
    }

    public int viewAt() {
        return viewAt;
    }

    public int manifestAt() {
        return manifestAt;
    }

    /**
     * One tick of exposure. Safe light resets the clock, darkness advances it,
     * partial light holds it where it is.
     */
    public void advance(boolean dark, boolean safe) {
        if (safe) {
            ticks = 0;
        } else if (dark) {
            ticks++;
        }
    }

    public Stage stage() {
        if (ticks >= manifestAt) {
            return Stage.MANIFESTED;
        }
        if (ticks >= viewAt) {
            return Stage.RITUAL;
        }
        if (ticks >= voicesAt) {
            return Stage.VOICES;
        }
        if (ticks > 0) {
            return Stage.WATCHED;
        }
        return Stage.CALM;
    }

    public void reset() {
        ticks = 0;
    }

    public void setTicks(int ticks) {
        this.ticks = Math.max(0, ticks);
    }
}
