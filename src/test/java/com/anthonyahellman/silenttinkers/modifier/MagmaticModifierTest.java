package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MagmaticModifierTest {
    @Test void excludesBrokenWrongRoleAndConflictingLoot() {
        assertTrue(MagmaticModifier.canSmelt(false,true,1,false,false,false));
        assertFalse(MagmaticModifier.canSmelt(true,true,1,false,false,false));
        assertFalse(MagmaticModifier.canSmelt(false,false,1,false,false,false));
        assertFalse(MagmaticModifier.canSmelt(false,true,0,false,false,false));
        assertFalse(MagmaticModifier.canSmelt(false,true,1,true,false,false));
        assertFalse(MagmaticModifier.canSmelt(false,true,1,false,true,false));
        assertFalse(MagmaticModifier.canSmelt(false,true,1,false,false,true));
    }
    @Test void countsUseRecipeRatioNotAnExtraDropRoll() {
        assertEquals(12, MagmaticModifier.scaledCount(6,2));
        assertEquals(6, MagmaticModifier.scaledCount(6,1));
        assertEquals(0, MagmaticModifier.scaledCount(0,1));
        assertEquals(0, MagmaticModifier.scaledCount(Integer.MAX_VALUE,2));
    }
}
