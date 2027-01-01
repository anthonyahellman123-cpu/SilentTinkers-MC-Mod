package com.anthonyahellman.silenttinkers.modifier;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.Objects;

/** Default Silent Gear wear traits. A proc changes the whole damage event by one, not each point. */
public final class DurabilityTraitModifier extends Modifier implements ToolDamageModifierHook {
    private final Profile profile;

    public DurabilityTraitModifier(Profile profile) {
        this.profile = Objects.requireNonNull(profile);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_DAMAGE);
    }

    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifier, int amount,
                            @Nullable LivingEntity holder) {
        if (amount <= 0 || modifier.getLevel() <= 0) return amount;
        // Holderless damage is possible in automation. Use the effective Forge side
        // in that case, not a client-side prediction roll.
        if (holder != null ? holder.level().isClientSide : EffectiveSide.get().isClient()) return amount;
        int roll = holder != null ? holder.getRandom().nextInt(1000) : RANDOM.nextInt(1000);
        return profile.adjustDamage(amount, modifier.getLevel(), roll);
    }

    public enum Profile {
        // The pinned Silent Gear default JSON assigns a negative scale to BOTH
        // bending and flexible, while also declaring them mutually exclusive.
        BENDING(75, -1),
        BRITTLE(100, 1),
        FLEXIBLE(75, -1),
        MALLEABLE(100, -1),
        STURDY(175, -1);

        private final int chancePerLevelPermille;
        private final int damageDelta;

        Profile(int chancePerLevelPermille, int damageDelta) {
            this.chancePerLevelPermille = chancePerLevelPermille;
            this.damageDelta = damageDelta;
        }

        int chancePermille(int level) {
            return chancePerLevelPermille * Math.max(0, Math.min(4, level));
        }

        int adjustDamage(int amount, int level, int roll) {
            if (amount <= 0 || level <= 0 || roll < 0 || roll >= chancePermille(level)) return amount;
            // Never introduce a repair or overflow the nonnegative durability hook.
            return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, (long) amount + damageDelta));
        }
    }
}
