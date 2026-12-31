package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SelectedEffectTraitModifierTest {
    @Test
    void onlySelectedUnbrokenServerToolsWithPositiveLevelsAreActive() {
        assertTrue(SelectedEffectTraitModifier.isActive(false, true, false, 1));
        assertFalse(SelectedEffectTraitModifier.isActive(true, true, false, 1));
        assertFalse(SelectedEffectTraitModifier.isActive(false, false, false, 1));
        assertFalse(SelectedEffectTraitModifier.isActive(false, true, true, 1));
        assertFalse(SelectedEffectTraitModifier.isActive(false, true, false, 0));
    }

    @Test
    void mightyUsesStockHasteAndStrengthTablesAndExactRefreshInterval() {
        int[] haste = {0, 1, 1, 1, 2};
        int[] strength = {0, 0, 0, 1, 1};
        for (int level = 0; level <= 4; level++) {
            assertEquals(haste[level], SelectedEffectTraitModifier.hasteLevel(level));
            assertEquals(strength[level], SelectedEffectTraitModifier.strengthLevel(level));
        }
        assertEquals(2, SelectedEffectTraitModifier.hasteLevel(99));
        assertEquals(1, SelectedEffectTraitModifier.strengthLevel(99));
        assertEquals(0, SelectedEffectTraitModifier.hasteLevel(-1));
        assertEquals(0, SelectedEffectTraitModifier.strengthLevel(-1));
        for (int tick = 0; tick < 40; tick++) {
            assertEquals(tick % 10 == 0, SelectedEffectTraitModifier.isRefreshTick(tick));
        }
        assertEquals(38, SelectedEffectTraitModifier.EFFECT_DURATION_TICKS);
    }
}
