package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.material.TraitAdapterPlan;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** Marker modifier: fire damage protection belongs to the dropped stack, not its owner. */
public final class FireproofModifier extends Modifier {
    private static final ModifierId ID = new ModifierId(TraitAdapterPlan.FIREPROOF_MODIFIER);

    public static boolean protects(ItemStack stack, boolean fire) {
        return fire && stack.is(TinkerTags.Items.MODIFIABLE)
                && protects(true, true, ToolStack.from(stack).getModifierLevel(ID));
    }

    static boolean protects(boolean fire, boolean modifiable, int level) {
        return fire && modifiable && level > 0;
    }
}
