package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;

import static com.anthonyahellman.silenttinkers.modifier.RepairTraitModifier.Profile.RENEW;
import static com.anthonyahellman.silenttinkers.modifier.RepairTraitModifier.Profile.STELLAR;
import static org.junit.jupiter.api.Assertions.*;

final class RepairTraitModifierTest {
    @Test
    void renewScalesChanceAndAmountButStellarOnlyScalesChance() {
        for (int level = 1; level <= 4; level++) {
            assertEquals(18 * level, RENEW.chancePermille(level));
            assertEquals(20 * level, STELLAR.chancePermille(level));
            assertEquals(level, RENEW.repairAmount(100, level, 18 * level - 1));
            assertEquals(1, STELLAR.repairAmount(100, level, 20 * level - 1));
            assertEquals(0, RENEW.repairAmount(100, level, 18 * level));
            assertEquals(0, STELLAR.repairAmount(100, level, 20 * level));
        }
    }

    @Test
    void repairsNeverExceedExistingDamageAndInvalidLevelsCannotRepair() {
        for (var profile : RepairTraitModifier.Profile.values()) {
            assertEquals(0, profile.repairAmount(0, 4, 0));
            assertEquals(0, profile.repairAmount(-3, 4, 0));
            assertEquals(0, profile.repairAmount(100, 0, 0));
            assertEquals(0, profile.repairAmount(100, -1, 0));
            assertEquals(0, profile.repairAmount(100, 4, -1));
            assertEquals(1, profile.repairAmount(1, 4, 0));
            assertEquals(profile.chancePermille(4), profile.chancePermille(Integer.MAX_VALUE));
        }
        assertEquals(2, RENEW.repairAmount(2, 4, 0));
        assertEquals(4, RENEW.repairAmount(100, Integer.MAX_VALUE, 0));
        assertEquals(1, STELLAR.repairAmount(100, Integer.MAX_VALUE, 0));
    }

    @Test
    void cadenceIsOncePerTwentyTicks() {
        for (int tick = 1; tick <= 1200; tick++) {
            assertEquals(tick % 20 == 0, RepairTraitModifier.isRepairTick(tick));
        }
    }
}
