package com.anthonyahellman.silenttinkers.odm.grapple;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;

@Mod.EventBusSubscriber(modid = SilentTinkersMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GrappleEvents {
    private GrappleEvents() {
    }

    @SubscribeEvent
    public static void onJoin(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) GrappleState.reset(player);
    }

    @SubscribeEvent
    public static void onDimension(net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) GrappleState.reset(player);
    }

    @SubscribeEvent
    public static void onRespawn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) GrappleState.reset(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            GrappleState.tick(player);
        }
    }
}
