package com.donotgoout;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GloomClockTest {

    private GloomClock clock() {
        return new GloomClock(); // 13s voices, 18s view, 73s manifest
    }

    @Test
    void stagesUnlockAtTheConfiguredTimes() {
        GloomClock clock = clock();
        assertEquals(GloomClock.Stage.CALM, clock.stage());
        for (int i = 0; i < 259; i++) {
            clock.advance(true, false);
        }
        assertEquals(GloomClock.Stage.WATCHED, clock.stage());
        clock.advance(true, false);
        assertEquals(260, clock.ticks());
        assertEquals(GloomClock.Stage.VOICES, clock.stage());
        while (clock.ticks() < 360) {
            clock.advance(true, false);
        }
        assertEquals(GloomClock.Stage.RITUAL, clock.stage());
        while (clock.ticks() < 1460) {
            clock.advance(true, false);
        }
        assertEquals(GloomClock.Stage.MANIFESTED, clock.stage());
    }

    @Test
    void safeLightResetsTheClock() {
        GloomClock clock = clock();
        for (int i = 0; i < 500; i++) {
            clock.advance(true, false);
        }
        clock.advance(false, true);
        assertEquals(0, clock.ticks());
        assertEquals(GloomClock.Stage.CALM, clock.stage());
    }

    @Test
    void partialLightHoldsTheClock() {
        GloomClock clock = clock();
        for (int i = 0; i < 300; i++) {
            clock.advance(true, false);
        }
        for (int i = 0; i < 100; i++) {
            clock.advance(false, false);
        }
        assertEquals(300, clock.ticks());
    }

    @Test
    void customTimingsAreClamped() {
        GloomClock clock = new GloomClock(-5, 10, 5);
        assertEquals(1, clock.voicesAt());
        assertEquals(10, clock.viewAt());
        assertEquals(10, clock.manifestAt());
    }
}
