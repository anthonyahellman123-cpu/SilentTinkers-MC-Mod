package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.compat.tconstruct.TinkersCompatibility;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Fire Aspect-equivalent melee behavior without writing vanilla enchantment NBT. */
public final class FieryModifier extends Modifier implements MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                              float damageDealt) {
        LivingEntity target = context.getLivingTarget();
        var player = context.getPlayerAttacker();
        if (target == null || target.level().isClientSide || !target.isAlive() || player == null
                || TinkersCompatibility.isProjectile(context) || context.getHand() != InteractionHand.MAIN_HAND
                || !tool.hasTag(TinkerTags.Items.MELEE_WEAPON) || !(damageDealt > 0)) return;
        // Preserve a pre-existing, real Fire Aspect enchantment rather than upgrading it.
        if (EnchantmentHelper.getTagEnchantmentLevel(Enchantments.FIRE_ASPECT, player.getMainHandItem()) > 0) return;
        int seconds = fireSeconds(modifier.getLevel());
        if (seconds > 0) target.setSecondsOnFire(seconds);
    }

    static int fireSeconds(int level) {
        return 4 * Math.max(0, Math.min(2, level));
    }
}
