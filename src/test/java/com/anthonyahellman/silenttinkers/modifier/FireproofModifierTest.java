package com.anthonyahellman.silenttinkers.modifier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FireproofModifierTest {
    @Test void onlyFireDamageToTraitBearingToolsIsBlocked() {
        assertTrue(FireproofModifier.protects(true, true, 1));
        assertFalse(FireproofModifier.protects(false, true, 1));
        assertFalse(FireproofModifier.protects(true, false, 1));
        assertFalse(FireproofModifier.protects(true, true, 0));
    }
}
