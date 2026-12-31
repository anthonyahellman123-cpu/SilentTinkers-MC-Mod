package com.anthonyahellman.silenttinkers.modifier;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import com.anthonyahellman.silenttinkers.material.TraitAdapterPlan;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** The stock Confetti death trigger checks either hand; one event produces one celebration. */
@Mod.EventBusSubscriber(modid = SilentTinkersMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ConfettiModifier extends Modifier {
    private static final ModifierId CONFETTI = new ModifierId(TraitAdapterPlan.CONFETTI_MODIFIER);

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player) || player.level().isClientSide) return;
        int rockets = rocketCount(hasTrait(player.getMainHandItem()), hasTrait(player.getOffhandItem()));
        if (rockets == 0) return;

        var target = event.getEntity();
        for (int i = 0; i < rockets; i++) {
            FireworkRocketEntity rocket = new FireworkRocketEntity(player.level(),
                    target.getX(), target.getEyeY(), target.getZ(), createFirework(player.getRandom()));
            player.level().addFreshEntity(rocket);
        }
    }

    private static boolean hasTrait(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE) || !stack.is(TinkerTags.Items.MELEE_WEAPON)) return false;
        var tool = ToolStack.from(stack);
        return !tool.isBroken() && tool.getModifierLevel(CONFETTI) > 0;
    }

    static int rocketCount(boolean mainHand, boolean offHand) {
        return mainHand || offHand ? 3 : 0;
    }

    private static ItemStack createFirework(RandomSource random) {
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
        CompoundTag fireworks = stack.getOrCreateTagElement("Fireworks");
        fireworks.putByte("Flight", (byte) (random.nextInt(3) + 1));

        CompoundTag explosion = new CompoundTag();
        explosion.putByte("Type", (byte) random.nextInt(FireworkRocketItem.Shape.values().length));
        int[] colors = new int[random.nextInt(4) + 1];
        for (int i = 0; i < colors.length; i++) {
            colors[i] = DyeColor.values()[random.nextInt(DyeColor.values().length)].getFireworkColor();
        }
        // Vanilla's fireworks format uses an int array for RGB colors.
        explosion.putIntArray("Colors", colors);
        ListTag entries = new ListTag();
        entries.add(explosion);
        fireworks.put("Explosions", entries);
        return stack;
    }
}
