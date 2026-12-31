package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class IndestructibleModifierTest {
    @Test
    void anyPositiveLevelCancelsNormalDurabilityLossButNotRepair() {
        assertEquals(0, IndestructibleModifier.cancelDamage(1, 1));
        assertEquals(0, IndestructibleModifier.cancelDamage(Integer.MAX_VALUE, 1));
        assertEquals(0, IndestructibleModifier.cancelDamage(20, 4));
        assertEquals(20, IndestructibleModifier.cancelDamage(20, 0));
        assertEquals(0, IndestructibleModifier.cancelDamage(0, 1));
        assertEquals(-4, IndestructibleModifier.cancelDamage(-4, 1));
    }
}
