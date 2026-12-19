package com.donotgoout;

/**
 * Pure light/darkness math. No Minecraft classes so it can be unit tested.
 */
public final class LightRules {
    public static final int MAX_LIGHT = 15;

    private LightRules() {
    }

    /** Light above this level burns hostile mobs. */
    public static boolean burns(int light, int threshold) {
        return light > threshold;
    }

    /** Full brightness kills instantly. */
    public static boolean instantlyLethal(int light, int instantLight) {
        return light >= instantLight;
    }

    /**
     * Health points per second of light burn. 4 hearts (8 HP) per second at
     * one level above the threshold, scaling linearly with brightness.
     */
    public static float damagePerSecond(int light, int threshold, float heartsPerSecond) {
        if (light <= threshold) {
            return 0.0F;
        }
        int steps = light - threshold;
        return heartsPerSecond * 2.0F * steps;
    }

    /** Alpha of the black overlay: 0 in full light, maxAlpha in pitch darkness. */
    public static float darknessAlpha(int visualLight, float maxAlpha) {
        float lit = clamp(visualLight / (float) MAX_LIGHT, 0.0F, 1.0F);
        float darkness = 1.0F - lit;
        return clamp(darkness * darkness * maxAlpha, 0.0F, 1.0F);
    }

    public static int clamp(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }
}
