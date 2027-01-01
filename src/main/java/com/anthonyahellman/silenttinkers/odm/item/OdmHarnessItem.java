package com.anthonyahellman.silenttinkers.odm.item;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import com.anthonyahellman.silenttinkers.odm.client.model.OdmHarnessModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;
import java.util.List;
import java.util.UUID;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import javax.annotation.Nullable;

public final class OdmHarnessItem extends ArmorItem {
    public OdmHarnessItem() {
        super(ModArmorMaterials.ODM, Type.CHESTPLATE, new Properties().stacksTo(1));
    }

    private static final UUID ARMOR_ID = UUID.fromString("f19a4387-40cb-4a21-ae69-97bdd0d1b71e");

    @Override
    public int getMaxDamage(ItemStack stack) {
        return OdmEquipment.profile(stack).frame().durability();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.CHEST) return super.getAttributeModifiers(slot, stack);
        var frame = OdmEquipment.profile(stack).frame();
        return ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .put(Attributes.ARMOR, new AttributeModifier(ARMOR_ID, "ODM armor", frame.armor(), AttributeModifier.Operation.ADDITION))
                .put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(ARMOR_ID, "ODM toughness", frame.toughness(), AttributeModifier.Operation.ADDITION))
                .build();
    }

    @Override
    public boolean isValidRepairItem(ItemStack damaged, ItemStack repair) {
        for (ItemStack part : OdmEquipment.parts(damaged)) {
            if (part.getItem() instanceof OdmPartItem item && item.role() == OdmPartItem.Role.FRAME) {
                var source = OdmEquipment.readPart(part).orElseThrow().material();
                return ItemStack.isSameItemSameTags(source, repair);
            }
        }
        return super.isValidRepairItem(damaged, repair);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new OdmSteamHandler(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        var p = OdmEquipment.profile(stack);
        tooltip.add(Component.literal("Steam: " + OdmEquipment.fuel(stack) + " / " + p.capacity() + " mB"));
        tooltip.add(Component.literal(String.format(java.util.Locale.ROOT, "Range: %.0f / %.0f blocks | Max: %.1f blocks/s",
                p.range(true), p.range(false), p.maxSpeed() * 20)));
        for (ItemStack part : OdmEquipment.parts(stack)) {
            var data = OdmEquipment.readPart(part).orElseThrow();
            var line = Component.translatable(part.getDescriptionId()).append(": ").append(data.material().getHoverName());
            if (((OdmPartItem) part.getItem()).role() != OdmPartItem.Role.FRAME)
                line.append(" (" + (data.stats().durability() - OdmEquipment.wear(part)) + "/" + data.stats().durability() + ")");
            tooltip.add(line);
        }
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return SilentTinkersMod.MOD_ID + ":textures/entity/odm_harness.png";
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private OdmHarnessModel model;

            @Override
            @SuppressWarnings("unchecked")
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                           EquipmentSlot slot, HumanoidModel<?> original) {
                if (model == null) {
                    model = new OdmHarnessModel(Minecraft.getInstance().getEntityModels()
                            .bakeLayer(OdmHarnessModel.LAYER_LOCATION));
                }

                ((HumanoidModel<LivingEntity>) original).copyPropertiesTo(model);
                model.setAllVisible(false);
                model.body.visible = true;
                return model;
            }
        });
    }
}
