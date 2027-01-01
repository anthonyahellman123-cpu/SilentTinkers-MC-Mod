package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.material.TraitAdapterPlan;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Objects;

/** Default Renew and Stellar repair rates, applied to Tinkers' own durability state. */
public final class RepairTraitModifier extends Modifier implements InventoryTickModifierHook {
    private static final ModifierId INDESTRUCTIBLE = new ModifierId(TraitAdapterPlan.INDESTRUCTIBLE_MODIFIER);
    private final Profile profile;

    public RepairTraitModifier(Profile profile) {
        this.profile = Objects.requireNonNull(profile);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder,
                                int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        // The source traits operate once per second in a player's inventory, not
        // just when selected. No client mutation, creative repair or non-tool items.
        if (world.isClientSide || !(holder instanceof Player player) || player.getAbilities().instabuild
                || !isRepairTick(player.tickCount) || !tool.hasTag(TinkerTags.Items.DURABILITY)
                || tool.isUnbreakable() || tool.getModifierLevel(INDESTRUCTIBLE) > 0
                || modifier.getLevel() <= 0 || tool.getDamage() <= 0) return;

        int amount = profile.repairAmount(tool.getDamage(), modifier.getLevel(), player.getRandom().nextInt(1000));
        if (amount > 0) {
            // Uses Tinkers' proper repair path, including broken-state recovery
            // and durability-change notifications. Never calls Silent Gear on a Tinkers item.
            ToolDamageUtil.repair(tool, amount);
        }
    }

    static boolean isRepairTick(int tickCount) {
        return tickCount % 20 == 0;
    }

    public enum Profile {
        RENEW(18, true),
        STELLAR(20, false);

        private final int chancePerLevelPermille;
        private final boolean scalesRepairAmount;

        Profile(int chancePerLevelPermille, boolean scalesRepairAmount) {
            this.chancePerLevelPermille = chancePerLevelPermille;
            this.scalesRepairAmount = scalesRepairAmount;
        }

        int chancePermille(int level) {
            return chancePerLevelPermille * Math.max(0, Math.min(4, level));
        }

        int repairAmount(int damage, int level, int roll) {
            int boundedLevel = Math.max(0, Math.min(4, level));
            if (damage <= 0 || boundedLevel == 0 || roll < 0 || roll >= chancePermille(boundedLevel)) return 0;
            return Math.min(damage, scalesRepairAmount ? boundedLevel : 1);
        }
    }
}
