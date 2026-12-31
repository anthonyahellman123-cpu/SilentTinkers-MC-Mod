package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import com.anthonyahellman.silenttinkers.material.TraitAdapterPlan;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** The stock diamond-ore surprise: one randomly chosen animal, no change to ore loot. */
@Mod.EventBusSubscriber(modid = SilentTinkersMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class JabberwockyModifier extends Modifier {
    private static final ModifierId JABBERWOCKY = new ModifierId(TraitAdapterPlan.JABBERWOCKY_MODIFIER);
    private static final ModifierId SILKY = new ModifierId(TraitAdapterPlan.SILKY_MODIFIER);
    static final int ANIMAL_COUNT = 7;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.getPlayer() == null
                || event.getPlayer().isCreative()) return;
        ItemStack stack = event.getPlayer().getMainHandItem();
        if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE) || !stack.is(TinkerTags.Items.HARVEST)) return;

        var tool = ToolStack.from(stack);
        if (!shouldSpawn(event.getState().is(Tags.Blocks.ORES_DIAMOND),
                stack.isCorrectToolForDrops(event.getState()), tool.isBroken(), tool.getModifierLevel(JABBERWOCKY),
                tool.getModifierLevel(SILKY) > 0 || stack.getItem().getEnchantmentLevel(stack, Enchantments.SILK_TOUCH) > 0)) return;

        Entity animal = animalType(level.random.nextInt(ANIMAL_COUNT)).create(level);
        if (animal != null) {
            animal.moveTo(event.getPos().getX() + 0.5, event.getPos().getY(), event.getPos().getZ() + 0.5);
            level.addFreshEntity(animal);
        }
    }

    static boolean shouldSpawn(boolean diamondOre, boolean effectiveTool, boolean broken, int level, boolean silky) {
        return diamondOre && effectiveTool && !broken && level > 0 && !silky;
    }

    private static EntityType<?> animalType(int index) {
        return switch (index) {
            case 0 -> EntityType.WOLF;
            case 1 -> EntityType.CAT;
            case 2 -> EntityType.RABBIT;
            case 3 -> EntityType.CHICKEN;
            case 4 -> EntityType.COD;
            case 5 -> EntityType.SALMON;
            case 6 -> EntityType.PUFFERFISH;
            default -> throw new IllegalArgumentException("Unknown animal index: " + index);
        };
    }
}
