package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import com.anthonyahellman.silenttinkers.material.TraitAdapterPlan;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** Forge event bridge for Ancient's stock block and mob XP bonuses. */
@Mod.EventBusSubscriber(modid = SilentTinkersMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AncientModifier extends Modifier {
    private static final ModifierId ANCIENT = new ModifierId(TraitAdapterPlan.ANCIENT_MODIFIER);

    private static int heldLevel(Player player) {
        if (player == null || player.level().isClientSide || player.isCreative()) return 0;
        var stack = player.getMainHandItem();
        if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)
                || !(stack.is(TinkerTags.Items.MELEE) || stack.is(TinkerTags.Items.HARVEST))) return 0;
        var tool = ToolStack.from(stack);
        return tool.isBroken() ? 0 : tool.getModifierLevel(ANCIENT);
    }

    @SubscribeEvent
    public static void onMobExperience(LivingExperienceDropEvent event) {
        int level = heldLevel(event.getAttackingPlayer());
        if (level > 0) event.setDroppedExperience(addBonus(event.getDroppedExperience(), event.getOriginalExperience(), level));
    }

    @SubscribeEvent
    public static void onBlockExperience(BlockEvent.BreakEvent event) {
        int level = heldLevel(event.getPlayer());
        if (level > 0) event.setExpToDrop(addBonus(event.getExpToDrop(), event.getExpToDrop(), level));
    }

    static int addBonus(int current, int original, int level) {
        if (current <= 0 || original <= 0 || level <= 0) return current;
        long bonus = (long) original * Math.min(4, level) / 4;
        return (int) Math.min(Integer.MAX_VALUE, (long) current + bonus);
    }
}
