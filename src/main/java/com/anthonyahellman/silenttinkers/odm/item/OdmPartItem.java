package com.anthonyahellman.silenttinkers.odm.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nullable;
import java.util.List;

/** A craftable blank or one material-bound component. Canisters accept steam. */
public final class OdmPartItem extends Item {
    public enum Role { FRAME, CANISTER, ANCHOR, CABLE, LAUNCHER }
    private final Role role;

    public OdmPartItem(Role role) {
        super(new Properties().stacksTo(1));
        this.role = role;
    }

    public Role role() { return role; }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        OdmEquipment.readPart(stack).ifPresentOrElse(part -> {
            tooltip.add(part.material().getHoverName().copy().withStyle(ChatFormatting.AQUA));
            var s = part.stats();
            String stats = switch (role) {
                case FRAME -> String.format(java.util.Locale.ROOT, "%d armor | %.1f toughness | %d durability", s.armor(), s.toughness(), s.durability());
                case CANISTER -> OdmEquipment.fuel(stack) + " / " + s.steamCapacity() + " mB steam";
                case ANCHOR -> String.format(java.util.Locale.ROOT, "%.2fx pull strength", s.force());
                case CABLE -> String.format(java.util.Locale.ROOT, "%.0f blocks range", s.range());
                case LAUNCHER -> String.format(java.util.Locale.ROOT, "%.2fx retraction | %.2fx efficiency", s.reel(), s.efficiency());
            };
            tooltip.add(Component.literal(stats).withStyle(ChatFormatting.GRAY));
            if (role != Role.FRAME) tooltip.add(Component.literal("Condition: "
                    + (s.durability() - OdmEquipment.wear(stack)) + " / " + s.durability())
                    .withStyle(OdmEquipment.usable(stack) ? ChatFormatting.GRAY : ChatFormatting.RED));
        }, () -> tooltip.add(Component.translatable("tooltip.silenttinkers.odm_blank").withStyle(ChatFormatting.GRAY)));
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return role == Role.CANISTER ? new OdmSteamHandler(stack) : null;
    }
}
