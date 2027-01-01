package com.anthonyahellman.silenttinkers.odm.grapple;

import com.anthonyahellman.silenttinkers.odm.network.GrappleInputPacket;
import com.anthonyahellman.silenttinkers.odm.network.MovementInputPacket;
import com.anthonyahellman.silenttinkers.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import com.anthonyahellman.silenttinkers.odm.item.OdmEquipment;
import static com.anthonyahellman.silenttinkers.odm.item.OdmPartItem.Role;
import com.anthonyahellman.silenttinkers.odm.item.OdmMaterialStats;
import com.anthonyahellman.silenttinkers.odm.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class GrappleState {
    private static final String ROOT_TAG = "odmgear_grapple";
    private static final double MIN_ROPE_LENGTH = 4.0D;
    private static final double MAX_ACCELERATION = 0.30D;
    private static final double BOOST_ACCELERATION = 0.12D;
    private static final double BOOST_REEL_SPEED = 0.24D;
    private static final double AUTO_DETACH_DISTANCE = 2.75D;

    private GrappleState() {
    }

    public static boolean hasHarness(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ODM_HARNESS.get());
    }

    private static ItemStack harness(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.CHEST);
    }

    public static void reset(ServerPlayer player) {
        clear(getState(player));
        ModNetwork.sync(player, null, null);
    }

    public static void handleInput(ServerPlayer player, GrappleInputPacket.Action action, Vec3 requestedTarget) {
        CompoundTag state = getState(player);
        if (!hasHarness(player)) {
            clear(state);
            return;
        }

        switch (action) {
            case TOGGLE_LEFT -> toggleCable(player, state, "left", requestedTarget);
            case TOGGLE_RIGHT -> toggleCable(player, state, "right", requestedTarget);
            case TOGGLE_AUTO_DETACH -> toggleAutoDetach(player, state);
            case BOOST_ON -> state.putBoolean("boost", true);
            case BOOST_OFF -> state.putBoolean("boost", false);
        }
        if (action == GrappleInputPacket.Action.TOGGLE_LEFT || action == GrappleInputPacket.Action.TOGGLE_RIGHT)
            sync(player, state);
    }

    public static void setMovementInput(ServerPlayer player, MovementInputPacket input) {
        if (!hasHarness(player)) return;
        CompoundTag state = getState(player);
        state.putBoolean("input_forward", input.forward());
        state.putBoolean("input_backward", input.backward());
        state.putBoolean("input_left", input.left());
        state.putBoolean("input_right", input.right());
        state.putBoolean("input_up", input.up());
        state.putBoolean("input_down", input.down());
    }

    public static void tick(ServerPlayer player) {
        CompoundTag state = getState(player);
        if (!hasHarness(player)) {
            clear(state);
            return;
        }

        boolean left = state.getBoolean("left_active");
        boolean right = state.getBoolean("right_active");
        ItemStack equipment = harness(player);
        if (!player.isCreative()) {
            if (left && !OdmEquipment.sideUsable(equipment, true)) {
                state.putBoolean("left_active", false); left = false; state.putInt("release_grace", 12);
                sync(player, state);
            }
            if (right && !OdmEquipment.sideUsable(equipment, false)) {
                state.putBoolean("right_active", false); right = false; state.putInt("release_grace", 12);
                sync(player, state);
            }
        }
        boolean hadReleaseGrace = state.getInt("release_grace") > 0;
        Vec3 velocity = applyReleaseGrace(player, state, player.getDeltaMovement());
        if (!left && !right) {
            if (hadReleaseGrace) {
                player.setDeltaMovement(velocity);
                player.hurtMarked = true;
            }
            return;
        }

        var profile = OdmEquipment.profile(harness(player));
        boolean boost = state.getBoolean("boost") && (player.isCreative()
                || (OdmEquipment.boostUsable(equipment) && OdmEquipment.consume(equipment, OdmMaterialStats.boostCost(profile.efficiency()))));
        boolean autoDetach = isAutoDetachEnabled(state);
        if (left) {
            velocity = tickCable(player, state, "left", velocity, boost ? BOOST_REEL_SPEED * profile.reel(true) : 0, autoDetach, profile.pull(true));
        }
        if (right) {
            velocity = tickCable(player, state, "right", velocity, boost ? BOOST_REEL_SPEED * profile.reel(false) : 0, autoDetach, profile.pull(false));
        }

        if (left != state.getBoolean("left_active") || right != state.getBoolean("right_active")) sync(player, state);
        if (boost) {
            velocity = velocity.add(player.getLookAngle().scale(BOOST_ACCELERATION * profile.boostMultiplier()));
            if (player.tickCount % 2 == 0) {
                Vec3 exhaust = player.position().add(player.getLookAngle().scale(-0.65D))
                        .add(0.0D, 0.85D, 0.0D);
                player.serverLevel().sendParticles(ParticleTypes.CLOUD,
                        exhaust.x, exhaust.y, exhaust.z, 2, 0.12D, 0.10D, 0.12D, 0.025D);
            }
        }

        if (!player.isCreative()) {
            for (String side : new String[]{"left", "right"}) {
                boolean active = state.getBoolean(side + "_active");
                int ticks = state.getInt(side + "_wear_ticks") + (active ? 1 : 0);
                if (ticks >= 40) {
                    OdmEquipment.wearComponent(equipment, Role.CABLE, side.equals("left"), 1);
                    OdmEquipment.wearComponent(equipment, Role.ANCHOR, side.equals("left"), 1);
                    ticks = 0;
                }
                state.putInt(side + "_wear_ticks", ticks);
            }
            int boostTicks = state.getInt("boost_wear_ticks") + (boost ? 1 : 0);
            if (boostTicks >= 40) {
                for (boolean side : new boolean[]{true, false}) {
                    OdmEquipment.wearComponent(equipment, Role.CANISTER, side, 1);
                    if (state.getBoolean((side ? "left" : "right") + "_active"))
                        OdmEquipment.wearComponent(equipment, Role.LAUNCHER, side, 1);
                }
                boostTicks = 0;
            }
            state.putInt("boost_wear_ticks", boostTicks);
        }
        velocity = applyDirectionalControl(player, state, velocity, boost);

        if (!player.onGround()) {
            velocity = velocity.add(0.0D, 0.052D, 0.0D);
        } else if (velocity.horizontalDistance() > 0.22D) {
            velocity = new Vec3(velocity.x * 0.995D, Math.max(velocity.y, 0.11D), velocity.z * 0.995D);
            player.fallDistance = 0.0F;
        }

        double speed = velocity.length();
        if (speed > profile.maxSpeed()) {
            velocity = velocity.scale(profile.maxSpeed() / speed);
        }

        player.setDeltaMovement(velocity);
        player.hurtMarked = true;
        player.fallDistance = Math.min(player.fallDistance, 3.0F);
    }

    private static Vec3 tickCable(ServerPlayer player, CompoundTag state, String side,
                                  Vec3 velocity, double reelSpeed, boolean autoDetach, double pull) {
        Vec3 anchor = readAnchor(state, side);
        BlockPos block = BlockPos.of(state.getLong(side + "_block"));
        if (!player.level().hasChunkAt(block) || player.level().getBlockState(block).getCollisionShape(player.level(), block).isEmpty()) {
            state.putBoolean(side + "_active", false);
            state.putInt("release_grace", 12);
            return velocity;
        }
        double distance = player.position().distanceTo(anchor);
        if (autoDetach && distance <= AUTO_DETACH_DISTANCE) {
            state.putBoolean(side + "_active", false);
            state.putInt("release_grace", 12);
            return velocity;
        }

        double ropeLength = Math.max(1.5D, state.getDouble(side + "_length") - reelSpeed);
        state.putDouble(side + "_length", ropeLength);
        return applyCableForce(player.position(), velocity, anchor, ropeLength, pull);
    }

    private static void toggleCable(ServerPlayer player, CompoundTag state, String side, Vec3 requestedTarget) {
        String activeKey = side + "_active";
        if (state.getBoolean(activeKey)) {
            state.putBoolean(activeKey, false);
            state.putInt("release_grace", 12);
            return;
        }

        if (!player.isCreative() && !OdmEquipment.sideUsable(harness(player), side.equals("left"))) return;
        Vec3 start = player.getEyePosition();
        double range = OdmEquipment.profile(harness(player)).range(side.equals("left"));
        if (requestedTarget == null || !Double.isFinite(requestedTarget.x) || !Double.isFinite(requestedTarget.y)
                || !Double.isFinite(requestedTarget.z)) return;
        Vec3 delta = requestedTarget.subtract(start);
        if (delta.length() > range + 0.01 || delta.lengthSqr() < 0.0001
                || delta.normalize().dot(player.getLookAngle()) < 0.70) return;
        Vec3 end = start.add(delta.normalize().scale(Math.min(range + .05, delta.length() + .35)));
        if (!player.level().hasChunkAt(BlockPos.containing(end))) return;
        BlockHitResult hit = player.level().clip(new ClipContext(
                start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        Vec3 anchor = hit.getLocation();
        if (start.distanceTo(anchor) > range + .01 || !player.level().hasChunkAt(hit.getBlockPos())
                || !player.level().getWorldBorder().isWithinBounds(hit.getBlockPos())) return;
        state.putLong(side + "_block", hit.getBlockPos().asLong());
        writeAnchor(state, side, anchor);
        state.putDouble(side + "_length", Math.max(MIN_ROPE_LENGTH,
                player.position().distanceTo(anchor) * 0.98D));
        state.putBoolean(activeKey, true);
        if (!player.isCreative()) {
            OdmEquipment.wearComponent(harness(player), Role.ANCHOR, side.equals("left"), 1);
            OdmEquipment.wearComponent(harness(player), Role.LAUNCHER, side.equals("left"), 1);
        }
    }

    private static void toggleAutoDetach(ServerPlayer player, CompoundTag state) {
        boolean enabled = !isAutoDetachEnabled(state);
        state.putBoolean("auto_detach", enabled);
        player.displayClientMessage(Component.literal("ODM auto-detach: " + (enabled ? "ON" : "OFF")), true);
    }

    private static boolean isAutoDetachEnabled(CompoundTag state) {
        return !state.contains("auto_detach") || state.getBoolean("auto_detach");
    }

    private static Vec3 applyCableForce(Vec3 playerPosition, Vec3 velocity, Vec3 anchor, double ropeLength, double pull) {
        Vec3 toAnchor = anchor.subtract(playerPosition);
        double distance = toAnchor.length();
        if (distance < 0.001D || distance <= ropeLength) {
            return velocity;
        }

        Vec3 direction = toAnchor.scale(1.0D / distance);
        double stretch = distance - ropeLength;
        Vec3 result = velocity.add(direction.scale(Math.min(MAX_ACCELERATION, 0.04D + stretch * 0.065D) * pull));

        double radialVelocity = result.dot(direction);
        if (radialVelocity < 0.0D) {
            result = result.add(direction.scale(-radialVelocity * 0.48D));
        }
        return result;
    }

    private static Vec3 applyReleaseGrace(ServerPlayer player, CompoundTag state, Vec3 velocity) {
        boolean grounded = player.onGround();
        int graceTicks = state.getInt("release_grace");
        if (!grounded && graceTicks > 0) {
            velocity = velocity.add(0.0D, 0.035D, 0.0D);
            state.putInt("release_grace", graceTicks - 1);
            player.fallDistance = Math.min(player.fallDistance, 2.0F);
        }
        return velocity;
    }

    private static Vec3 applyDirectionalControl(ServerPlayer player, CompoundTag state,
                                                Vec3 velocity, boolean boost) {
        Vec3 look = player.getLookAngle();
        Vec3 forward = new Vec3(look.x, 0.0D, look.z);
        if (forward.lengthSqr() < 0.0001D) {
            forward = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            forward = forward.normalize();
        }
        Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
        Vec3 input = Vec3.ZERO;
        if (state.getBoolean("input_forward")) input = input.add(forward);
        if (state.getBoolean("input_backward")) input = input.subtract(forward);
        if (state.getBoolean("input_left")) input = input.subtract(right);
        if (state.getBoolean("input_right")) input = input.add(right);
        if (state.getBoolean("input_up")) input = input.add(0.0D, 1.0D, 0.0D);
        if (state.getBoolean("input_down")) input = input.add(0.0D, -1.0D, 0.0D);

        if (input.lengthSqr() > 0.0001D) {
            double acceleration = boost ? 0.085D : 0.038D;
            velocity = velocity.add(input.normalize().scale(acceleration));
        }
        return velocity;
    }

    private static CompoundTag getState(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT_TAG)) {
            persistent.put(ROOT_TAG, new CompoundTag());
        }
        return persistent.getCompound(ROOT_TAG);
    }

    private static void writeAnchor(CompoundTag state, String side, Vec3 anchor) {
        state.putDouble(side + "_x", anchor.x);
        state.putDouble(side + "_y", anchor.y);
        state.putDouble(side + "_z", anchor.z);
    }

    private static Vec3 readAnchor(CompoundTag state, String side) {
        return new Vec3(state.getDouble(side + "_x"), state.getDouble(side + "_y"),
                state.getDouble(side + "_z"));
    }

    private static void sync(ServerPlayer player, CompoundTag state) {
        ModNetwork.sync(player, state.getBoolean("left_active") ? readAnchor(state, "left") : null,
                state.getBoolean("right_active") ? readAnchor(state, "right") : null);
    }

    private static void clear(CompoundTag state) {
        state.putInt("release_grace", 0);
        for (String key : new String[]{"forward","backward","left","right","up","down"})
            state.putBoolean("input_" + key, false);
        state.putBoolean("left_active", false);
        state.putBoolean("right_active", false);
        state.putBoolean("boost", false);
    }
}
