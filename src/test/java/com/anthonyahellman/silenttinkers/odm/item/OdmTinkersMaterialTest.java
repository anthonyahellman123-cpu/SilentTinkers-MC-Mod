package com.anthonyahellman.silenttinkers.odm.item;

import com.anthonyahellman.silenttinkers.material.AlloyComposition;
import com.anthonyahellman.silenttinkers.material.AlloyStatSnapshot;
import com.anthonyahellman.silenttinkers.material.AlloyVariantCodec;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OdmTinkersMaterialTest {
    private static final ResourceLocation MATERIAL = new ResourceLocation("silentgear", "iron");
    private static final AlloyComposition COMPOSITION = AlloyComposition.of(Map.of(MATERIAL, 2L));
    private static AlloyStatSnapshot stats(float durability) {
        return new AlloyStatSnapshot(durability, 6, 3, 1, new ResourceLocation("minecraft", "iron"));
    }

    @Test void encodedPartUsesCanonicalStatsAndCompositionWithoutOuterNbt() {
        String variant = AlloyVariantCodec.encode(COMPOSITION, 3, Optional.of(stats(1250)));
        var result = OdmTinkersMaterial.composite(variant, decoded -> {
            assertEquals(COMPOSITION.fingerprint(), decoded.fingerprint());
            return new int[]{4, 1, 2};
        }).orElseThrow();
        assertEquals(OdmTinkersMaterial.evaluated(COMPOSITION, stats(1250), c -> new int[]{4, 1, 2}).orElseThrow(), result);
        assertEquals(1440, result.durability());
        assertEquals(.015, result.movementBonus(), .00001);
        assertEquals(.01, result.accelerationBonus(), .00001);
    }

    @Test void invalidMissingOrZeroSnapshotCannotTurnPlaceholderIntoRealMaterial() {
        for (String variant : new String[]{"", "v1.bad", AlloyVariantCodec.encode(COMPOSITION),
                AlloyVariantCodec.encode(COMPOSITION, 0, Optional.of(stats(0)))}) {
            assertTrue(OdmTinkersMaterial.composite(variant, c -> fail("invalid variants must not evaluate traits")).isEmpty());
        }
    }

    @Test void nativeHeadMaterialRequiresPositiveFiniteDurabilityAndPreservesKnownTiers() {
        assertEquals(OdmMaterialStats.IRON, OdmTinkersMaterial.nativeHead("tconstruct:iron", 250).orElseThrow());
        assertEquals(OdmMaterialStats.WOOD, OdmTinkersMaterial.nativeHead("tconstruct:wood", 35).orElseThrow());
        assertTrue(OdmTinkersMaterial.nativeHead("tconstruct:iron", 0).isEmpty());
        assertTrue(OdmTinkersMaterial.nativeHead("tconstruct:iron", Double.NaN).isEmpty());
        assertTrue(OdmTinkersMaterial.nativeHead("tconstruct:iron", Double.POSITIVE_INFINITY).isEmpty());
        assertEquals(576, OdmTinkersMaterial.nativeHead("example:steel", 500).orElseThrow().durability());
    }

    @Test void rawAndCastAtmMaterialUseSameIntentionalBalance() {
        for (String material : new String[]{"allthemodium:allthemodium", "allthemodium:vibranium", "allthemodium:unobtainium", "iceandfire:dragonsteel_fire"}) {
            assertEquals(OdmTinkersMaterial.specialIngot(material + "_ingot").orElseThrow(),
                    OdmTinkersMaterial.nativeHead(material, 5500).orElseThrow());
        }
        assertTrue(OdmTinkersMaterial.specialIngot("example:unobtainium_ingot").isEmpty());
        assertTrue(OdmTinkersMaterial.specialIngot("allthemodium:unobtainium_nugget").isEmpty());
    }
}
