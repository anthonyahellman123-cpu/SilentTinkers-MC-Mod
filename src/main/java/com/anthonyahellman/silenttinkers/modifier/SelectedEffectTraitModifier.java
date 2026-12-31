package com.anthonyahellman.silenttinkers.modifier;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Objects;

/** Stock Silent Gear cancel-effect and wielder-effect rules for selected tools. */
public final class SelectedEffectTraitModifier extends Modifier implements InventoryTickModifierHook {
    static final int EFFECT_DURATION_TICKS = 38;
    private final Profile profile;

    public SelectedEffectTraitModifier(Profile profile) {
        this.profile = Objects.requireNonNull(profile);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder,
                                int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        // SG's core tool inventory tick passes isSelected, not the more permissive
        // valid-equipment-slot flag used by its attribute traits.
        if (!(holder instanceof Player player)
                || !isActive(world.isClientSide, isSelected && player.getMainHandItem() == stack,
                        tool.isBroken(), modifier.getLevel())) return;

        switch (profile) {
            case CURE_POISON -> player.removeEffect(MobEffects.POISON);
            case CURE_WITHER -> player.removeEffect(MobEffects.WITHER);
            case MIGHTY -> {
                if (!(tool.hasTag(TinkerTags.Items.MELEE) || tool.hasTag(TinkerTags.Items.HARVEST))
                        || !isRefreshTick(player.tickCount)) return;
                apply(player, MobEffects.DIG_SPEED, hasteLevel(modifier.getLevel()));
                apply(player, MobEffects.DAMAGE_BOOST, strengthLevel(modifier.getLevel()));
            }
        }
    }

    private static void apply(Player player, MobEffect effect, int effectLevel) {
        if (effectLevel > 0) {
            // Use vanilla effect merging instead of removing or downgrading external buffs.
            player.addEffect(new MobEffectInstance(effect, EFFECT_DURATION_TICKS, effectLevel - 1, true, false));
        }
    }

    static boolean isActive(boolean client, boolean selected, boolean broken, int level) {
        return !client && selected && !broken && level > 0;
    }

    static boolean isRefreshTick(int tickCount) {
        return tickCount % 10 == 0;
    }

    static int hasteLevel(int level) {
        if (level <= 0) return 0;
        return Math.min(level, 4) == 4 ? 2 : 1;
    }

    static int strengthLevel(int level) {
        return level >= 3 ? 1 : 0;
    }

    public enum Profile { CURE_POISON, CURE_WITHER, MIGHTY }
}
