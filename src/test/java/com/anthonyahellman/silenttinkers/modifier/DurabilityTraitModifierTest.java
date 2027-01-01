package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.anthonyahellman.silenttinkers.modifier.DurabilityTraitModifier.Profile.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class DurabilityTraitModifierTest {
    @Test
    void defaultChancesAndDirectionsAtEveryContributionLevel() {
        Map<DurabilityTraitModifier.Profile, Integer> rates = Map.of(
                BENDING, 75, BRITTLE, 100, FLEXIBLE, 75, MALLEABLE, 100, STURDY, 175);
        for (var profile : DurabilityTraitModifier.Profile.values()) {
            for (int level = 1; level <= 4; level++) {
                int chance = rates.get(profile) * level;
                int expected = profile == BRITTLE ? 11 : 9;
                assertEquals(chance, profile.chancePermille(level));
                assertEquals(expected, profile.adjustDamage(10, level, 0));
                assertEquals(expected, profile.adjustDamage(10, level, chance - 1));
                assertEquals(10, profile.adjustDamage(10, level, chance));
                assertEquals(10, profile.adjustDamage(10, level, 999));
            }
        }
    }

    @Test
    void noProcForZeroDamageOrInvalidLevelAndOnePointReductionCanCancel() {
        for (var profile : DurabilityTraitModifier.Profile.values()) {
            assertEquals(0, profile.adjustDamage(0, 4, 0));
            assertEquals(-1, profile.adjustDamage(-1, 4, 0));
            assertEquals(5, profile.adjustDamage(5, 0, 0));
            assertEquals(5, profile.adjustDamage(5, -1, 0));
            assertEquals(5, profile.adjustDamage(5, 4, -1));
        }
        assertEquals(0, STURDY.adjustDamage(1, 4, 0));
        assertEquals(0, FLEXIBLE.adjustDamage(1, 4, 0));
        assertEquals(2, BRITTLE.adjustDamage(1, 4, 0));
    }

    @Test
    void extremeValuesCannotOverflowOrExceedBridgeCap() {
        assertEquals(Integer.MAX_VALUE, BRITTLE.adjustDamage(Integer.MAX_VALUE, 4, 0));
        assertEquals(Integer.MAX_VALUE - 1, STURDY.adjustDamage(Integer.MAX_VALUE, 4, 0));
        for (var profile : DurabilityTraitModifier.Profile.values()) {
            assertEquals(profile.chancePermille(4), profile.chancePermille(Integer.MAX_VALUE));
            assertEquals(0, profile.chancePermille(Integer.MIN_VALUE));
        }
    }
}
