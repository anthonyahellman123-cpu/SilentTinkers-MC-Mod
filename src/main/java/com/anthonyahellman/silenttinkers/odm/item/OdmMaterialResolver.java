package com.anthonyahellman.silenttinkers.odm.item;

import com.anthonyahellman.silenttinkers.material.AlloyPayload;
import com.anthonyahellman.silenttinkers.material.AlloyComposition;
import com.anthonyahellman.silenttinkers.material.TraitContributionLevel;
import com.anthonyahellman.silenttinkers.config.SilentTinkersConfig;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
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
        if (id.getNamespace().equals("allthemodium")) {
            switch (id.getPath()) {
                case "allthemodium_ingot": return Optional.of(new OdmMaterialStats(6000, 13, 5, 96, 1.55, 1.35, 4.6, 16000, 1.4, 0, 0));
                case "vibranium_ingot": return Optional.of(new OdmMaterialStats(12000, 16, 7, 108, 1.8, 1.55, 4.9, 24000, 1.65, 0, 0));
                case "unobtainium_ingot": return Optional.of(new OdmMaterialStats(24000, 20, 10, 120, 2, 1.8, 5.2, 40000, 2, 0, 0));
                default: break;
            }
        }
        if (id.getNamespace().equals("iceandfire") && id.getPath().matches("dragonsteel_(fire|ice|lightning)_ingot")) {
            return Optional.of(new OdmMaterialStats(3500, 10, 4, 90, 1.5, 1.4, 4.5, 12000, 1.3, 0, 0));
        }
        if (stack.is(ModItems.COMPOSITE_ALLOY_SAMPLE.get()) || stack.getItem() instanceof IMaterialItem) {
            var composition = AlloyPayload.read(stack);
            if (composition.isPresent()) {
                // Use the evaluated snapshot, never a placeholder head stat. Armor and
                // projectile speed aren't in the v1 core snapshot, so retain conservative estimates.
                int[] traits = movementTraits(composition.get());
                return AlloyPayload.readStats(stack).map(s -> OdmMaterialStats.fromGear(s.durability(),
                        15 + 4 * Math.log(Math.max(1, s.durability() / 250)), 4, 1,
                        traits[0], traits[1], traits[2]));
            }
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
                .flatMap(profile -> TinkersStatReader.read(profile.materialId()))
                .map(stats -> OdmMaterialStats.fromGear(stats.headDurability(), 15, 4, 1, 0, 0, 0));
    }
}
