package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.material.TraitAdapterPlan;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ProcessLootModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import java.util.ArrayList;
import java.util.List;

/** Furnace conversion without native Autosmelt's bonus roll.
 * Suppress when Fortune/Silk or another competing modifier would change the input count. */
public final class MagmaticModifier extends Modifier implements ProcessLootModifierHook {
    private static final ModifierId LUCK = new ModifierId(TraitAdapterPlan.LUCK_MODIFIER);
    private static final ModifierId SILKY = new ModifierId(TraitAdapterPlan.SILKY_MODIFIER);
    private static final ModifierId AUTOSMELT = new ModifierId(TraitAdapterPlan.AUTOSMELT_MODIFIER);
    private static final ModifierId GOLD = new ModifierId(TraitAdapterPlan.GOLD_DIGGER_MODIFIER);
    private static final ModifierId IMPERIAL = new ModifierId(TraitAdapterPlan.IMPERIAL_MODIFIER);

    @Override protected void registerHooks(ModuleHookMap.Builder builder) {
        builder.addHook(this, ModifierHooks.PROCESS_LOOT);
    }

    @Override public void processLoot(IToolStackView tool, ModifierEntry entry, List<ItemStack> loot, LootContext context) {
        ItemStack stack = context.getParamOrNull(LootContextParams.TOOL);
        if (stack == null || stack.getItem() != tool.getItem() || context.getParamOrNull(LootContextParams.BLOCK_STATE) == null
                || !canSmelt(tool.isBroken(), tool.hasTag(TinkerTags.Items.HARVEST), entry.getLevel(),
                    tool.getModifierLevel(LUCK) > 0 || stack.getItem().getEnchantmentLevel(stack, Enchantments.BLOCK_FORTUNE) > 0,
                    tool.getModifierLevel(SILKY) > 0 || stack.getItem().getEnchantmentLevel(stack, Enchantments.SILK_TOUCH) > 0,
                    tool.getModifierLevel(AUTOSMELT) > 0 || tool.getModifierLevel(GOLD) > 0 || tool.getModifierLevel(IMPERIAL) > 0)) return;

        var world = context.getLevel();
        List<ItemStack> converted = new ArrayList<>();
        for (ItemStack input : loot) {
            if (input.isEmpty()) { converted.add(input); continue; }
            ItemStack result = world.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(input), world)
                    .map(recipe -> recipe.getResultItem(world.registryAccess())).orElse(ItemStack.EMPTY);
            if (result.isEmpty()) { converted.add(input); continue; }
            int remaining = scaledCount(input.getCount(), result.getCount());
            if (remaining <= 0) { converted.add(input); continue; }
            while (remaining > 0) {
                ItemStack copy = result.copy();
                int count = Math.min(remaining, copy.getMaxStackSize());
                copy.setCount(count);
                converted.add(copy);
                remaining -= count;
            }
        }
        loot.clear();
        loot.addAll(converted);
    }

    static boolean canSmelt(boolean broken, boolean harvest, int level, boolean fortune, boolean silk, boolean competing) {
        return !broken && harvest && level > 0 && !fortune && !silk && !competing;
    }

    static int scaledCount(int input, int output) {
        if (input <= 0 || output <= 0) return 0;
        long count = (long) input * output;
        // Reject pathological recipe outputs instead of generating an unbounded list.
        return count <= 4096 ? (int) count : 0;
    }
}
