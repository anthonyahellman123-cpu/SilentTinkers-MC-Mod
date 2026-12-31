package com.anthonyahellman.silenttinkers.odm.item;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import com.anthonyahellman.silenttinkers.registry.ModFluids;

import javax.annotation.Nullable;

/** Input-only steam conversion: the external fluid is never re-exported. */
public final class OdmSteamHandler implements IFluidHandlerItem, ICapabilityProvider {
    private static final TagKey<Fluid> STEAM = TagKey.create(Registries.FLUID, new ResourceLocation("forge", "steam"));
    private final ItemStack stack;
    private final LazyOptional<IFluidHandlerItem> cap = LazyOptional.of(() -> this);

    private LazyOptional<Object> gas;

    public OdmSteamHandler(ItemStack stack) { this.stack = stack; }
    @Override public ItemStack getContainer() { return stack; }
    @Override public int getTanks() { return 1; }
    @Override public int getTankCapacity(int tank) { return tank == 0 ? OdmEquipment.capacity(stack) : 0; }
    @Override public FluidStack getFluidInTank(int tank) {
        // Report a tagged steam representative if installed, independent of source.
        if (tank != 0 || OdmEquipment.fuel(stack) == 0) return FluidStack.EMPTY;
        return new FluidStack(ModFluids.STEAM.get(), OdmEquipment.fuel(stack));
    }
    @Override public boolean isFluidValid(int tank, FluidStack fluid) {
        return tank == 0 && !fluid.isEmpty() && fluid.getFluid().is(STEAM);
    }
    @Override public int fill(FluidStack resource, FluidAction action) {
        if (!isFluidValid(0, resource) || stack.getCount() != 1) return 0;
        return OdmEquipment.acceptFuel(stack, resource.getAmount(), action.execute());
    }
    @Override public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
    @Override public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER_ITEM) return cap.cast();
        if (OdmMekanismSteam.matches(capability)) {
            if (gas == null) gas = OdmMekanismSteam.create(stack);
            return gas.cast();
        }
        return LazyOptional.empty();
    }
}
