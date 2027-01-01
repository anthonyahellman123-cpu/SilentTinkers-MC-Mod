package com.anthonyahellman.silenttinkers.recipe;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import com.anthonyahellman.silenttinkers.material.AlloyPayload;
import com.anthonyahellman.silenttinkers.material.AlloyStatSnapshot;
import com.anthonyahellman.silenttinkers.material.AlloyVariantCodec;
import com.anthonyahellman.silenttinkers.material.SourceVisualIdentity;
import com.anthonyahellman.silenttinkers.registry.ModFluids;
import com.anthonyahellman.silenttinkers.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.casting.AbstractCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.ICastingContainer;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.tools.TinkerToolParts;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Tinkers head-stat parts produced from a dynamic Silent Gear alloy. */
public final class CompositePickHeadCastingRecipe extends AbstractCastingRecipe {
    public static final MaterialId MATERIAL = new MaterialId(SilentTinkersMod.MOD_ID, "composite_alloy");
    public enum Part {
        PICK_HEAD("pick_head", 2), SMALL_AXE_HEAD("small_axe_head", 2),
        SMALL_BLADE("small_blade", 2), ADZE_HEAD("adze_head", 2),
        HAMMER_HEAD("hammer_head", 8), BROAD_AXE_HEAD("broad_axe_head", 8),
        BROAD_BLADE("broad_blade", 8), LARGE_PLATE("large_plate", 4);
        public final String id;
        public final int ingots;
        Part(String id, int ingots) { this.id = id; this.ingots = ingots; }
        public String serializerId() { return "composite_" + id + "_casting"; }
        public ItemStack display(MaterialVariantId variant) {
            return switch (this) {
                case PICK_HEAD -> TinkerToolParts.pickHead.get().withMaterialForDisplay(variant);
                case SMALL_AXE_HEAD -> TinkerToolParts.smallAxeHead.get().withMaterialForDisplay(variant);
                case SMALL_BLADE -> TinkerToolParts.smallBlade.get().withMaterialForDisplay(variant);
                case ADZE_HEAD -> TinkerToolParts.adzeHead.get().withMaterialForDisplay(variant);
                case HAMMER_HEAD -> TinkerToolParts.hammerHead.get().withMaterialForDisplay(variant);
                case BROAD_AXE_HEAD -> TinkerToolParts.broadAxeHead.get().withMaterialForDisplay(variant);
                case BROAD_BLADE -> TinkerToolParts.broadBlade.get().withMaterialForDisplay(variant);
                case LARGE_PLATE -> TinkerToolParts.largePlate.get().withMaterialForDisplay(variant);
            };
        }
    }
    private final Part part;
    private static final Set<String> LOGGED_MISSING_STAT_PAYLOADS = ConcurrentHashMap.newKeySet();

    public CompositePickHeadCastingRecipe(ResourceLocation id) {
        this(id, Part.PICK_HEAD);
    }

    public CompositePickHeadCastingRecipe(ResourceLocation id, Part part) {
        super(TinkerRecipeTypes.CASTING_TABLE.get(), id, "silent_gear_alloys",
                Ingredient.of(TagKey.create(Registries.ITEM,
                        new ResourceLocation("tconstruct", "casts/multi_use/" + part.id))), false, false);
        this.part = part;
    }

    @Override
    public boolean matches(ICastingContainer inventory, Level level) {
        return getCast().test(inventory.getStack())
                && inventory.getFluid() == ModFluids.MOLTEN_COMPOSITE_ALLOY.get()
                && AlloyPayload.isToolCastReady(inventory.getFluidTag());
    }

    @Override
    public int getFluidAmount(ICastingContainer inventory) {
        return part.ingots * FluidValues.INGOT;
    }

    @Override
    public int getCoolingTime(ICastingContainer inventory) {
        return 100;
    }

    @Override
    public ItemStack assemble(ICastingContainer inventory, RegistryAccess access) {
        Optional<AlloyStatSnapshot> sourceStats = AlloyPayload.readStats(inventory.getFluidTag());
        if (sourceStats.isEmpty()) {
            AlloyPayload.read(inventory.getFluidTag()).ifPresent(composition -> {
                if (LOGGED_MISSING_STAT_PAYLOADS.add(composition.fingerprint())) {
                    SilentTinkersMod.LOGGER.error(
                            "[SilentTinkers:CAST_REFUSED_MISSING_STATS] composition={} -- real Tinkers parts require an evaluated stat snapshot",
                            composition.fingerprint());
                }
            });
            return ItemStack.EMPTY;
        }

        return AlloyPayload.read(inventory.getFluidTag()).map(composition -> {
            int starChargeLevel = AlloyPayload.readStarChargeLevel(inventory.getFluidTag());
            Optional<SourceVisualIdentity> visualSource = AlloyPayload.readVisualSource(inventory.getFluidTag());
            String encoded = AlloyVariantCodec.encode(composition, starChargeLevel, sourceStats, visualSource);
            MaterialVariantId variant = MaterialVariantId.create(MATERIAL, encoded);

            ItemStack part = this.part.display(variant);
            AlloyPayload.write(part, composition, starChargeLevel, sourceStats, visualSource);

            MaterialVariantId stored = IMaterialItem.getMaterialFromStack(part);
            if (!variant.equals(stored)) {
                SilentTinkersMod.LOGGER.error(
                        "[SilentTinkers:CAST_VARIANT_MISMATCH] requested={} stored={} composition={}",
                        variant, stored, composition.fingerprint());
                return part;
            }

            try {
                boolean compositionMatches = composition.fingerprint().equals(
                        AlloyVariantCodec.decode(stored.getVariant()).fingerprint());
                Optional<AlloyStatSnapshot> storedVariantStats = AlloyVariantCodec.decodeStats(stored.getVariant());
                Optional<ResourceLocation> storedVisualSource = AlloyVariantCodec.decodeVisualSourceItemId(stored.getVariant());
                boolean statsMatch = sourceStats.equals(storedVariantStats);
                boolean visualSourceMatches = visualSource.map(SourceVisualIdentity::itemId).equals(storedVisualSource);
                if (!compositionMatches || !statsMatch || !visualSourceMatches) {
                    SilentTinkersMod.LOGGER.error(
                            "[SilentTinkers:CAST_VARIANT_PAYLOAD_MISMATCH] material={} compositionMatches={} statsMatch={} visualSourceMatches={} sourceStatsPresent={} storedVariantStatsPresent={}",
                            stored, compositionMatches, statsMatch, visualSourceMatches,
                            sourceStats.isPresent(), storedVariantStats.isPresent());
                } else {
                    SilentTinkersMod.LOGGER.info(
                            "[SilentTinkers:CAST_VARIANT_STORED] material={} composition={} statsPresent={} visualSource={} variantPayloadVerified=true",
                            stored, composition.fingerprint(), sourceStats.isPresent(),
                            storedVisualSource.map(Object::toString).orElse("NONE"));
                }
            } catch (IllegalArgumentException exception) {
                SilentTinkersMod.LOGGER.error(
                        "[SilentTinkers:CAST_VARIANT_PAYLOAD_INVALID] material={} -- stored Tinkers variant could not be decoded after casting",
                        stored, exception);
            }
            return part;
        }).orElse(ItemStack.EMPTY);
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return part.display(MATERIAL);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.COMPOSITE_HEAD_CASTING.get(part).get();
    }
}
