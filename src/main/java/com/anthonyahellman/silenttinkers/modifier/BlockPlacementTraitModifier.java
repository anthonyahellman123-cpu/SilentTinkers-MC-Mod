package com.anthonyahellman.silenttinkers.modifier;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.BlockInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Stock SG placement and grass-to-path interactions, using the Tinkers/Forge use pipeline. */
public final class BlockPlacementTraitModifier extends Modifier implements BlockInteractionModifierHook {
    private final Profile profile;

    public BlockPlacementTraitModifier(Profile profile) {
        this.profile = Objects.requireNonNull(profile);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BLOCK_INTERACT);
    }

    @Override
    public int getPriority() {
        // Give ordinary Tinkers right-click abilities priority. The path conversion
        // should have a chance before generated blocks consume the same click.
        return profile == Profile.ROAD_MAKER ? 70 : 60;
    }

    @Override
    public InteractionResult afterBlockUse(IToolStackView tool, ModifierEntry modifier, UseOnContext context,
                                            InteractionSource source) {
        Level world = context.getLevel();
        Player player = context.getPlayer();
        if (player == null || player.isSpectator() || !player.getAbilities().mayBuild
                || source != InteractionSource.RIGHT_CLICK || modifier.getLevel() <= 0
                || tool.isBroken() || !tool.hasTag(TinkerTags.Items.DURABILITY)
                || !(tool.hasTag(TinkerTags.Items.MELEE) || tool.hasTag(TinkerTags.Items.HARVEST))
                || player.getCooldowns().isOnCooldown(context.getItemInHand().getItem())
                || !tool.getHook(ToolHooks.INTERACTION).canInteract(tool, modifier.getId(), source)) {
            return InteractionResult.PASS;
        }

        // A normal Forge ItemStack.useOn owns snapshot capture and permission events.
        // Calling fakeStack.useOn here would start a nested capture and could bypass
        // restoration. Refuse addon paths that don't have a server transaction.
        if (!world.isClientSide && !world.captureBlockSnapshots) return InteractionResult.PASS;

        return profile == Profile.ROAD_MAKER
                ? convertPaths(tool, modifier, context, player)
                : placeBlock(tool, modifier, context, player);
    }

    private InteractionResult placeBlock(IToolStackView tool, ModifierEntry modifier, UseOnContext context,
                                         Player player) {
        Level world = context.getLevel();
        if (!hasReserve(tool.getCurrentDurability(), profile.cost, false)) return InteractionResult.PASS;
        Block block = ForgeRegistries.BLOCKS.getValue(profile.blockId());
        if (block == null || block == Blocks.AIR) return InteractionResult.PASS;

        ItemStack generated = new ItemStack(block);
        InteractionResult result;
        if (generated.getItem() instanceof BlockItem item) {
            // Use the block item's real directional state, collision and replaceability
            // logic with an ephemeral stack, not a nested Forge ItemStack.useOn.
            BlockPlaceContext placement = new BlockPlaceContext(new GeneratedContext(context, player, generated));
            BlockPos pos = placement.getClickedPos();
            if (!placement.canPlace() || !mayChange(context, player, pos)) return InteractionResult.PASS;
            if (world.isClientSide) return InteractionResult.SUCCESS;
            result = item.place(placement);
        } else {
            // Fire and itemless phantom lights use the face-adjacent position.
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            if (!mayChange(context, player, pos)) return InteractionResult.PASS;
            BlockState state;
            if (block instanceof BaseFireBlock) {
                if (!BaseFireBlock.canBePlacedAt(world, pos, context.getHorizontalDirection())) return InteractionResult.PASS;
                state = BaseFireBlock.getState(world, pos);
            } else {
                state = block.defaultBlockState();
                if (!world.getBlockState(pos).canBeReplaced() || !state.canSurvive(world, pos)
                        || !world.isUnobstructed(state, pos, CollisionContext.of(player))) return InteractionResult.PASS;
            }
            if (world.isClientSide) return InteractionResult.SUCCESS;
            if (!world.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE)) return InteractionResult.PASS;
            world.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
            if (profile == Profile.IGNITE) {
                world.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1f, 1f);
            } else {
                world.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_STEP, SoundSource.BLOCKS, 0.75f, 0.5f);
            }
            result = InteractionResult.CONSUME;
        }

        if (result.consumesAction()) {
            charge(tool, context, player, profile.cost);
            if (profile.cooldown > 0) player.getCooldowns().addCooldown(context.getItemInHand().getItem(), profile.cooldown);
        }
        return result;
    }

    private static InteractionResult convertPaths(IToolStackView tool, ModifierEntry modifier,
                                                   UseOnContext context, Player player) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;
        Level world = context.getLevel();
        BlockState path = Blocks.DIRT_PATH.defaultBlockState();
        List<BlockPos> positions = new ArrayList<>(9);
        BlockPos center = context.getClickedPos();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos pos = center.offset(x, 0, z);
                if (mayChange(context, player, pos) && world.getBlockState(pos).is(Blocks.GRASS_BLOCK)
                        && world.getBlockEntity(pos) == null && path.canSurvive(world, pos)) positions.add(pos);
            }
        }
        if (positions.isEmpty() || !hasReserve(tool.getCurrentDurability(), pathCost(positions.size()), true)) {
            return InteractionResult.PASS;
        }
        if (world.isClientSide) return InteractionResult.SUCCESS;

        int changed = 0;
        for (BlockPos pos : positions) {
            if (world.setBlock(pos, path, Block.UPDATE_ALL_IMMEDIATE)) changed++;
        }
        if (changed == 0) return InteractionResult.PASS;
        charge(tool, context, player, pathCost(changed));
        world.playSound(null, center, SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, 1f, 1f);
        return InteractionResult.CONSUME;
    }

    private static boolean mayChange(UseOnContext context, Player player, BlockPos pos) {
        Level world = context.getLevel();
        return world.hasChunkAt(pos) && !world.isOutsideBuildHeight(pos)
                && world.getWorldBorder().isWithinBounds(pos)
                && world.mayInteract(player, pos)
                && player.mayUseItemAt(pos, context.getClickedFace(), context.getItemInHand());
    }

    private static void charge(IToolStackView tool, UseOnContext context,
                               Player player, int cost) {
        if (cost > 0 && ToolDamageUtil.damage(tool, cost, player, context.getItemInHand())) {
            player.broadcastBreakEvent(context.getHand());
        }
    }

    static int pathCost(int count) {
        return (Math.max(0, Math.min(9, count)) + 1) / 2;
    }

    static boolean hasReserve(int remaining, int cost, boolean path) {
        // Exact stock inequalities: placer leaves > cost+1 remaining; path leaves > cost.
        return cost >= 0 && (long) remaining > (long) cost + (path ? 0 : 1);
    }

    public static boolean refractiveAvailable() {
        Block block = ForgeRegistries.BLOCKS.getValue(Profile.REFRACTIVE.blockId());
        return block != null && block != Blocks.AIR;
    }

    private static final class GeneratedContext extends UseOnContext {
        GeneratedContext(UseOnContext original, Player player, ItemStack generated) {
            super(original.getLevel(), player, original.getHand(), generated,
                    new BlockHitResult(original.getClickLocation(), original.getClickedFace(),
                            original.getClickedPos(), original.isInside()));
        }
    }

    public enum Profile {
        CRACKLER("minecraft:basalt", 3, 0),
        FLOATSTONER("minecraft:end_stone", 3, 0),
        IGNITE("minecraft:fire", 1, 0),
        RACKER("minecraft:netherrack", 3, 0),
        REFRACTIVE("silentgear:phantom_light", 5, 0),
        TERMINUS("minecraft:stone", 3, 0),
        VULCAN("minecraft:obsidian", 20, 100),
        ROAD_MAKER("minecraft:dirt_path", 0, 0);

        private final String block;
        final int cost;
        final int cooldown;

        Profile(String block, int cost, int cooldown) {
            this.block = block;
            this.cost = cost;
            this.cooldown = cooldown;
        }

        ResourceLocation blockId() {
            return new ResourceLocation(block);
        }
    }
}
