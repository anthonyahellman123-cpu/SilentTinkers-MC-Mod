package com.anthonyahellman.silenttinkers.material;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class TraitAdapterPlanTest {
    @Test
    void pixieUsesCentralSupportedAdapterAtCompositionLevel() {
        for (int level = 1; level <= 4; level++) {
            TraitAdapterPlan.Decision decision = TraitAdapterPlan.create(
                    List.of(TraitAdapterPlan.PIXIE_TRAIT), level).get(0);

            assertEquals(TraitAdapterPlan.Status.SUPPORTED, decision.status());
            assertEquals(level, decision.contributionLevel());
            assertEquals(TraitAdapterPlan.PIXIE_MODIFIER, decision.targetModifier().orElseThrow());
        }
    }

    @Test
    void unknownBehaviorDoesNotBlockOrFabricateAnAdapter() {
        TraitAdapterPlan.Decision decision = TraitAdapterPlan.create(
                List.of(id("destiny:paracausal_burst")), 2).get(0);

        assertEquals(TraitAdapterPlan.Status.UNSUPPORTED, decision.status());
        assertTrue(decision.targetModifier().isEmpty());
    }

    @Test
    void partialMagneticMappingUsesCompositionLevel() {
        TraitAdapterPlan.Decision decision = TraitAdapterPlan.create(
                List.of(TraitAdapterPlan.MAGNETIC_TRAIT), 2).get(0);

        assertEquals(TraitAdapterPlan.Status.SUPPORTED, decision.status());
        assertEquals(TraitAdapterPlan.Kind.PARTIAL_EQUIVALENCE, decision.kind());
        assertEquals(TraitAdapterPlan.MAGNETIC_MODIFIER, decision.targetModifier().orElseThrow());
        assertEquals(2, decision.contributionLevel());
    }

    @Test
    void venomUsesBoundedCompositionLevelAndRequiresRegisteredModifier() {
        for (int level = 1; level <= 4; level++) {
            var decision = TraitAdapterPlan.create(List.of(TraitAdapterPlan.VENOM_TRAIT), level).get(0);
            assertEquals(TraitAdapterPlan.Status.SUPPORTED, decision.status());
            assertEquals(TraitAdapterPlan.Kind.PARTIAL_EQUIVALENCE, decision.kind());
            assertEquals(Map.of(TraitAdapterPlan.VENOM_MODIFIER, level),
                    TraitAdapterPlan.applications(List.of(decision), List.of()));
        }
        assertEquals(TraitAdapterPlan.Status.BELOW_THRESHOLD,
                TraitAdapterPlan.create(List.of(TraitAdapterPlan.VENOM_TRAIT), 0).get(0).status());
        assertEquals(TraitAdapterPlan.Status.TARGET_UNAVAILABLE,
                TraitAdapterPlan.create(List.of(TraitAdapterPlan.VENOM_TRAIT), 4, target -> false).get(0).status());
    }

    @Test
    void venomDoesNotStackAcrossCompositePartsOrReplaceNativeEntry() {
        var first = TraitAdapterPlan.create(List.of(TraitAdapterPlan.VENOM_TRAIT), 1).get(0);
        var second = TraitAdapterPlan.create(List.of(TraitAdapterPlan.VENOM_TRAIT), 3).get(0);
        assertEquals(Map.of(TraitAdapterPlan.VENOM_MODIFIER, 3),
                TraitAdapterPlan.applications(List.of(first, second), List.of()));
        assertTrue(TraitAdapterPlan.applications(List.of(first, second),
                List.of(TraitAdapterPlan.VENOM_MODIFIER)).isEmpty());
    }

    @Test
    void knownBehaviorWithoutAdapterIsExplicitlyUnsupported() {
        TraitAdapterPlan.Decision decision = TraitAdapterPlan.create(
                List.of(TraitAdapterPlan.WITHER_SKULL_TRAIT), 3).get(0);

        assertEquals(TraitAdapterPlan.Status.UNSUPPORTED, decision.status());
        assertEquals(TraitAdapterPlan.Kind.BEHAVIORAL, decision.kind());
        assertTrue(decision.targetModifier().isEmpty());
    }

    @Test
    void unavailableModifierTargetFailsClosed() {
        TraitAdapterPlan.Decision decision = TraitAdapterPlan.create(
                List.of(TraitAdapterPlan.MAGNETIC_TRAIT), 2, ignored -> false).get(0);

        assertEquals(TraitAdapterPlan.Status.TARGET_UNAVAILABLE, decision.status());
        assertTrue(decision.targetModifier().isEmpty());
    }

    @Test
    void duplicateSourceTraitDoesNotDuplicateApplication() {
        List<TraitAdapterPlan.Decision> decisions = TraitAdapterPlan.create(
                List.of(TraitAdapterPlan.MAGNETIC_TRAIT, TraitAdapterPlan.MAGNETIC_TRAIT), 2);

        assertEquals(1, decisions.size());
    }

    @Test
    void equivalentTargetsCollapseToHighestLevelIndependentOfOrder() {
        List<TraitAdapterPlan.Decision> lowerFirst = List.of(
                TraitAdapterPlan.create(List.of(TraitAdapterPlan.MAGNETIC_TRAIT), 1).get(0),
                TraitAdapterPlan.create(List.of(TraitAdapterPlan.MAGNETIC_TRAIT), 3).get(0));
        List<TraitAdapterPlan.Decision> higherFirst = List.of(lowerFirst.get(1), lowerFirst.get(0));

        Map<net.minecraft.resources.ResourceLocation, Integer> expected =
                Map.of(TraitAdapterPlan.MAGNETIC_MODIFIER, 3);
        assertEquals(expected, TraitAdapterPlan.applications(lowerFirst, List.of()));
        assertEquals(expected, TraitAdapterPlan.applications(higherFirst, List.of()));
        assertTrue(TraitAdapterPlan.applications(lowerFirst,
                List.of(TraitAdapterPlan.MAGNETIC_MODIFIER)).isEmpty());
    }

    @Test
    void belowThresholdTraitDoesNotProduceModifier() {
        TraitAdapterPlan.Decision decision = TraitAdapterPlan.create(
                List.of(TraitAdapterPlan.PIXIE_TRAIT), 0).get(0);

        assertEquals(TraitAdapterPlan.Status.BELOW_THRESHOLD, decision.status());
        assertTrue(decision.targetModifier().isEmpty());
    }

    @Test
    void fourQuarterMaterialsEachPlanAnIndependentLevelOneAdapter() {
        Map<net.minecraft.resources.ResourceLocation, Long> raw = new LinkedHashMap<>();
        raw.put(id("silentgear:iron"), 25L);
        raw.put(id("silentcompat:elementium"), 25L);
        raw.put(id("tinkers_advanced:antimony"), 25L);
        raw.put(id("iceandfire:dragonsteel_fire"), 25L);
        AlloyComposition composition = AlloyComposition.of(raw);

        List<TraitAdapterPlan.Decision> decisions = composition.ingredients().stream()
                .map(ingredient -> 100.0 * ingredient.units() / composition.totalUnits())
                .map(percent -> TraitContributionLevel.forPercent(percent,
                        new com.anthonyahellman.silenttinkers.config.TraitThresholds(25, 50, 75)))
                .flatMap(level -> TraitAdapterPlan.create(List.of(TraitAdapterPlan.PIXIE_TRAIT), level).stream())
                .toList();

        assertEquals(4, decisions.size());
        assertTrue(decisions.stream().allMatch(decision -> decision.contributionLevel() == 1));
        assertTrue(decisions.stream().allMatch(decision -> decision.status() == TraitAdapterPlan.Status.SUPPORTED));
    }

    @Test
    void repeatedAdapterProcessingIsStable() {
        List<TraitAdapterPlan.Decision> first = TraitAdapterPlan.create(
                List.of(TraitAdapterPlan.PIXIE_TRAIT, id("destiny:paracausal_burst")), 3);
        assertEquals(first, TraitAdapterPlan.create(
                List.of(TraitAdapterPlan.PIXIE_TRAIT, id("destiny:paracausal_burst")), 3));
    }

    @Test
    void missingPixieDependencyIsNotReportedAsSupported() {
        var decision = TraitAdapterPlan.create(List.of(TraitAdapterPlan.PIXIE_TRAIT), 4,
                target -> !target.equals(TraitAdapterPlan.PIXIE_MODIFIER)).get(0);
        assertEquals(TraitAdapterPlan.Status.TARGET_UNAVAILABLE, decision.status());
        assertTrue(TraitAdapterPlan.applications(List.of(decision), List.of()).isEmpty());
    }

    @Test
    void multipleCompositePlansCollapseAndRespectNativeOverlap() {
        var first = TraitAdapterPlan.create(List.of(TraitAdapterPlan.PIXIE_TRAIT, TraitAdapterPlan.MAGNETIC_TRAIT), 2);
        var second = TraitAdapterPlan.create(List.of(TraitAdapterPlan.PIXIE_TRAIT), 4);
        var combined = new java.util.ArrayList<>(first);
        combined.addAll(second);
        assertEquals(Map.of(TraitAdapterPlan.PIXIE_MODIFIER, 4),
                TraitAdapterPlan.applications(combined, List.of(TraitAdapterPlan.MAGNETIC_MODIFIER)));
        java.util.Collections.reverse(combined);
        assertEquals(Map.of(TraitAdapterPlan.PIXIE_MODIFIER, 4),
                TraitAdapterPlan.applications(combined, List.of(TraitAdapterPlan.MAGNETIC_MODIFIER)));
    }

    @Test
    void applicationOrderIsStableAcrossInputOrder() {
        var decisions = TraitAdapterPlan.create(List.of(TraitAdapterPlan.PIXIE_TRAIT, TraitAdapterPlan.MAGNETIC_TRAIT), 2);
        assertEquals(List.of(TraitAdapterPlan.PIXIE_MODIFIER, TraitAdapterPlan.MAGNETIC_MODIFIER),
                List.copyOf(TraitAdapterPlan.applications(decisions, List.of()).keySet()));
    }


    @Test
    void durabilityAndRepairAdaptersHonorThresholdsAvailabilityAndLevelCap() {
        List<String> names = List.of("bending", "brittle", "flexible", "malleable", "sturdy",
                "renew", "stellar", "indestructible");
        for (String name : names) {
            var source = id("silentgear:" + name);
            var target = id("silenttinkers:" + name);
            assertEquals(TraitAdapterPlan.Status.BELOW_THRESHOLD,
                    TraitAdapterPlan.create(List.of(source), 0).get(0).status());
            assertEquals(TraitAdapterPlan.Status.TARGET_UNAVAILABLE,
                    TraitAdapterPlan.create(List.of(source), 4, ignored -> false).get(0).status());
            for (int level = 1; level <= 4; level++) {
                var decision = TraitAdapterPlan.create(List.of(source), level).get(0);
                assertEquals(TraitAdapterPlan.Status.SUPPORTED, decision.status());
                assertEquals(TraitAdapterPlan.Kind.PARTIAL_EQUIVALENCE, decision.kind());
                assertEquals(target, decision.targetModifier().orElseThrow());
                assertEquals(Map.of(target, name.equals("indestructible") ? 1 : level),
                        TraitAdapterPlan.applications(List.of(decision), List.of()));
            }
        }
    }

    @Test
    void eachConflictingWearPairCancelsEqualLevelsAndRetainsOnlyTheDifference() {
        List<List<String>> pairs = List.of(List.of("bending", "flexible"),
                List.of("brittle", "malleable"), List.of("brittle", "sturdy"));
        for (var pair : pairs) {
            String first = pair.get(0);
            String second = pair.get(1);
            assertTrue(TraitAdapterPlan.applications(List.of(adapter(first, 2), adapter(second, 2)),
                    List.of()).isEmpty());
            assertEquals(Map.of(id("silenttinkers:" + first), 2),
                    TraitAdapterPlan.applications(List.of(adapter(first, 4), adapter(second, 2)), List.of()));
            assertEquals(Map.of(id("silenttinkers:" + second), 2),
                    TraitAdapterPlan.applications(List.of(adapter(first, 2), adapter(second, 4)), List.of()));
        }
    }

    @Test
    void cancellationIsDeterministicAcrossCompositePartsAndDoesNotSpendSameLevelTwice() {
        var combined = new java.util.ArrayList<>(List.of(adapter("brittle", 4), adapter("brittle", 1),
                adapter("malleable", 3), adapter("sturdy", 2), adapter("renew", 3), adapter("renew", 1),
                adapter("stellar", 2), adapter("venom", 4)));
        var expected = Map.of(TraitAdapterPlan.STURDY_MODIFIER, 1, TraitAdapterPlan.RENEW_MODIFIER, 3,
                TraitAdapterPlan.STELLAR_MODIFIER, 2, TraitAdapterPlan.VENOM_MODIFIER, 4);
        assertEquals(expected, TraitAdapterPlan.applications(combined, List.of()));
        java.util.Collections.reverse(combined);
        assertEquals(expected, TraitAdapterPlan.applications(combined, List.of()));
    }

    @Test
    void cancelledOrExcludedAdapterCannotRewriteNativeTrait() {
        var decisions = List.of(adapter("brittle", 3), adapter("sturdy", 4));
        assertEquals(Map.of(TraitAdapterPlan.STURDY_MODIFIER, 4),
                TraitAdapterPlan.applications(decisions, List.of(TraitAdapterPlan.BRITTLE_MODIFIER)));
        assertEquals(Map.of(TraitAdapterPlan.BRITTLE_MODIFIER, 3),
                TraitAdapterPlan.applications(decisions, List.of(TraitAdapterPlan.STURDY_MODIFIER)));
    }

    @Test
    void anUnavailableOrBelowThresholdOppositeCannotCancelAnEligibleAdapter() {
        var sturdy = adapter("sturdy", 3);
        var unavailable = TraitAdapterPlan.create(List.of(id("silentgear:brittle")), 4, target -> false).get(0);
        var belowThreshold = TraitAdapterPlan.create(List.of(id("silentgear:brittle")), 0).get(0);
        assertEquals(Map.of(TraitAdapterPlan.STURDY_MODIFIER, 3),
                TraitAdapterPlan.applications(List.of(sturdy, unavailable, belowThreshold), List.of()));
    }


    @Test
    void combatMiningAndEnchantmentsHaveExplicitTargetsAndCaps() {
        for (String name : List.of("holy", "chilled", "adamant", "aquatic", "greedy",
                "lustrous", "ancient", "fiery", "silky")) {
            var target = id((name.equals("silky") ? "tconstruct:" : "silenttinkers:") + name);
            assertEquals(TraitAdapterPlan.Status.BELOW_THRESHOLD, adapter(name, 0).status());
            assertEquals(TraitAdapterPlan.Status.TARGET_UNAVAILABLE,
                    TraitAdapterPlan.create(List.of(id("silentgear:" + name)), 4, ignored -> false).get(0).status());
            for (int level = 1; level <= 4; level++) {
                var decision = adapter(name, level);
                assertEquals(TraitAdapterPlan.Status.SUPPORTED, decision.status());
                assertEquals(target, decision.targetModifier().orElseThrow());
                int cap = name.equals("silky") ? 1 : name.equals("fiery") ? 2 : 4;
                assertEquals(Map.of(target, Math.min(cap, level)),
                        TraitAdapterPlan.applications(List.of(decision), List.of()));
            }
        }
    }

    @Test
    void roleFiltersSeparateWeaponsFromHarvestToolsAndKeepExistingAdapters() {
        for (var target : List.of(TraitAdapterPlan.HOLY_MODIFIER, TraitAdapterPlan.CHILLED_MODIFIER,
                TraitAdapterPlan.FIERY_MODIFIER)) {
            assertTrue(TraitAdapterPlan.isToolApplicable(target, true, true, false));
            assertTrue(!TraitAdapterPlan.isToolApplicable(target, true, false, true));
        }
        for (var target : List.of(TraitAdapterPlan.GREEDY_MODIFIER, TraitAdapterPlan.LUSTROUS_MODIFIER,
                TraitAdapterPlan.SILKY_MODIFIER)) {
            assertTrue(TraitAdapterPlan.isToolApplicable(target, true, false, true));
            assertTrue(!TraitAdapterPlan.isToolApplicable(target, true, true, false));
        }
        assertTrue(TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.ADAMANT_MODIFIER, true, false, true));
        assertTrue(TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.AQUATIC_MODIFIER, true, false, true));
        assertTrue(!TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.ADAMANT_MODIFIER, false, false, true));
        assertTrue(TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.ANCIENT_MODIFIER, true, false, false));
        assertTrue(TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.ANCIENT_MODIFIER, false, false, true));
        assertTrue(!TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.ANCIENT_MODIFIER, false, false, false));
        assertTrue(TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.PIXIE_MODIFIER, false, false, false));
    }

    @Test
    void silkyCannotOverrideNativeLuckOrDuplicateSilkAndFieryCapsAcrossParts() {
        var decisions = List.of(adapter("silky", 4), adapter("silky", 2),
                adapter("fiery", 4), adapter("fiery", 1));
        assertEquals(Map.of(TraitAdapterPlan.SILKY_MODIFIER, 1, TraitAdapterPlan.FIERY_MODIFIER, 2),
                TraitAdapterPlan.applications(decisions, List.of()));
        assertEquals(Map.of(TraitAdapterPlan.FIERY_MODIFIER, 2),
                TraitAdapterPlan.applications(decisions, List.of(TraitAdapterPlan.LUCK_MODIFIER)));
        assertEquals(Map.of(TraitAdapterPlan.FIERY_MODIFIER, 2),
                TraitAdapterPlan.applications(decisions, List.of(TraitAdapterPlan.SILKY_MODIFIER)));
    }

    @Test
    void bonusLootAndHeldAttributesRespectAvailabilityRolesAndCancellation() {
        for (String name : List.of("gold_digger", "imperial", "lucky", "cursed", "reach", "swift_swim")) {
            var target = id("silenttinkers:" + name);
            assertEquals(TraitAdapterPlan.Status.BELOW_THRESHOLD, adapter(name, 0).status());
            assertEquals(TraitAdapterPlan.Status.TARGET_UNAVAILABLE,
                    TraitAdapterPlan.create(List.of(id("silentgear:" + name)), 4, ignored -> false).get(0).status());
            for (int level = 1; level <= 4; level++) {
                var decision = adapter(name, level);
                assertEquals(TraitAdapterPlan.Status.SUPPORTED, decision.status());
                assertEquals(Map.of(target, level), TraitAdapterPlan.applications(List.of(decision), List.of()));
                assertTrue(TraitAdapterPlan.applications(List.of(decision), List.of(target)).isEmpty());
            }
        }
        for (var target : List.of(TraitAdapterPlan.GOLD_DIGGER_MODIFIER, TraitAdapterPlan.IMPERIAL_MODIFIER)) {
            assertTrue(TraitAdapterPlan.isToolApplicable(target, true, false, true));
            assertTrue(!TraitAdapterPlan.isToolApplicable(target, true, true, false));
        }
        assertTrue(TraitAdapterPlan.applications(List.of(adapter("lucky", 2), adapter("cursed", 2)),
                List.of()).isEmpty());
        assertEquals(Map.of(TraitAdapterPlan.CURSED_MODIFIER, 1),
                TraitAdapterPlan.applications(List.of(adapter("lucky", 2), adapter("cursed", 3)), List.of()));
        assertEquals(Map.of(TraitAdapterPlan.LUCKY_MODIFIER, 3),
                TraitAdapterPlan.applications(List.of(adapter("lucky", 4), adapter("cursed", 1),
                        adapter("lucky", 2)), List.of()));
        assertEquals(Map.of(TraitAdapterPlan.LUCKY_MODIFIER, 4),
                TraitAdapterPlan.applications(List.of(adapter("lucky", 4), adapter("cursed", 1)),
                        List.of(TraitAdapterPlan.CURSED_MODIFIER)));
        // Generic luck is not the native Tinkers fortune/looting modifier.
        assertEquals(Map.of(TraitAdapterPlan.LUCKY_MODIFIER, 4),
                TraitAdapterPlan.applications(List.of(adapter("lucky", 4)), List.of(TraitAdapterPlan.LUCK_MODIFIER)));
    }

    @Test
    void selectedEffectsAndSpecialInteractionsHonorContributionCapsAndNativeExclusions() {
        for (String name : List.of("cure_poison", "cure_wither", "mighty", "confetti", "jabberwocky")) {
            var target = id("silenttinkers:" + name);
            assertEquals(TraitAdapterPlan.Status.BELOW_THRESHOLD, adapter(name, 0).status());
            assertEquals(TraitAdapterPlan.Status.TARGET_UNAVAILABLE,
                    TraitAdapterPlan.create(List.of(id("silentgear:" + name)), 4, ignored -> false).get(0).status());
            for (int level = 1; level <= 4; level++) {
                var decision = adapter(name, level);
                assertEquals(TraitAdapterPlan.Status.SUPPORTED, decision.status());
                int cap = name.startsWith("cure_") || name.equals("jabberwocky") ? 1 : 4;
                assertEquals(Map.of(target, Math.min(level, cap)),
                        TraitAdapterPlan.applications(List.of(decision, adapter(name, 1)), List.of()));
                assertTrue(TraitAdapterPlan.applications(List.of(decision), List.of(target)).isEmpty());
            }
        }
        assertTrue(TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.CONFETTI_MODIFIER, true, true, false));
        assertTrue(!TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.CONFETTI_MODIFIER, true, false, true));
        assertTrue(TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.JABBERWOCKY_MODIFIER, true, false, true));
        assertTrue(!TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.JABBERWOCKY_MODIFIER, true, true, false));
        assertTrue(TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.MIGHTY_MODIFIER, true, true, false));
        assertTrue(TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.MIGHTY_MODIFIER, false, false, true));
        assertTrue(!TraitAdapterPlan.isToolApplicable(TraitAdapterPlan.MIGHTY_MODIFIER, false, false, false));
        for (var cure : List.of(TraitAdapterPlan.CURE_POISON_MODIFIER, TraitAdapterPlan.CURE_WITHER_MODIFIER)) {
            assertTrue(TraitAdapterPlan.isToolApplicable(cure, true, true, false));
            assertTrue(TraitAdapterPlan.isToolApplicable(cure, false, false, true));
        }
    }

    @Test
    void placementTraitsAreSingleLevelAndNeverLeakOutsideToolRoles() {
        for (String name : List.of("crackler", "floatstoner", "ignite", "racker",
                "refractive", "terminus", "vulcan", "road_maker")) {
            var target = id("silenttinkers:" + name);
            assertEquals(TraitAdapterPlan.Status.BELOW_THRESHOLD, adapter(name, 0).status());
            assertEquals(TraitAdapterPlan.Status.TARGET_UNAVAILABLE,
                    TraitAdapterPlan.create(List.of(id("silentgear:" + name)), 4, ignored -> false).get(0).status());
            for (int level = 1; level <= 4; level++) {
                var decision = adapter(name, level);
                assertEquals(TraitAdapterPlan.Status.SUPPORTED, decision.status());
                assertEquals(Map.of(target, 1), TraitAdapterPlan.applications(List.of(decision, adapter(name, 1)), List.of()));
                assertTrue(TraitAdapterPlan.applications(List.of(decision), List.of(target)).isEmpty());
            }
            assertTrue(TraitAdapterPlan.isToolApplicable(target, true, true, false));
            assertTrue(TraitAdapterPlan.isToolApplicable(target, false, false, true));
            assertTrue(!TraitAdapterPlan.isToolApplicable(target, false, false, false));
        }
    }

    private static TraitAdapterPlan.Decision adapter(String name, int level) {
        return TraitAdapterPlan.create(List.of(id("silentgear:" + name)), level).get(0);
    }

    private static net.minecraft.resources.ResourceLocation id(String value) {
        return new net.minecraft.resources.ResourceLocation(value);
    }

    @Test
    void magmaticCapsAndNeverOverridesCompetingLootModifiers() {
        var target = TraitAdapterPlan.MAGMATIC_MODIFIER;
        var decisions = List.of(adapter("magmatic", 4));
        assertEquals(1, TraitAdapterPlan.applications(decisions, List.of()).get(target).intValue());
        for (var conflict : List.of(TraitAdapterPlan.LUCK_MODIFIER, TraitAdapterPlan.SILKY_MODIFIER,
                TraitAdapterPlan.AUTOSMELT_MODIFIER, TraitAdapterPlan.GOLD_DIGGER_MODIFIER,
                TraitAdapterPlan.IMPERIAL_MODIFIER)) {
            assertFalse(TraitAdapterPlan.applications(decisions, List.of(conflict)).containsKey(target));
        }
        assertFalse(TraitAdapterPlan.applications(List.of(adapter("magmatic", 4), adapter("silky", 1)),
                List.of()).containsKey(target));
        assertFalse(TraitAdapterPlan.isToolApplicable(target, true, true, false));
        assertTrue(TraitAdapterPlan.isToolApplicable(target, false, false, true));
    }
    @Test void fireproofIsSingleLevelAndDoesNotDuplicateNativeTarget() {
        var decisions = List.of(adapter("fireproof", 4));
        var target = TraitAdapterPlan.FIREPROOF_MODIFIER;
        assertEquals(Map.of(target, 1), TraitAdapterPlan.applications(decisions, List.of()));
        assertTrue(TraitAdapterPlan.applications(decisions, List.of(target)).isEmpty());
    }
}
