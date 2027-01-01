package com.anthonyahellman.silenttinkers.modifier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CompositeStatScalingTest {
    @Test void deltasRespectRoleScaleIncludingNegativeAndZero() {
        assertEquals(99f, CompositeAlloyModifier.scaledDelta(100, 1, 1));
        assertEquals(49.5f, CompositeAlloyModifier.scaledDelta(100, 1, .5f));
        assertEquals(-.5f, CompositeAlloyModifier.scaledDelta(0, 1, .5f));
        assertEquals(0f, CompositeAlloyModifier.scaledDelta(100, 1, 0));
    }
}
