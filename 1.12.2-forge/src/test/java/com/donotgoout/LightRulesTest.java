package com.donotgoout;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LightRulesTest {

    @Test
    void nothingBurnsAtOrBelowThreshold() {
        assertFalse(LightRules.burns(0, 6));
        assertFalse(LightRules.burns(6, 6));
        assertTrue(LightRules.burns(7, 6));
    }

    @Test
    void fourHeartsPerSecondAtOneAboveThreshold() {
        // 4 hearts = 8 HP
        assertEquals(8.0F, LightRules.damagePerSecond(7, 6, 4.0F), 0.0001F);
    }

    @Test
    void damageScalesWithBrightness() {
        float at7 = LightRules.damagePerSecond(7, 6, 4.0F);
        float at10 = LightRules.damagePerSecond(10, 6, 4.0F);
        assertEquals(at7 * 4.0F, at10, 0.0001F);
    }

    @Test
    void noDamageBelowThreshold() {
        assertEquals(0.0F, LightRules.damagePerSecond(6, 6, 4.0F), 0.0001F);
        assertEquals(0.0F, LightRules.damagePerSecond(0, 6, 4.0F), 0.0001F);
    }

    @Test
    void fullBrightnessIsInstantlyLethal() {
        assertTrue(LightRules.instantlyLethal(15, 15));
        assertFalse(LightRules.instantlyLethal(14, 15));
    }

    @Test
    void darknessAlphaGoesFromZeroToMax() {
        assertEquals(0.0F, LightRules.darknessAlpha(15, 0.99F), 0.0001F);
        assertEquals(0.99F, LightRules.darknessAlpha(0, 0.99F), 0.0001F);
        assertTrue(LightRules.darknessAlpha(0, 0.99F) > LightRules.darknessAlpha(7, 0.99F));
        assertTrue(LightRules.darknessAlpha(7, 0.99F) > LightRules.darknessAlpha(14, 0.99F));
    }
}
