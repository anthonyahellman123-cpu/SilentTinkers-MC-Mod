package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;

import static com.anthonyahellman.silenttinkers.modifier.ConditionalDamageTraitModifier.Profile.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class ConditionalDamageTraitModifierTest {
    @Test
    void eachDamageProfileUsesItsOwnTargetPredicate() {
        for (int level = 1; level <= 4; level++) {
            assertEquals(2f * level, HOLY.bonus(level, true, false, 20, false));
            assertEquals(2f * level, CHILLED.bonus(level, false, true, 20, false));
            assertEquals(2f * level, ADAMANT.bonus(level, false, false, 21.01f, false));
            assertEquals(2f * level, AQUATIC.bonus(level, false, false, 20, true));
            for (var profile : ConditionalDamageTraitModifier.Profile.values()) {
                assertEquals(0f, profile.bonus(level, false, false, 21, false));
            }
        }
    }

    @Test
    void capsAndOverlappingConditionsAreIndependent() {
        for (var profile : ConditionalDamageTraitModifier.Profile.values()) {
            assertEquals(8f, profile.bonus(Integer.MAX_VALUE, true, true, 100, true));
            assertEquals(0f, profile.bonus(0, true, true, 100, true));
            assertEquals(0f, profile.bonus(-1, true, true, 100, true));
        }
        assertEquals(0f, HOLY.bonus(4, false, true, 100, true));
        assertEquals(0f, CHILLED.bonus(4, true, false, 100, true));
    }
}
