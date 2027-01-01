package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class AncientModifierTest {
    @Test
    void originalXpControlsBonusButCurrentXpIsPreserved() {
        assertEquals(15, AncientModifier.addBonus(12, 12, 1));
        assertEquals(18, AncientModifier.addBonus(12, 12, 2));
        assertEquals(21, AncientModifier.addBonus(12, 12, 3));
        assertEquals(24, AncientModifier.addBonus(12, 12, 4));
        assertEquals(23, AncientModifier.addBonus(20, 12, 1));
        assertEquals(1, AncientModifier.addBonus(1, 1, 1));
    }

    @Test
    void zeroCancelledXpAndIntegerOverflowRemainSafe() {
        assertEquals(0, AncientModifier.addBonus(0, 20, 4));
        assertEquals(5, AncientModifier.addBonus(5, 0, 4));
        assertEquals(5, AncientModifier.addBonus(5, 5, -1));
        assertEquals(10, AncientModifier.addBonus(5, 5, Integer.MAX_VALUE));
        assertEquals(Integer.MAX_VALUE, AncientModifier.addBonus(Integer.MAX_VALUE, Integer.MAX_VALUE, 4));
    }
}
