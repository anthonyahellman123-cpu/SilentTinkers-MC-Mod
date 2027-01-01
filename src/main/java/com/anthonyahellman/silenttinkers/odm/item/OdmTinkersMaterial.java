package com.anthonyahellman.silenttinkers.odm.item;

import com.anthonyahellman.silenttinkers.material.AlloyComposition;
import com.anthonyahellman.silenttinkers.material.AlloyStatSnapshot;
import com.anthonyahellman.silenttinkers.material.AlloyVariantCodec;

import java.util.Optional;
import java.util.function.Function;

/** Shared stat policy for native Tinkers head materials and encoded Silent Tinkers alloys.
 * No registry access: the caller validates the actual material and stat type. */
final class OdmTinkersMaterial {
    private OdmTinkersMaterial() {}

    static Optional<OdmMaterialStats> composite(String variant, Function<AlloyComposition, int[]> movementTraits) {
        try {
            AlloyComposition composition = AlloyVariantCodec.decode(variant);
            return AlloyVariantCodec.decodeStats(variant).flatMap(stats -> evaluated(composition, stats, movementTraits));
        } catch (RuntimeException ex) {
            return Optional.empty(); // invalid/missing payload must not resolve to the placeholder material
        }
    }

    static Optional<OdmMaterialStats> evaluated(AlloyComposition composition, AlloyStatSnapshot stats,
                                                Function<AlloyComposition, int[]> movementTraits) {
        if (!(stats.durability() > 0)) return Optional.empty();
        int[] traits = movementTraits.apply(composition);
        return Optional.of(OdmMaterialStats.fromGear(stats.durability(),
                15 + 4 * Math.log(Math.max(1, stats.durability() / 250)), 4, 1,
                traits[0], traits[1], traits[2]));
    }

    static Optional<OdmMaterialStats> nativeHead(String materialId, double durability) {
        if (!Double.isFinite(durability) || durability <= 0) return Optional.empty();
        if (materialId.equals("tconstruct:wood")) return Optional.of(OdmMaterialStats.WOOD);
        if (materialId.equals("tconstruct:iron")) return Optional.of(OdmMaterialStats.IRON);
        return specialMaterial(materialId).or(() -> Optional.of(
                OdmMaterialStats.fromGear(durability, 15, 4, 1, 0, 0, 0)));
    }

    /** One balance table for ingots and their corresponding native material identities. */
    static Optional<OdmMaterialStats> specialMaterial(String id) {
        return switch (id) {
            case "allthemodium:allthemodium" -> Optional.of(new OdmMaterialStats(6000, 13, 5, 96, 1.55, 1.35, 4.6, 16000, 1.4, 0, 0));
            case "allthemodium:vibranium" -> Optional.of(new OdmMaterialStats(12000, 16, 7, 108, 1.8, 1.55, 4.9, 24000, 1.65, 0, 0));
            case "allthemodium:unobtainium" -> Optional.of(new OdmMaterialStats(24000, 20, 10, 120, 2, 1.8, 5.2, 40000, 2, 0, 0));
            case "iceandfire:dragonsteel_fire", "iceandfire:dragonsteel_ice", "iceandfire:dragonsteel_lightning" ->
                    Optional.of(new OdmMaterialStats(3500, 10, 4, 90, 1.5, 1.4, 4.5, 12000, 1.3, 0, 0));
            default -> Optional.empty();
        };
    }

    static Optional<OdmMaterialStats> specialIngot(String itemId) {
        return itemId.endsWith("_ingot")
                ? specialMaterial(itemId.substring(0, itemId.length() - "_ingot".length()))
                : Optional.empty();
    }
}
