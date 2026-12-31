package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static com.anthonyahellman.silenttinkers.modifier.BonusDropsTraitModifier.*;
import static org.junit.jupiter.api.Assertions.*;

class BonusDropsTraitModifierTest {
    @Test
    void stockChanceThresholdsAndBonusRoundingMatchAtEachLevel() {
        for (int level = 1; level <= 4; level++) {
            float goldChance = 0.15f * level;
            float imperialChance = 0.08f * level;
            assertEquals(2, Profile.GOLD_DIGGER.roll(3, level, true, () -> Math.nextDown(goldChance)));
            assertEquals(0, Profile.GOLD_DIGGER.roll(3, level, true, () -> goldChance));
            assertEquals(3, Profile.IMPERIAL.roll(3, level, true, () -> Math.nextDown(imperialChance)));
            assertEquals(0, Profile.IMPERIAL.roll(3, level, true, () -> imperialChance));
        }
        assertEquals(1, Profile.GOLD_DIGGER.roll(1, 1, true, () -> 0.0));
        assertEquals(1, Profile.GOLD_DIGGER.roll(2, 1, true, () -> 0.0));
        assertEquals(0, Profile.GOLD_DIGGER.roll(4, 8, true, () -> 0.7));
        assertEquals(0, Profile.IMPERIAL.roll(4, 8, true, () -> 0.4));
    }

    @Test
    void ineligibleDropsNeverRollAndBothProfilesUseTheSameOriginalCount() {
        AtomicInteger rolls = new AtomicInteger();
        var result = bonusCounts(3, 4, true, 4, true, () -> { rolls.incrementAndGet(); return 0.0; });
        assertArrayEquals(new int[]{2, 3}, result);
        assertEquals(2, rolls.get());
        assertArrayEquals(new int[]{0, 0}, bonusCounts(3, 4, false, 0, true, () -> {
            fail("Ineligible trait must not consume a random roll"); return 0.0;
        }));
        assertArrayEquals(new int[]{0, 0}, bonusCounts(0, 4, true, 4, true, () -> {
            fail("Empty loot must not consume a random roll"); return 0.0;
        }));
        assertArrayEquals(new int[]{0, 3}, bonusCounts(3, 4, true, 4, true,
                new java.util.function.DoubleSupplier() {
                    private int calls;
                    public double getAsDouble() { return calls++ == 0 ? 0.9 : 0.0; }
                }));
    }

    @Test
    void exactlyOneModifierIsResponsibleForProcessingBothProfiles() {
        assertTrue(isLeader(Profile.GOLD_DIGGER, 1, 4));
        assertFalse(isLeader(Profile.IMPERIAL, 1, 4));
        assertTrue(isLeader(Profile.IMPERIAL, 0, 4));
        assertFalse(isLeader(Profile.GOLD_DIGGER, 0, 4));
        assertFalse(isLeader(Profile.IMPERIAL, 0, 0));
        assertFalse(isLeader(Profile.GOLD_DIGGER, 0, 0));
    }
}
