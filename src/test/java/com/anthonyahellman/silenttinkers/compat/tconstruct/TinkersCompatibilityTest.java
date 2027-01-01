package com.anthonyahellman.silenttinkers.compat.tconstruct;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

import static org.junit.jupiter.api.Assertions.*;

public class TinkersCompatibilityTest {
    public static class LegacyContext {}
    public record NewContext(boolean isProjectile) {}
    public static class FaultyContext {
        public boolean isProjectile() { throw new IllegalStateException("broken context"); }
    }
    public static class UnexpectedContext {
        public String isProjectile() { return "unknown"; }
    }

    @Test void legacyMeleeAndNewerProjectileExclusion() {
        assertFalse(TinkersCompatibility.projectileCheck(LegacyContext.class).test(new LegacyContext()));
        var newerCheck = TinkersCompatibility.projectileCheck(NewContext.class);
        assertFalse(newerCheck.test(new NewContext(false)));
        assertTrue(newerCheck.test(new NewContext(true)));
        assertTrue(TinkersCompatibility.projectileCheck(FaultyContext.class).test(new FaultyContext()));
        assertTrue(TinkersCompatibility.projectileCheck(UnexpectedContext.class).test(new UnexpectedContext()));
        // Exercise the real dependency's method discovery on both CI profiles.
        assertNotNull(TinkersCompatibility.projectileCheck(ToolAttackContext.class));
    }

    @Test void chargedMaterialReplacesOnlyMaterialTagAndDoesNotMutateOriginal() {
        CompoundTag original = new CompoundTag();
        original.putString(IMaterialItem.MATERIAL_TAG, "silenttinkers:composite_alloy#old");
        original.putInt("OtherModValue", 42);
        CompoundTag nested = new CompoundTag();
        nested.putInt("value", 17);
        original.put("OtherModData", nested);
        MaterialVariantId charged = MaterialVariantId.create(new MaterialId("silenttinkers", "composite_alloy"), "charged");
        CompoundTag result = TinkersCompatibility.withMaterialTag(original, charged);
        assertEquals(charged.toString(), result.getString(IMaterialItem.MATERIAL_TAG));
        assertEquals("silenttinkers:composite_alloy#old", original.getString(IMaterialItem.MATERIAL_TAG));
        assertEquals(42, result.getInt("OtherModValue"));
        result.getCompound("OtherModData").putInt("value", 99);
        assertEquals(17, original.getCompound("OtherModData").getInt("value"));
        assertEquals(charged.toString(), TinkersCompatibility.withMaterialTag(null, charged).getString(IMaterialItem.MATERIAL_TAG));
    }
}
