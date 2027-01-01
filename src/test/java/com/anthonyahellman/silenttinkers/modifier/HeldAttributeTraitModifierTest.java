package com.anthonyahellman.silenttinkers.modifier;

import net.minecraft.world.entity.EquipmentSlot;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class HeldAttributeTraitModifierTest {
    @Test
    void stockValuesApplyInEitherHandOnlyAndCapAtBridgeLevelFour() {
        for (var slot : new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
            for (int level = 1; level <= 4; level++) {
                assertEquals(level * 0.5, HeldAttributeTraitModifier.Profile.LUCKY.value(level, slot), 1e-6);
                assertEquals(-level * 0.5, HeldAttributeTraitModifier.Profile.CURSED.value(level, slot), 1e-6);
                assertEquals(level * 0.5, HeldAttributeTraitModifier.Profile.REACH.value(level, slot), 1e-6);
                assertEquals(level * 0.2, HeldAttributeTraitModifier.Profile.SWIFT_SWIM.value(level, slot), 1e-6);
            }
            for (var profile : HeldAttributeTraitModifier.Profile.values()) {
                assertEquals(0.0, profile.value(0, slot));
                assertEquals(0.0, profile.value(-1, slot));
                assertEquals(profile.value(4, slot), profile.value(9, slot));
            }
        }
        for (var profile : HeldAttributeTraitModifier.Profile.values()) {
            for (var slot : EquipmentSlot.values()) {
                if (slot.getType() != EquipmentSlot.Type.HAND) assertEquals(0.0, profile.value(4, slot));
            }
        }
    }

    @Test
    void attributeIdentifiersAreStableAndDoNotCollideAcrossTraitsOrHands() {
        var ids = new HashSet<UUID>();
        for (var profile : HeldAttributeTraitModifier.Profile.values()) {
            for (var slot : new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
                assertTrue(ids.add(profile.uuid(slot)));
                assertEquals(profile.uuid(slot), profile.uuid(slot));
            }
        }
        assertEquals(8, ids.size());
    }
}
