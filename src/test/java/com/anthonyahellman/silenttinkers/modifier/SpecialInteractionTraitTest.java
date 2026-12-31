package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpecialInteractionTraitTest {
    @Test
    void confettiCelebratesOnceEvenWhenBothHandsHaveTheTrait() {
        assertEquals(0, ConfettiModifier.rocketCount(false, false));
        assertEquals(3, ConfettiModifier.rocketCount(true, false));
        assertEquals(3, ConfettiModifier.rocketCount(false, true));
        assertEquals(3, ConfettiModifier.rocketCount(true, true));
    }

    @Test
    void jabberwockyRequiresEligibleDiamondOreAndRefusesSilkTouch() {
        assertTrue(JabberwockyModifier.shouldSpawn(true, true, false, 1, false));
        assertTrue(JabberwockyModifier.shouldSpawn(true, true, false, 4, false));
        assertFalse(JabberwockyModifier.shouldSpawn(false, true, false, 1, false));
        assertFalse(JabberwockyModifier.shouldSpawn(true, false, false, 1, false));
        assertFalse(JabberwockyModifier.shouldSpawn(true, true, true, 1, false));
        assertFalse(JabberwockyModifier.shouldSpawn(true, true, false, 0, false));
        assertFalse(JabberwockyModifier.shouldSpawn(true, true, false, 1, true));
        assertEquals(7, JabberwockyModifier.ANIMAL_COUNT);
    }
}
