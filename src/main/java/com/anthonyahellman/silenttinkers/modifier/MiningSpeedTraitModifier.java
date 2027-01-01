package com.anthonyahellman.silenttinkers.modifier;

import net.minecraft.core.Direction;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Objects;

/** Contextual mining bonuses, not baked into the material's numeric stat snapshot. */
public final class MiningSpeedTraitModifier extends Modifier implements BreakSpeedModifierHook {
    private final Profile profile;

    public MiningSpeedTraitModifier(Profile profile) {
        this.profile = Objects.requireNonNull(profile);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BREAK_SPEED);
    }

    @Override
    public void onBreakSpeed(IToolStackView tool, ModifierEntry modifier, PlayerEvent.BreakSpeed event,
                             Direction sideHit, boolean isEffective, float miningSpeedModifier) {
        var player = event.getEntity();
        if (!isEffective || !tool.hasTag(TinkerTags.Items.HARVEST)
                || tool.getItem() != player.getMainHandItem().getItem()
                || !player.getMainHandItem().isCorrectToolForDrops(event.getState())) return;
        float speed = event.getNewSpeed();
        int level = modifier.getLevel();
        if (profile == Profile.GREEDY) {
            event.setNewSpeed(greedySpeed(speed, level, event.getState().is(Tags.Blocks.ORES)));
        } else if (speed > 0) {
            int sky = player.level().getBrightness(LightLayer.SKY, player.blockPosition());
            int block = player.level().getBrightness(LightLayer.BLOCK, player.blockPosition());
            event.setNewSpeed(speed + lustrousBonus(level, sky, block));
        }
    }

    public enum Profile { GREEDY, LUSTROUS }

    static float greedySpeed(float speed, int level, boolean ore) {
        int bounded = Math.max(0, Math.min(4, level));
        return speed > 0 && ore && bounded > 0 ? speed * 1.2f * bounded : speed;
    }

    static int lustrousBonus(int level, int skyLight, int blockLight) {
        int sky = Math.max(0, Math.min(15, skyLight));
        int block = Math.max(0, Math.min(15, blockLight));
        int light = Math.max(sky, block * 3 / 4);
        return 4 * Math.max(0, Math.min(4, level)) * light / 15;
    }
}
