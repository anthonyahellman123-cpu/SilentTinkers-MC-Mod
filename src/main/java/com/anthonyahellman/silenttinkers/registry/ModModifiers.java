package com.anthonyahellman.silenttinkers.registry;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import com.anthonyahellman.silenttinkers.modifier.CompositeAlloyModifier;
import com.anthonyahellman.silenttinkers.modifier.PixieModifier;
import com.anthonyahellman.silenttinkers.modifier.VenomModifier;
import com.anthonyahellman.silenttinkers.modifier.DurabilityTraitModifier;
import com.anthonyahellman.silenttinkers.modifier.RepairTraitModifier;
import com.anthonyahellman.silenttinkers.modifier.IndestructibleModifier;
import com.anthonyahellman.silenttinkers.modifier.ConditionalDamageTraitModifier;
import com.anthonyahellman.silenttinkers.modifier.MiningSpeedTraitModifier;
import com.anthonyahellman.silenttinkers.modifier.AncientModifier;
import com.anthonyahellman.silenttinkers.modifier.FieryModifier;
import com.anthonyahellman.silenttinkers.modifier.BonusDropsTraitModifier;
import com.anthonyahellman.silenttinkers.modifier.HeldAttributeTraitModifier;
import com.anthonyahellman.silenttinkers.modifier.SelectedEffectTraitModifier;
import com.anthonyahellman.silenttinkers.modifier.ConfettiModifier;
import com.anthonyahellman.silenttinkers.modifier.JabberwockyModifier;
import com.anthonyahellman.silenttinkers.modifier.BlockPlacementTraitModifier;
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

    public static final StaticModifier<ConditionalDamageTraitModifier> HOLY =
            MODIFIERS.register("holy", () -> new ConditionalDamageTraitModifier(ConditionalDamageTraitModifier.Profile.HOLY));
    public static final StaticModifier<ConditionalDamageTraitModifier> CHILLED =
            MODIFIERS.register("chilled", () -> new ConditionalDamageTraitModifier(ConditionalDamageTraitModifier.Profile.CHILLED));
    public static final StaticModifier<ConditionalDamageTraitModifier> ADAMANT =
            MODIFIERS.register("adamant", () -> new ConditionalDamageTraitModifier(ConditionalDamageTraitModifier.Profile.ADAMANT));
    public static final StaticModifier<ConditionalDamageTraitModifier> AQUATIC =
            MODIFIERS.register("aquatic", () -> new ConditionalDamageTraitModifier(ConditionalDamageTraitModifier.Profile.AQUATIC));
    public static final StaticModifier<MiningSpeedTraitModifier> GREEDY =
            MODIFIERS.register("greedy", () -> new MiningSpeedTraitModifier(MiningSpeedTraitModifier.Profile.GREEDY));
    public static final StaticModifier<MiningSpeedTraitModifier> LUSTROUS =
            MODIFIERS.register("lustrous", () -> new MiningSpeedTraitModifier(MiningSpeedTraitModifier.Profile.LUSTROUS));
    public static final StaticModifier<AncientModifier> ANCIENT =
            MODIFIERS.register("ancient", AncientModifier::new);
    public static final StaticModifier<FieryModifier> FIERY =
            MODIFIERS.register("fiery", FieryModifier::new);

    public static final StaticModifier<BonusDropsTraitModifier> GOLD_DIGGER =
            MODIFIERS.register("gold_digger", () -> new BonusDropsTraitModifier(BonusDropsTraitModifier.Profile.GOLD_DIGGER));
    public static final StaticModifier<BonusDropsTraitModifier> IMPERIAL =
            MODIFIERS.register("imperial", () -> new BonusDropsTraitModifier(BonusDropsTraitModifier.Profile.IMPERIAL));
    public static final StaticModifier<HeldAttributeTraitModifier> LUCKY =
            MODIFIERS.register("lucky", () -> new HeldAttributeTraitModifier(HeldAttributeTraitModifier.Profile.LUCKY));
    public static final StaticModifier<HeldAttributeTraitModifier> CURSED =
            MODIFIERS.register("cursed", () -> new HeldAttributeTraitModifier(HeldAttributeTraitModifier.Profile.CURSED));
    public static final StaticModifier<HeldAttributeTraitModifier> REACH =
            MODIFIERS.register("reach", () -> new HeldAttributeTraitModifier(HeldAttributeTraitModifier.Profile.REACH));
    public static final StaticModifier<HeldAttributeTraitModifier> SWIFT_SWIM =
            MODIFIERS.register("swift_swim", () -> new HeldAttributeTraitModifier(HeldAttributeTraitModifier.Profile.SWIFT_SWIM));

    public static final StaticModifier<SelectedEffectTraitModifier> CURE_POISON =
            MODIFIERS.register("cure_poison", () -> new SelectedEffectTraitModifier(SelectedEffectTraitModifier.Profile.CURE_POISON));
    public static final StaticModifier<SelectedEffectTraitModifier> CURE_WITHER =
            MODIFIERS.register("cure_wither", () -> new SelectedEffectTraitModifier(SelectedEffectTraitModifier.Profile.CURE_WITHER));
    public static final StaticModifier<SelectedEffectTraitModifier> MIGHTY =
            MODIFIERS.register("mighty", () -> new SelectedEffectTraitModifier(SelectedEffectTraitModifier.Profile.MIGHTY));
    public static final StaticModifier<ConfettiModifier> CONFETTI =
            MODIFIERS.register("confetti", ConfettiModifier::new);
    public static final StaticModifier<JabberwockyModifier> JABBERWOCKY =
            MODIFIERS.register("jabberwocky", JabberwockyModifier::new);

    public static final StaticModifier<BlockPlacementTraitModifier> CRACKLER =
            MODIFIERS.register("crackler", () -> new BlockPlacementTraitModifier(BlockPlacementTraitModifier.Profile.CRACKLER));
    public static final StaticModifier<BlockPlacementTraitModifier> FLOATSTONER =
            MODIFIERS.register("floatstoner", () -> new BlockPlacementTraitModifier(BlockPlacementTraitModifier.Profile.FLOATSTONER));
    public static final StaticModifier<BlockPlacementTraitModifier> IGNITE =
            MODIFIERS.register("ignite", () -> new BlockPlacementTraitModifier(BlockPlacementTraitModifier.Profile.IGNITE));
    public static final StaticModifier<BlockPlacementTraitModifier> RACKER =
            MODIFIERS.register("racker", () -> new BlockPlacementTraitModifier(BlockPlacementTraitModifier.Profile.RACKER));
    public static final StaticModifier<BlockPlacementTraitModifier> REFRACTIVE =
            MODIFIERS.register("refractive", () -> new BlockPlacementTraitModifier(BlockPlacementTraitModifier.Profile.REFRACTIVE));
    public static final StaticModifier<BlockPlacementTraitModifier> TERMINUS =
            MODIFIERS.register("terminus", () -> new BlockPlacementTraitModifier(BlockPlacementTraitModifier.Profile.TERMINUS));
    public static final StaticModifier<BlockPlacementTraitModifier> VULCAN =
            MODIFIERS.register("vulcan", () -> new BlockPlacementTraitModifier(BlockPlacementTraitModifier.Profile.VULCAN));
    public static final StaticModifier<BlockPlacementTraitModifier> ROAD_MAKER =
            MODIFIERS.register("road_maker", () -> new BlockPlacementTraitModifier(BlockPlacementTraitModifier.Profile.ROAD_MAKER));

    public static final StaticModifier<com.anthonyahellman.silenttinkers.modifier.MagmaticModifier> MAGMATIC =
            MODIFIERS.register("magmatic", com.anthonyahellman.silenttinkers.modifier.MagmaticModifier::new);

    public static final StaticModifier<com.anthonyahellman.silenttinkers.modifier.FireproofModifier> FIREPROOF =
            MODIFIERS.register("fireproof", com.anthonyahellman.silenttinkers.modifier.FireproofModifier::new);

    private ModModifiers() {}
}
