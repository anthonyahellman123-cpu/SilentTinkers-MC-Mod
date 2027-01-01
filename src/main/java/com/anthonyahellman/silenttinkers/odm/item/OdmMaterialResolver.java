package com.anthonyahellman.silenttinkers.odm.item;

import com.anthonyahellman.silenttinkers.material.AlloyPayload;
import com.anthonyahellman.silenttinkers.material.AlloyComposition;
import com.anthonyahellman.silenttinkers.material.TraitContributionLevel;
import com.anthonyahellman.silenttinkers.config.SilentTinkersConfig;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.library.tools.part.IToolPart;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import com.anthonyahellman.silenttinkers.recipe.CompositePickHeadCastingRecipe;
import com.anthonyahellman.silenttinkers.material.MaterialDiscoveryState;
import com.anthonyahellman.silenttinkers.material.MaterialProfile;
import com.anthonyahellman.silenttinkers.compat.tconstruct.TinkersStatReader;
import com.anthonyahellman.silenttinkers.registry.ModItems;
import com.anthonyahellman.silenttinkers.compat.silentgear.SilentGearAlloyReader;
import com.anthonyahellman.silenttinkers.compat.silentgear.SilentGearStatReader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.silentchaos512.gear.api.GearApi;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.stats.ItemStats;

import java.util.Optional;

/** Uses actual SG material instances for live data, and the core alloy envelope
 * for existing Silent Tinkers cast samples. Non-material items are refused. */
public final class OdmMaterialResolver {
    private OdmMaterialResolver() {}

    public static Optional<OdmMaterialStats> resolve(ItemStack stack) {
        if (stack.isEmpty()) return Optional.empty();
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (stack.is(ItemTags.PLANKS)) return Optional.of(OdmMaterialStats.WOOD);
        boolean iron = stack.is(Items.IRON_INGOT);
        boolean diamond = stack.is(Items.DIAMOND);
        var special = OdmTinkersMaterial.specialIngot(id.toString());
        if (special.isPresent()) return special;
        // A Tinkers part's registered item ID is not its actual material. Resolve the
        // material ID and stat type before the raw-item or Silent Gear lookup. Never
        // interpret outer alloy tags on an unrelated part as material identity.
        if (stack.getItem() instanceof IMaterialItem materialItem) {
            if (!(materialItem instanceof IToolPart part) || !HeadMaterialStats.ID.equals(part.getStatType()))
                return Optional.empty();
            try {
                MaterialVariantId variant = materialItem.getMaterial(stack);
                if (CompositePickHeadCastingRecipe.MATERIAL.equals(variant.getId())) {
                    return OdmTinkersMaterial.composite(variant.getVariant(), OdmMaterialResolver::movementTraits);
                }
                if (!part.canUseMaterial(variant.getId())) return Optional.empty();
                return fromTinkersMaterial(variant.getId());
            } catch (RuntimeException | LinkageError ex) {
                return Optional.empty();
            }
        }
        if (stack.is(ModItems.COMPOSITE_ALLOY_SAMPLE.get())) {
            return AlloyPayload.read(stack).flatMap(composition -> AlloyPayload.readStats(stack)
                    .flatMap(stats -> OdmTinkersMaterial.evaluated(composition, stats, OdmMaterialResolver::movementTraits)));
        }
        try {
            var material = GearApi.getMaterial(stack);
            if (material == null) return iron ? Optional.of(OdmMaterialStats.IRON)
                    : diamond ? Optional.of(OdmMaterialStats.DIAMOND) : fromTinkers(id);
            double durability = material.getStat(PartType.MAIN, ItemStats.DURABILITY);
            double armor = material.getStat(PartType.MAIN, ItemStats.ARMOR);
            double toughness = material.getStat(PartType.MAIN, ItemStats.ARMOR_TOUGHNESS);
            double projectile = material.getStat(PartType.MAIN, ItemStats.PROJECTILE_SPEED);
            int light = 0, heavy = 0, accelerate = 0;
            var traits = new java.util.ArrayList<>(material.getTraits(PartType.MAIN, GearType.ALL, ItemStack.EMPTY));
            traits.addAll(material.getTraits(PartType.MAIN, GearType.CHESTPLATE, ItemStack.EMPTY));
            traits.addAll(material.getTraits(PartType.MAIN, GearType.PICKAXE, ItemStack.EMPTY));
            for (var trait : traits) {
                String key = trait.getTraitId().toString();
                switch (key) {
                    case "silentgear:light" -> light = Math.max(light, trait.getLevel());
                    case "silentgear:heavy" -> heavy = Math.max(heavy, trait.getLevel());
                    case "silentgear:accelerate" -> accelerate = Math.max(accelerate, trait.getLevel());
                }
            }
            // The core reader handles SG grade evaluation without counting grade twice.
            if (stack.hasTag() && (stack.getTag().contains("SGear_Grade") || SilentGearAlloyReader.read(stack).isPresent())) {
                durability = SilentGearStatReader.read(stack).map(s -> (double) s.durability()).orElseGet(() -> (double) material.getStat(PartType.MAIN, ItemStats.DURABILITY));
            }
            if (!(durability > 0)) return fromTinkers(id);
            var derived = OdmMaterialStats.fromGear(durability, armor, toughness, projectile, light, heavy, accelerate);
            if (iron || diamond) {
                var base = iron ? OdmMaterialStats.IRON : OdmMaterialStats.DIAMOND;
                double factor = durability / (iron ? 250 : 1561);
                return Optional.of(new OdmMaterialStats((int) Math.round(base.durability() * factor),
                        base.armor(), base.toughness(), base.range(), base.force(), base.reel(), base.speed(),
                        base.steamCapacity(), base.efficiency(), derived.movementBonus(), derived.accelerationBonus()));
            }
            return Optional.of(derived);
        } catch (RuntimeException | LinkageError ex) {
            return Optional.empty();
        }
    }
    private static int[] movementTraits(AlloyComposition composition) {
        int[] levels = new int[3];
        for (var ingredient : composition.ingredients()) {
            int level = TraitContributionLevel.forPercent(
                    composition.fraction(ingredient.materialId()) * 100, SilentTinkersConfig.traitThresholds());
            for (var trait : MaterialDiscoveryState.silentGearTraits(ingredient.materialId())) {
                int index = switch (trait.toString()) {
                    case "silentgear:light" -> 0;
                    case "silentgear:heavy" -> 1;
                    case "silentgear:accelerate" -> 2;
                    default -> -1;
                };
                if (index >= 0) levels[index] = Math.max(levels[index], level);
            }
        }
        return levels;
    }

    private static Optional<OdmMaterialStats> fromTinkers(net.minecraft.resources.ResourceLocation item) {
        return MaterialDiscoveryState.current().flatMap(snapshot -> snapshot.index().get(item))
                .filter(candidate -> !candidate.ambiguous())
                .map(candidate -> candidate.profiles().get(MaterialProfile.Ecosystem.TINKERS_CONSTRUCT))
                .flatMap(profile -> fromTinkersMaterial(profile.materialId()));
    }

    private static Optional<OdmMaterialStats> fromTinkersMaterial(net.minecraft.resources.ResourceLocation materialId) {
        return TinkersStatReader.read(materialId)
                .flatMap(stats -> OdmTinkersMaterial.nativeHead(materialId.toString(), stats.headDurability()));
    }
}
