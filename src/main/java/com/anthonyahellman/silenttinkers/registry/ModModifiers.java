package com.anthonyahellman.silenttinkers.registry;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import com.anthonyahellman.silenttinkers.modifier.CompositeAlloyModifier;
import com.anthonyahellman.silenttinkers.modifier.PixieModifier;
import com.anthonyahellman.silenttinkers.modifier.VenomModifier;
import com.anthonyahellman.silenttinkers.modifier.DurabilityTraitModifier;
import com.anthonyahellman.silenttinkers.modifier.RepairTraitModifier;
import com.anthonyahellman.silenttinkers.modifier.IndestructibleModifier;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

public final class ModModifiers {
    public static final ModifierDeferredRegister MODIFIERS =
            ModifierDeferredRegister.create(SilentTinkersMod.MOD_ID);

    public static final StaticModifier<CompositeAlloyModifier> COMPOSITE_ALLOY =
            MODIFIERS.register("composite_alloy", CompositeAlloyModifier::new);
    public static final StaticModifier<PixieModifier> PIXIE =
            MODIFIERS.register("pixie", PixieModifier::new);

    public static final StaticModifier<VenomModifier> VENOM =
            MODIFIERS.register("venom", VenomModifier::new);

    public static final StaticModifier<DurabilityTraitModifier> BENDING =
            MODIFIERS.register("bending", () -> new DurabilityTraitModifier(DurabilityTraitModifier.Profile.BENDING));
    public static final StaticModifier<DurabilityTraitModifier> BRITTLE =
            MODIFIERS.register("brittle", () -> new DurabilityTraitModifier(DurabilityTraitModifier.Profile.BRITTLE));
    public static final StaticModifier<DurabilityTraitModifier> FLEXIBLE =
            MODIFIERS.register("flexible", () -> new DurabilityTraitModifier(DurabilityTraitModifier.Profile.FLEXIBLE));
    public static final StaticModifier<DurabilityTraitModifier> MALLEABLE =
            MODIFIERS.register("malleable", () -> new DurabilityTraitModifier(DurabilityTraitModifier.Profile.MALLEABLE));
    public static final StaticModifier<DurabilityTraitModifier> STURDY =
            MODIFIERS.register("sturdy", () -> new DurabilityTraitModifier(DurabilityTraitModifier.Profile.STURDY));
    public static final StaticModifier<RepairTraitModifier> RENEW =
            MODIFIERS.register("renew", () -> new RepairTraitModifier(RepairTraitModifier.Profile.RENEW));
    public static final StaticModifier<RepairTraitModifier> STELLAR =
            MODIFIERS.register("stellar", () -> new RepairTraitModifier(RepairTraitModifier.Profile.STELLAR));
    public static final StaticModifier<IndestructibleModifier> INDESTRUCTIBLE =
            MODIFIERS.register("indestructible", IndestructibleModifier::new);

    private ModModifiers() {}
}
