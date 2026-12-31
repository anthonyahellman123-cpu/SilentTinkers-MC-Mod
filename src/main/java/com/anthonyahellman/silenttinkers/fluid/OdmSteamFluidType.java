package com.anthonyahellman.silenttinkers.fluid;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import java.util.function.Consumer;

/** Tank-only steam; no placeable block or bucket. */
public final class OdmSteamFluidType extends FluidType {
    public OdmSteamFluidType(Properties properties) { super(properties); }
    @Override public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() { return new ResourceLocation("minecraft", "block/water_still"); }
            @Override public ResourceLocation getFlowingTexture() { return new ResourceLocation("minecraft", "block/water_flow"); }
            @Override public int getTintColor() { return 0xFFDDE8EE; }
        });
    }
}
