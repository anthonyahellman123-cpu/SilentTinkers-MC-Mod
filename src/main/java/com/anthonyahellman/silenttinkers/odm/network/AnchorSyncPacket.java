package com.anthonyahellman.silenttinkers.odm.network;

import com.anthonyahellman.silenttinkers.odm.client.ClientGrappleState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** Server-authoritative anchor acknowledgements; rejected targets cannot leave ghost lines. */
public record AnchorSyncPacket(Vec3 left, Vec3 right) {
    public static void encode(AnchorSyncPacket packet, FriendlyByteBuf buffer) {
        write(buffer, packet.left); write(buffer, packet.right);
    }
    public static AnchorSyncPacket decode(FriendlyByteBuf buffer) {
        return new AnchorSyncPacket(read(buffer), read(buffer));
    }
    private static void write(FriendlyByteBuf b, Vec3 v) {
        b.writeBoolean(v != null);
        if (v != null) { b.writeDouble(v.x); b.writeDouble(v.y); b.writeDouble(v.z); }
    }
    private static Vec3 read(FriendlyByteBuf b) {
        return b.readBoolean() ? new Vec3(b.readDouble(), b.readDouble(), b.readDouble()) : null;
    }
    public static void handle(AnchorSyncPacket packet, Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientGrappleState.sync(packet.left, packet.right));
        context.get().setPacketHandled(true);
    }
}
