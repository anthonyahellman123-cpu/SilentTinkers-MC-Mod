package com.anthonyahellman.silenttinkers.material;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/** Central Silent Gear trait-to-Tinkers adapter catalog and pure planning boundary. */
public final class TraitAdapterPlan {
    public static final ResourceLocation PIXIE_TRAIT = id("silentcompat", "pixie");
    public static final ResourceLocation PIXIE_MODIFIER = id("silenttinkers", "pixie");
    public static final ResourceLocation MAGNETIC_TRAIT = id("silentgear", "magnetic");
    public static final ResourceLocation MAGNETIC_MODIFIER = id("tconstruct", "magnetic");
    public static final ResourceLocation VENOM_TRAIT = id("silentgear", "venom");
    public static final ResourceLocation VENOM_MODIFIER = id("silenttinkers", "venom");
    public static final ResourceLocation BENDING_MODIFIER = id("silenttinkers", "bending");
    public static final ResourceLocation BRITTLE_MODIFIER = id("silenttinkers", "brittle");
    public static final ResourceLocation FLEXIBLE_MODIFIER = id("silenttinkers", "flexible");
    public static final ResourceLocation MALLEABLE_MODIFIER = id("silenttinkers", "malleable");
    public static final ResourceLocation STURDY_MODIFIER = id("silenttinkers", "sturdy");
    public static final ResourceLocation RENEW_MODIFIER = id("silenttinkers", "renew");
    public static final ResourceLocation STELLAR_MODIFIER = id("silenttinkers", "stellar");
    public static final ResourceLocation INDESTRUCTIBLE_MODIFIER = id("silenttinkers", "indestructible");
    public static final ResourceLocation WITHER_SKULL_TRAIT = id("silentcompat", "wither_skull");

    private static final Map<ResourceLocation, Definition> DEFINITIONS = definitions();

    private TraitAdapterPlan() {}

    public static List<Decision> create(Collection<ResourceLocation> sourceTraits, int contributionLevel) {
        return create(sourceTraits, contributionLevel, ignored -> true);
    }

    public static List<Decision> create(Collection<ResourceLocation> sourceTraits, int contributionLevel,
                                        Predicate<ResourceLocation> targetAvailable) {
        Objects.requireNonNull(sourceTraits, "sourceTraits");
        Objects.requireNonNull(targetAvailable, "targetAvailable");
        if (contributionLevel < 0 || contributionLevel > 4) {
            throw new IllegalArgumentException("contributionLevel must be from 0 to 4");
        }

        List<Decision> decisions = new ArrayList<>();
        for (ResourceLocation sourceTrait : sourceTraits.stream().distinct()
                .sorted(java.util.Comparator.comparing(ResourceLocation::toString)).toList()) {
            Objects.requireNonNull(sourceTrait, "sourceTrait");
            Definition definition = DEFINITIONS.get(sourceTrait);
            if (contributionLevel == 0) {
                decisions.add(new Decision(sourceTrait, Status.BELOW_THRESHOLD, contributionLevel,
                        Kind.UNCLASSIFIED, Optional.empty(), "material contribution is below the trait threshold"));
            } else if (definition == null) {
                decisions.add(new Decision(sourceTrait, Status.UNSUPPORTED, contributionLevel,
                        Kind.UNCLASSIFIED, Optional.empty(), "no safe Tinkers mapping or behavioral adapter is registered"));
            } else if (definition.targetModifier().isEmpty()) {
                decisions.add(new Decision(sourceTrait, Status.UNSUPPORTED, contributionLevel,
                        definition.kind(), Optional.empty(), definition.detail()));
            } else if (!targetAvailable.test(definition.targetModifier().orElseThrow())) {
                decisions.add(new Decision(sourceTrait, Status.TARGET_UNAVAILABLE, contributionLevel,
                        definition.kind(), Optional.empty(), "mapped modifier is not registered: "
                        + definition.targetModifier().orElseThrow()));
            } else {
                decisions.add(new Decision(sourceTrait, Status.SUPPORTED, contributionLevel,
                        definition.kind(), definition.targetModifier(), definition.detail()));
            }
        }
        return List.copyOf(decisions);
    }

    /** Collapses equivalent adapter targets deterministically without flattening native material entries. */
    public static Map<ResourceLocation, Integer> applications(Collection<Decision> decisions,
                                                               Collection<ResourceLocation> nativeTargets) {
        Objects.requireNonNull(decisions, "decisions");
        Objects.requireNonNull(nativeTargets, "nativeTargets");
        java.util.Set<ResourceLocation> excluded = java.util.Set.copyOf(nativeTargets);
        Map<ResourceLocation, Integer> result = new java.util.TreeMap<>(
                java.util.Comparator.comparing(ResourceLocation::toString));
        for (Decision decision : decisions) {
            if (decision.status() != Status.SUPPORTED) continue;
            ResourceLocation target = decision.targetModifier().orElseThrow();
            if (!excluded.contains(target)) {
                int level = target.equals(INDESTRUCTIBLE_MODIFIER)
                        ? Math.min(1, decision.contributionLevel()) : decision.contributionLevel();
                if (level > 0) result.merge(target, level, Math::max);
            }
        }
        // Cancel only compatibility adapters: native Tinkers entries must not be rewritten.
        // Fixed order makes the three-way brittle/malleable/sturdy case independent of
        // material iteration order. Malleable cancels brittle before sturdy does.
        cancelOpposites(result, BENDING_MODIFIER, FLEXIBLE_MODIFIER);
        cancelOpposites(result, BRITTLE_MODIFIER, MALLEABLE_MODIFIER);
        cancelOpposites(result, BRITTLE_MODIFIER, STURDY_MODIFIER);
        return java.util.Collections.unmodifiableMap(result);
    }

