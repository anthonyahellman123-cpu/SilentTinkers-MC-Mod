package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.compat.tconstruct.TinkersCompatibility;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Objects;

/** Applies the default target-specific damage bonus once, within Tinkers' damage pipeline. */
public final class ConditionalDamageTraitModifier extends Modifier implements MeleeDamageModifierHook {
    private final Profile profile;

    public ConditionalDamageTraitModifier(Profile profile) {
        this.profile = Objects.requireNonNull(profile);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                               float baseDamage, float damage) {
        LivingEntity target = context.getLivingTarget();
        if (target == null || context.getPlayerAttacker() == null || TinkersCompatibility.isProjectile(context)
                || context.getHand() != InteractionHand.MAIN_HAND || !tool.hasTag(TinkerTags.Items.MELEE)
                || (profile.weaponOnly && !tool.hasTag(TinkerTags.Items.MELEE_WEAPON))) return damage;
        return damage + profile.bonus(modifier.getLevel(), target.isInvertedHealAndHarm(),
                target.fireImmune(), target.getMaxHealth(), target.canBreatheUnderwater());
    }

    public enum Profile {
        HOLY(true), CHILLED(true), ADAMANT(false), AQUATIC(false);

        private final boolean weaponOnly;

        Profile(boolean weaponOnly) {
            this.weaponOnly = weaponOnly;
        }

        float bonus(int level, boolean invertedHealing, boolean fireImmune,
                    float maxHealth, boolean underwaterBreathing) {
            boolean matches = switch (this) {
                case HOLY -> invertedHealing;
                case CHILLED -> fireImmune;
                case ADAMANT -> maxHealth > 21f;
                case AQUATIC -> underwaterBreathing;
            };
            return matches ? 2f * Math.max(0, Math.min(4, level)) : 0f;
        }
    }
}
