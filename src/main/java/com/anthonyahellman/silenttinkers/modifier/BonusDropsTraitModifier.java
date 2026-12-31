package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.material.TraitAdapterPlan;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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

import java.util.List;
import java.util.Objects;
import java.util.function.DoubleSupplier;

/** Default Silent Gear bonus loot traits; neither bridge rolls on the other's added drops. */
public final class BonusDropsTraitModifier extends Modifier implements ProcessLootModifierHook {
    private static final ModifierId GOLD_ID = new ModifierId(TraitAdapterPlan.GOLD_DIGGER_MODIFIER);
    private static final ModifierId IMPERIAL_ID = new ModifierId(TraitAdapterPlan.IMPERIAL_MODIFIER);
    private final Profile profile;

    public BonusDropsTraitModifier(Profile profile) {
        this.profile = Objects.requireNonNull(profile);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROCESS_LOOT);
    }

    @Override
    public void processLoot(IToolStackView tool, ModifierEntry modifier, List<ItemStack> generatedLoot,
                            LootContext context) {
        ItemStack lootTool = context.getParamOrNull(LootContextParams.TOOL);
        if (tool.isBroken() || !tool.hasTag(TinkerTags.Items.HARVEST)
                || lootTool == null || lootTool.getItem() != tool.getItem()) return;

        int gold = tool.getModifierLevel(GOLD_ID);
        int imperial = tool.getModifierLevel(IMPERIAL_ID);
        if (!isLeader(profile, gold, imperial)) return;

        // One hook processes both profiles against the list received from the loot pipeline.
        // Snapshot the length because append operations must not become additional roll inputs.
        int originalSize = generatedLoot.size();
        for (int i = 0; i < originalSize; i++) {
            ItemStack original = generatedLoot.get(i);
            if (original.isEmpty()) continue;
            int[] counts = bonusCounts(original.getCount(), gold, original.is(LootTags.GOLD_DIGGER),
                    imperial, original.is(LootTags.IMPERIAL), context.getRandom()::nextFloat);
            for (int count : counts) appendCopies(generatedLoot, original, count);
        }
    }

    private static void appendCopies(List<ItemStack> loot, ItemStack original, int remaining) {
        while (remaining > 0) {
            ItemStack copy = original.copy();
            int count = Math.min(remaining, copy.getMaxStackSize());
            copy.setCount(count);
            loot.add(copy);
            remaining -= count;
        }
    }

    static boolean isLeader(Profile profile, int gold, int imperial) {
        return gold > 0 ? profile == Profile.GOLD_DIGGER : imperial > 0 && profile == Profile.IMPERIAL;
    }

    static int[] bonusCounts(int originalCount, int gold, boolean goldMatch,
                             int imperial, boolean imperialMatch, DoubleSupplier random) {
        return new int[] {
                Profile.GOLD_DIGGER.roll(originalCount, gold, goldMatch, random),
                Profile.IMPERIAL.roll(originalCount, imperial, imperialMatch, random)
        };
    }

    /** Resolve game registry tag keys only on actual loot processing, not pure formula tests. */
    private static final class LootTags {
        private static final TagKey<Item> GOLD_DIGGER =
                TagKey.create(Registries.ITEM, new ResourceLocation("silentgear", "gold_digger"));
        private static final TagKey<Item> IMPERIAL =
                TagKey.create(Registries.ITEM, new ResourceLocation("silentgear", "imperial_drops"));
    }

    public enum Profile {
        GOLD_DIGGER(0.15f, 0.5f),
        IMPERIAL(0.08f, 1.0f);

        private final float chancePerLevel;
        private final float multiplier;

        Profile(float chancePerLevel, float multiplier) {
            this.chancePerLevel = chancePerLevel;
            this.multiplier = multiplier;
        }

        int roll(int count, int level, boolean matches, DoubleSupplier random) {
            if (count <= 0 || level <= 0 || !matches) return 0;
            return random.getAsDouble() < chancePerLevel * Math.min(level, 4)
                    ? Math.round(count * multiplier) : 0;
        }
    }
}
