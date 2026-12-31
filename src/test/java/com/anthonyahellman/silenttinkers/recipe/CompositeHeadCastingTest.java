package com.anthonyahellman.silenttinkers.recipe;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.anthonyahellman.silenttinkers.recipe.CompositePickHeadCastingRecipe.Part.*;
class CompositeHeadCastingTest {
    @Test void allHeadPartsHaveUpstreamCostsAndUniqueSerializers() {
        assertEquals(8, values().length);
        assertEquals(8L, java.util.Arrays.stream(values()).map(p -> p.serializerId()).distinct().count());
        for (var p : new CompositePickHeadCastingRecipe.Part[]{PICK_HEAD, SMALL_AXE_HEAD, SMALL_BLADE, ADZE_HEAD}) assertEquals(2, p.ingots);
        for (var p : new CompositePickHeadCastingRecipe.Part[]{HAMMER_HEAD, BROAD_AXE_HEAD, BROAD_BLADE}) assertEquals(8, p.ingots);
        assertEquals(4, LARGE_PLATE.ingots);
    }
}
