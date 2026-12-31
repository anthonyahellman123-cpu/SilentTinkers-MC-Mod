package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class FieryModifierTest {
    @Test
    void defaultFireAspectDurationAndMaximumLevel() {
        assertEquals(0, FieryModifier.fireSeconds(-1));
        assertEquals(0, FieryModifier.fireSeconds(0));
        assertEquals(4, FieryModifier.fireSeconds(1));
        assertEquals(8, FieryModifier.fireSeconds(2));
        assertEquals(8, FieryModifier.fireSeconds(3));
        assertEquals(8, FieryModifier.fireSeconds(Integer.MAX_VALUE));
    }
}
