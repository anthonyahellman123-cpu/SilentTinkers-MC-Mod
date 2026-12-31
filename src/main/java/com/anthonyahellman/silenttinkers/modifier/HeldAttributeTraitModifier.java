package com.anthonyahellman.silenttinkers.modifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;

/** Silent Gear's stock additive attribute traits for tools held in either hand. */
public final class HeldAttributeTraitModifier extends Modifier implements AttributesModifierHook {
    private final Profile profile;

    public HeldAttributeTraitModifier(Profile profile) {
        this.profile = Objects.requireNonNull(profile);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES);
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot,
                              BiConsumer<Attribute, AttributeModifier> consumer) {
        double value = profile.value(modifier.getLevel(), slot);
        if (value == 0.0 || tool.isBroken()) return;
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(profile.attributeId);
        if (attribute != null) {
            consumer.accept(attribute, new AttributeModifier(profile.uuid(slot),
                    "silenttinkers." + profile.id, value, AttributeModifier.Operation.ADDITION));
        }
    }

    public enum Profile {
        LUCKY("lucky", "minecraft:generic.luck", 0.5f, 1f, 1.5f, 2f),
        CURSED("cursed", "minecraft:generic.luck", -0.5f, -1f, -1.5f, -2f),
        REACH("reach", "forge:block_reach", 0.5f, 1f, 1.5f, 2f),
        SWIFT_SWIM("swift_swim", "forge:swim_speed", 0.2f, 0.4f, 0.6f, 0.8f);

        private final String id;
        private final ResourceLocation attributeId;
        private final float[] values;

        Profile(String id, String attributeId, float... values) {
            this.id = id;
            this.attributeId = new ResourceLocation(attributeId);
            this.values = values;
        }

        double value(int level, EquipmentSlot slot) {
            if (level <= 0 || slot.getType() != EquipmentSlot.Type.HAND) return 0.0;
            return values[Math.min(level, values.length) - 1];
        }

        UUID uuid(EquipmentSlot slot) {
            // Distinct hands and traits stack without replacing one another.
            // Stable across rebuilds and independent of trait level.
            return UUID.nameUUIDFromBytes(("silenttinkers:" + id + "/" + slot.getName()
                    + "/" + attributeId).getBytes(StandardCharsets.UTF_8));
        }
    }
}
