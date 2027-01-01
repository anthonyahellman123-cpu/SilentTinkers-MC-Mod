package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.compat.tconstruct.TinkersCompatibility;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Bridge for the default Silent Gear venom trait, using successful Tinkers melee hits. */
public final class VenomModifier extends Modifier implements MeleeHitModifierHook {
    private static final int TICKS_PER_LEVEL = 80;
    private static final int MAX_BRIDGE_LEVEL = 4;

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                              float damageDealt) {
        LivingEntity target = context.getLivingTarget();
        if (target == null || target.level().isClientSide || !target.isAlive()
                || context.getPlayerAttacker() == null || context.getHand() != InteractionHand.MAIN_HAND
                || TinkersCompatibility.isProjectile(context) || !(damageDealt > 0)) {
            return;
        }
        int duration = durationTicks(modifier.getLevel());
        if (duration > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 0));
        }
    }

    static int durationTicks(int level) {
        return Math.max(0, Math.min(level, MAX_BRIDGE_LEVEL)) * TICKS_PER_LEVEL;
    }
}
