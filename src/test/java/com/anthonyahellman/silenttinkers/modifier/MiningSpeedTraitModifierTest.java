package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class MiningSpeedTraitModifierTest {
    @Test
    void greedyHonorsOreFilterAndDefaultMultiplier() {
        for (int level = 1; level <= 4; level++) {
            assertEquals(10f * level * 1.2f, MiningSpeedTraitModifier.greedySpeed(10f, level, true), 0.0001f);
            assertEquals(10f, MiningSpeedTraitModifier.greedySpeed(10f, level, false));
        }
        assertEquals(48f, MiningSpeedTraitModifier.greedySpeed(10f, 500, true), 0.0001f);
        assertEquals(10f, MiningSpeedTraitModifier.greedySpeed(10f, 0, true));
        assertEquals(-1f, MiningSpeedTraitModifier.greedySpeed(-1f, 4, true));
        assertEquals(0f, MiningSpeedTraitModifier.greedySpeed(0f, 4, true));
    }

    @Test
    void lustrousUsesIntegerLightAndSkyDominance() {
        for (int level = 1; level <= 4; level++) {
            assertEquals(4 * level, MiningSpeedTraitModifier.lustrousBonus(level, 15, 0));
            assertEquals(4 * level * 11 / 15, MiningSpeedTraitModifier.lustrousBonus(level, 0, 15));
            assertEquals(4 * level * 12 / 15, MiningSpeedTraitModifier.lustrousBonus(level, 12, 15));
            assertEquals(0, MiningSpeedTraitModifier.lustrousBonus(level, 0, 0));
        }
        assertEquals(16, MiningSpeedTraitModifier.lustrousBonus(500, 100, -2));
        assertEquals(0, MiningSpeedTraitModifier.lustrousBonus(-1, 15, 15));
    }
}
