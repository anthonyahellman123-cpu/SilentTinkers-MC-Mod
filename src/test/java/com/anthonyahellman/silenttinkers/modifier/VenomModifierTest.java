package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class VenomModifierTest {
    @Test
    void poisonDurationMatchesDefaultSilentGearLevelsOneThroughFour() {
        for (int level = 1; level <= 4; level++) {
            assertEquals(level * 80, VenomModifier.durationTicks(level));
        }
    }

    @Test
    void invalidAndExcessiveLevelsAreBounded() {
        assertEquals(0, VenomModifier.durationTicks(-1));
        assertEquals(0, VenomModifier.durationTicks(0));
        assertEquals(320, VenomModifier.durationTicks(5));
        assertEquals(320, VenomModifier.durationTicks(Integer.MAX_VALUE));
    }
}