    private static void cancelOpposites(Map<ResourceLocation, Integer> levels,
                                        ResourceLocation first, ResourceLocation second) {
        int a = levels.getOrDefault(first, 0);
        int b = levels.getOrDefault(second, 0);
        int shared = Math.min(a, b);
        if (shared == 0) return;
        if (a == shared) levels.remove(first);
        else levels.put(first, a - shared);
        if (b == shared) levels.remove(second);
        else levels.put(second, b - shared);
    }

    private static Map<ResourceLocation, Definition> definitions() {
        Map<ResourceLocation, Definition> result = new LinkedHashMap<>();
        result.put(MAGNETIC_TRAIT, new Definition(Kind.PARTIAL_EQUIVALENCE, Optional.of(MAGNETIC_MODIFIER),
                "native Tinkers item attraction; differs from Silent Gear passive activation, range, sneaking and pickup protection"));
        result.put(PIXIE_TRAIT, new Definition(Kind.BEHAVIORAL, Optional.of(PIXIE_MODIFIER),
                "delegates to Botania's pixie-spawn attribute and damage handler"));
        result.put(VENOM_TRAIT, new Definition(Kind.PARTIAL_EQUIVALENCE, Optional.of(VENOM_MODIFIER),
                "default Silent Gear Poison I duration; successful player melee hits only, no live datapack effect overrides"));
        addDefaultAdapter(result, BENDING_MODIFIER, "default wear rule: 7.5% per level to reduce damage by one; cancels flexible");
        addDefaultAdapter(result, BRITTLE_MODIFIER, "default wear rule: 10% per level to increase damage by one; cancelled by malleable or sturdy");
        addDefaultAdapter(result, FLEXIBLE_MODIFIER, "default wear rule: 7.5% per level to reduce damage by one; cancels bending");
        addDefaultAdapter(result, MALLEABLE_MODIFIER, "default wear rule: 10% per level to reduce damage by one; cancels brittle");
        addDefaultAdapter(result, STURDY_MODIFIER, "default wear rule: 17.5% per level to reduce damage by one; cancels remaining brittle");
        addDefaultAdapter(result, RENEW_MODIFIER, "default inventory repair: 1.8% per level each second to restore durability equal to level");
        addDefaultAdapter(result, STELLAR_MODIFIER, "default inventory repair: 2% per level each second to restore one durability; armor effects not forwarded");
        addDefaultAdapter(result, INDESTRUCTIBLE_MODIFIER, "one-level trait cancels normal Tinkers durability damage; direct bypass damage and manual repair remain");
        result.put(WITHER_SKULL_TRAIT, new Definition(Kind.BEHAVIORAL, Optional.empty(),
                "original SilentCompat trigger, scaling and projectile behavior not independently verified; no safe adapter"));
        return Map.copyOf(result);
    }

    private static void addDefaultAdapter(Map<ResourceLocation, Definition> result,
                                          ResourceLocation modifier, String detail) {
        result.put(id("silentgear", modifier.getPath()),
                new Definition(Kind.PARTIAL_EQUIVALENCE, Optional.of(modifier),
                        detail + "; no live trait datapack overrides"));
    }

    private static ResourceLocation id(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    private record Definition(Kind kind, Optional<ResourceLocation> targetModifier, String detail) {}

    public record Decision(ResourceLocation sourceTrait,
                           Status status,
                           int contributionLevel,
                           Kind kind,
                           Optional<ResourceLocation> targetModifier,
                           String detail) {
        public Decision {
            Objects.requireNonNull(sourceTrait, "sourceTrait");
            Objects.requireNonNull(status, "status");
            Objects.requireNonNull(kind, "kind");
            targetModifier = Objects.requireNonNull(targetModifier, "targetModifier");
            Objects.requireNonNull(detail, "detail");
            if ((status == Status.SUPPORTED) != targetModifier.isPresent()) {
                throw new IllegalArgumentException("Only supported adapters have a target modifier");
            }
        }
    }

    public enum Status {
        SUPPORTED,
        UNSUPPORTED,
        TARGET_UNAVAILABLE,
        BELOW_THRESHOLD
    }

    public enum Kind {
        DIRECT,
        PARTIAL_EQUIVALENCE,
        BEHAVIORAL,
        UNCLASSIFIED
    }
}
