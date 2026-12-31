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
    public static final ResourceLocation HOLY_MODIFIER = id("silenttinkers", "holy");
    public static final ResourceLocation CHILLED_MODIFIER = id("silenttinkers", "chilled");
    public static final ResourceLocation ADAMANT_MODIFIER = id("silenttinkers", "adamant");
    public static final ResourceLocation AQUATIC_MODIFIER = id("silenttinkers", "aquatic");
    public static final ResourceLocation GREEDY_MODIFIER = id("silenttinkers", "greedy");
    public static final ResourceLocation LUSTROUS_MODIFIER = id("silenttinkers", "lustrous");
    public static final ResourceLocation ANCIENT_MODIFIER = id("silenttinkers", "ancient");
    public static final ResourceLocation FIERY_MODIFIER = id("silenttinkers", "fiery");
    public static final ResourceLocation GOLD_DIGGER_MODIFIER = id("silenttinkers", "gold_digger");
    public static final ResourceLocation IMPERIAL_MODIFIER = id("silenttinkers", "imperial");
    public static final ResourceLocation LUCKY_MODIFIER = id("silenttinkers", "lucky");
    public static final ResourceLocation CURSED_MODIFIER = id("silenttinkers", "cursed");
    public static final ResourceLocation REACH_MODIFIER = id("silenttinkers", "reach");
    public static final ResourceLocation SWIFT_SWIM_MODIFIER = id("silenttinkers", "swift_swim");
    public static final ResourceLocation CURE_POISON_MODIFIER = id("silenttinkers", "cure_poison");
    public static final ResourceLocation CURE_WITHER_MODIFIER = id("silenttinkers", "cure_wither");
    public static final ResourceLocation MIGHTY_MODIFIER = id("silenttinkers", "mighty");
    public static final ResourceLocation CONFETTI_MODIFIER = id("silenttinkers", "confetti");
    public static final ResourceLocation JABBERWOCKY_MODIFIER = id("silenttinkers", "jabberwocky");
    public static final ResourceLocation CRACKLER_MODIFIER = id("silenttinkers", "crackler");
    public static final ResourceLocation FLOATSTONER_MODIFIER = id("silenttinkers", "floatstoner");
    public static final ResourceLocation IGNITE_MODIFIER = id("silenttinkers", "ignite");
    public static final ResourceLocation RACKER_MODIFIER = id("silenttinkers", "racker");
    public static final ResourceLocation REFRACTIVE_MODIFIER = id("silenttinkers", "refractive");
    public static final ResourceLocation TERMINUS_MODIFIER = id("silenttinkers", "terminus");
    public static final ResourceLocation VULCAN_MODIFIER = id("silenttinkers", "vulcan");
    public static final ResourceLocation ROAD_MAKER_MODIFIER = id("silenttinkers", "road_maker");
    public static final ResourceLocation MAGMATIC_MODIFIER = id("silenttinkers", "magmatic");
    public static final ResourceLocation AUTOSMELT_MODIFIER = id("tconstruct", "autosmelt");
    public static final ResourceLocation SILKY_MODIFIER = id("tconstruct", "silky");
    public static final ResourceLocation LUCK_MODIFIER = id("tconstruct", "luck");
    public static final ResourceLocation WITHER_SKULL_TRAIT = id("silentcompat", "wither_skull");

    public static final ResourceLocation FIREPROOF_MODIFIER = id("silenttinkers", "fireproof");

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
            if (!excluded.contains(target)
                    && !(target.equals(SILKY_MODIFIER) && excluded.contains(LUCK_MODIFIER))) {
                int level = Math.min(decision.contributionLevel(), applicationCap(target));
                if (level > 0) result.merge(target, level, Math::max);
            }
        }
        // Cancel only compatibility adapters: native Tinkers entries must not be rewritten.
        // Fixed order makes the three-way brittle/malleable/sturdy case independent of
        // material iteration order. Malleable cancels brittle before sturdy does.
        cancelOpposites(result, BENDING_MODIFIER, FLEXIBLE_MODIFIER);
        cancelOpposites(result, BRITTLE_MODIFIER, MALLEABLE_MODIFIER);
        cancelOpposites(result, BRITTLE_MODIFIER, STURDY_MODIFIER);
        cancelOpposites(result, LUCKY_MODIFIER, CURSED_MODIFIER);
        // Do not override native loot choices or double-transform already-smelted drops.
        if (excluded.contains(AUTOSMELT_MODIFIER) || excluded.contains(LUCK_MODIFIER)
                || excluded.contains(SILKY_MODIFIER) || result.containsKey(SILKY_MODIFIER)
                || excluded.contains(GOLD_DIGGER_MODIFIER) || excluded.contains(IMPERIAL_MODIFIER)
                || result.containsKey(GOLD_DIGGER_MODIFIER) || result.containsKey(IMPERIAL_MODIFIER))
            result.remove(MAGMATIC_MODIFIER);
        return java.util.Collections.unmodifiableMap(result);
    }

    private static int applicationCap(ResourceLocation target) {
        if (target.equals(FIREPROOF_MODIFIER) || target.equals(INDESTRUCTIBLE_MODIFIER) || target.equals(SILKY_MODIFIER)
                || target.equals(CURE_POISON_MODIFIER) || target.equals(CURE_WITHER_MODIFIER)
                || target.equals(JABBERWOCKY_MODIFIER) || target.equals(MAGMATIC_MODIFIER) || isPlacementAdapter(target)) return 1;
        if (target.equals(FIERY_MODIFIER)) return 2;
        return 4;
    }

    /** A role-restricted trait must never leak onto a tool of the wrong type. */
    public static boolean isToolApplicable(ResourceLocation target, boolean melee, boolean meleeWeapon,
                                           boolean harvest) {
        if (target.equals(HOLY_MODIFIER) || target.equals(CHILLED_MODIFIER)
                || target.equals(FIERY_MODIFIER) || target.equals(CONFETTI_MODIFIER)) return meleeWeapon;
        if (target.equals(ADAMANT_MODIFIER) || target.equals(AQUATIC_MODIFIER)) return melee;
        if (target.equals(GREEDY_MODIFIER) || target.equals(LUSTROUS_MODIFIER)
                || target.equals(SILKY_MODIFIER) || target.equals(GOLD_DIGGER_MODIFIER)
                || target.equals(IMPERIAL_MODIFIER) || target.equals(JABBERWOCKY_MODIFIER) || target.equals(MAGMATIC_MODIFIER)) return harvest;
        if (target.equals(ANCIENT_MODIFIER) || target.equals(MIGHTY_MODIFIER)
                || isPlacementAdapter(target)) return melee || harvest;
        return true;
    }

    private static boolean isPlacementAdapter(ResourceLocation target) {
        return target.equals(CRACKLER_MODIFIER) || target.equals(FLOATSTONER_MODIFIER)
                || target.equals(IGNITE_MODIFIER) || target.equals(RACKER_MODIFIER)
                || target.equals(REFRACTIVE_MODIFIER) || target.equals(TERMINUS_MODIFIER)
                || target.equals(VULCAN_MODIFIER) || target.equals(ROAD_MAKER_MODIFIER);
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
        addDefaultAdapter(result, FIREPROOF_MODIFIER, "protect dropped modifiable tools from fire-tagged damage only; no changes to tier, durability or despawn");
        addDefaultAdapter(result, INDESTRUCTIBLE_MODIFIER, "one-level trait cancels normal Tinkers durability damage; direct bypass damage and manual repair remain");
        addDefaultAdapter(result, HOLY_MODIFIER, "weapon melee: +2 damage per level against inverted heal/harm targets");
        addDefaultAdapter(result, CHILLED_MODIFIER, "weapon melee: +2 damage per level against fire-immune targets, applied once");
        addDefaultAdapter(result, ADAMANT_MODIFIER, "melee: +2 damage per level against targets above 21 max health; armor effect excluded");
        addDefaultAdapter(result, AQUATIC_MODIFIER, "melee: +2 damage per level against underwater-breathing targets; armor effect excluded");
        addDefaultAdapter(result, GREEDY_MODIFIER, "effective ore mining: current speed multiplied by 1.2 times level; honors declared ore filter");
        addDefaultAdapter(result, LUSTROUS_MODIFIER, "effective harvest: additive light-based speed, sky light preferred over block light");
        addDefaultAdapter(result, ANCIENT_MODIFIER, "25% extra block and mob XP per level, using Forge events");
        addDefaultAdapter(result, FIERY_MODIFIER, "weapon melee: Fire Aspect-equivalent 4 seconds per level, capped at II, no ranged trait");
        addDefaultAdapter(result, GOLD_DIGGER_MODIFIER, "harvest loot: 15% chance per level for 50% extra tagged drops, rounded to nearest item");
        addDefaultAdapter(result, IMPERIAL_MODIFIER, "harvest loot: 8% chance per level for 100% extra tagged drops");
        addDefaultAdapter(result, LUCKY_MODIFIER, "held equipment: +0.5 generic luck per level; cancels Cursed, not Fortune");
        addDefaultAdapter(result, CURSED_MODIFIER, "held equipment: -0.5 generic luck per level; cancels Lucky");
        addDefaultAdapter(result, REACH_MODIFIER, "held equipment: +0.5 block reach per level; no entity reach");
        addDefaultAdapter(result, SWIFT_SWIM_MODIFIER, "held equipment: +0.2 swim speed per level");
        addDefaultAdapter(result, CURE_POISON_MODIFIER, "selected tool: removes Poison from player each server tick, capped at I");
        addDefaultAdapter(result, CURE_WITHER_MODIFIER, "selected tool: removes Wither from player each server tick, capped at I");
        addDefaultAdapter(result, MIGHTY_MODIFIER, "selected melee/harvest tool: refreshes stock Haste and Strength for 38 ticks every 10 ticks");
        addDefaultAdapter(result, CONFETTI_MODIFIER, "melee weapon in either hand: three fireworks on player kill, once per death");
        addDefaultAdapter(result, JABBERWOCKY_MODIFIER, "harvest tool: random stock animal on diamond ore break without Silk Touch, capped at I");
        addDefaultAdapter(result, CRACKLER_MODIFIER, "right-click to place basalt at a base cost of 3 durability");
        addDefaultAdapter(result, FLOATSTONER_MODIFIER, "right-click to place end stone at a base cost of 3 durability");
        addDefaultAdapter(result, IGNITE_MODIFIER, "right-click to place fire at a base cost of 1 durability");
        addDefaultAdapter(result, RACKER_MODIFIER, "right-click to place netherrack at a base cost of 3 durability");
        addDefaultAdapter(result, REFRACTIVE_MODIFIER, "right-click to place Silent Gear phantom light at a base cost of 5 durability");
        addDefaultAdapter(result, TERMINUS_MODIFIER, "right-click to place stone at a base cost of 3 durability");
        addDefaultAdapter(result, VULCAN_MODIFIER, "right-click to place obsidian at a base cost of 20 durability and 100-tick cooldown");
        addDefaultAdapter(result, MAGMATIC_MODIFIER, "harvest loot: furnace recipes only, no fortune, silk, native autosmelt or bonus-drop adapter overlap");
        addDefaultAdapter(result, ROAD_MAKER_MODIFIER, "non-sneaking right-click converts eligible grass blocks in a 3x3 area to paths; half durability per block rounded");
        result.put(id("silentgear", "silky"), new Definition(Kind.PARTIAL_EQUIVALENCE,
                Optional.of(SILKY_MODIFIER), "native Tinkers Silk Touch I on harvest tools; suppress if native Luck is present"));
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
