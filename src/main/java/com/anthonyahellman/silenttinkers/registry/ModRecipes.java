package com.anthonyahellman.silenttinkers.registry;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import com.anthonyahellman.silenttinkers.recipe.CompositeAlloyCastingRecipe;
import com.anthonyahellman.silenttinkers.recipe.CompositePickHeadCastingRecipe;
import com.anthonyahellman.silenttinkers.recipe.IdOnlyRecipeSerializer;
import com.anthonyahellman.silenttinkers.recipe.SilentAlloyMeltingRecipe;
import com.anthonyahellman.silenttinkers.recipe.SilentMaterialMeltingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import com.anthonyahellman.silenttinkers.odm.recipe.OdmCraftingRecipe;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, SilentTinkersMod.MOD_ID);

    public static final RegistryObject<RecipeSerializer<SilentAlloyMeltingRecipe>> SILENT_ALLOY_MELTING =
            SERIALIZERS.register("silent_alloy_melting",
                    () -> new IdOnlyRecipeSerializer<>(SilentAlloyMeltingRecipe::new));
    public static final RegistryObject<RecipeSerializer<SilentMaterialMeltingRecipe>> SILENT_MATERIAL_MELTING =
            SERIALIZERS.register("silent_material_melting",
                    () -> new IdOnlyRecipeSerializer<>(SilentMaterialMeltingRecipe::new));
    public static final RegistryObject<RecipeSerializer<CompositeAlloyCastingRecipe>> COMPOSITE_ALLOY_CASTING =
            SERIALIZERS.register("composite_alloy_casting",
                    () -> new IdOnlyRecipeSerializer<>(CompositeAlloyCastingRecipe::new));
    public static final java.util.Map<CompositePickHeadCastingRecipe.Part, RegistryObject<RecipeSerializer<CompositePickHeadCastingRecipe>>> COMPOSITE_HEAD_CASTING =
            new java.util.EnumMap<>(CompositePickHeadCastingRecipe.Part.class);
    static {
        for (var part : CompositePickHeadCastingRecipe.Part.values()) {
            COMPOSITE_HEAD_CASTING.put(part, SERIALIZERS.register(part.serializerId(),
                    () -> new IdOnlyRecipeSerializer<>(id -> new CompositePickHeadCastingRecipe(id, part))));
        }
    }
    public static final RegistryObject<RecipeSerializer<CompositePickHeadCastingRecipe>> COMPOSITE_PICK_HEAD_CASTING =
            COMPOSITE_HEAD_CASTING.get(CompositePickHeadCastingRecipe.Part.PICK_HEAD);

    public static final RegistryObject<RecipeSerializer<OdmCraftingRecipe>> ODM_BIND =
            SERIALIZERS.register("odm_bind", () -> new SimpleCraftingRecipeSerializer<>(
                    (id, category) -> new OdmCraftingRecipe(id, category, OdmCraftingRecipe.Operation.BIND)));
    public static final RegistryObject<RecipeSerializer<OdmCraftingRecipe>> ODM_ASSEMBLE =
            SERIALIZERS.register("odm_assemble", () -> new SimpleCraftingRecipeSerializer<>(
                    (id, category) -> new OdmCraftingRecipe(id, category, OdmCraftingRecipe.Operation.ASSEMBLE)));
    public static final RegistryObject<RecipeSerializer<OdmCraftingRecipe>> ODM_REFILL =
            SERIALIZERS.register("odm_refill", () -> new SimpleCraftingRecipeSerializer<>(
                    (id, category) -> new OdmCraftingRecipe(id, category, OdmCraftingRecipe.Operation.REFILL)));

    public static final RegistryObject<RecipeSerializer<OdmCraftingRecipe>> ODM_SWAP_CANISTER =
            SERIALIZERS.register("odm_swap_canister", () -> new SimpleCraftingRecipeSerializer<>(
                    (id, category) -> new OdmCraftingRecipe(id, category, OdmCraftingRecipe.Operation.SWAP_CANISTER)));
    public static final RegistryObject<RecipeSerializer<OdmCraftingRecipe>> ODM_TRANSFER_STEAM =
            SERIALIZERS.register("odm_transfer_steam", () -> new SimpleCraftingRecipeSerializer<>(
                    (id, category) -> new OdmCraftingRecipe(id, category, OdmCraftingRecipe.Operation.TRANSFER_STEAM)));

    public static final RegistryObject<RecipeSerializer<OdmCraftingRecipe>> ODM_REPAIR_PART =
            SERIALIZERS.register("odm_repair_part", () -> new SimpleCraftingRecipeSerializer<>(
                    (id, category) -> new OdmCraftingRecipe(id, category, OdmCraftingRecipe.Operation.REPAIR_PART)));

    private ModRecipes() {}
}
