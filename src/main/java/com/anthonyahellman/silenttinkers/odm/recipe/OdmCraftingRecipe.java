package com.anthonyahellman.silenttinkers.odm.recipe;

import com.anthonyahellman.silenttinkers.odm.item.OdmEquipment;
import com.anthonyahellman.silenttinkers.odm.item.OdmHarnessItem;
import com.anthonyahellman.silenttinkers.odm.item.OdmMaterialResolver;
import com.anthonyahellman.silenttinkers.odm.item.OdmPartItem;
import com.anthonyahellman.silenttinkers.registry.ModItems;
import com.anthonyahellman.silenttinkers.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Special recipes preserve the exact input composition and never consume extra slots. */
public final class OdmCraftingRecipe extends CustomRecipe {
    public enum Operation { BIND, ASSEMBLE, REFILL, SWAP_CANISTER, TRANSFER_STEAM, REPAIR_PART }
    private final Operation operation;
    public OdmCraftingRecipe(ResourceLocation id, CraftingBookCategory category, Operation operation) {
        super(id, category);
        this.operation = operation;
    }

    @Override public boolean matches(CraftingContainer grid, Level level) { return !result(grid).isEmpty(); }

    @Override public ItemStack assemble(CraftingContainer grid, RegistryAccess registries) { return result(grid); }

    private ItemStack result(CraftingContainer grid) {
        List<ItemStack> inputs = new ArrayList<>();
        for (int i = 0; i < grid.getContainerSize(); i++) if (!grid.getItem(i).isEmpty()) inputs.add(grid.getItem(i));
        return switch (operation) {
            case BIND -> bind(inputs);
            case ASSEMBLE -> {
                if (!OdmEquipment.validParts(inputs)) yield ItemStack.EMPTY;
                ItemStack harness = new ItemStack(ModItems.ODM_HARNESS.get());
                OdmEquipment.assemble(harness, inputs);
                yield harness;
            }
            case REFILL -> refill(inputs);
            case REPAIR_PART -> repair(inputs);
            case SWAP_CANISTER -> swap(inputs).map(OdmEquipment.CanisterSwap::harness).orElse(ItemStack.EMPTY);
            case TRANSFER_STEAM -> transfer(inputs).map(OdmEquipment.TankTransfer::receiver).orElse(ItemStack.EMPTY);
        };
    }

    private static ItemStack bind(List<ItemStack> inputs) {
        if (inputs.size() != 2) return ItemStack.EMPTY;
        ItemStack blank = inputs.get(0), material = inputs.get(1);
        if (!OdmEquipment.isBlank(blank)) { blank = inputs.get(1); material = inputs.get(0); }
        if (!OdmEquipment.isBlank(blank) || material.getItem() instanceof OdmPartItem
                || material.getItem() instanceof OdmHarnessItem) return ItemStack.EMPTY;
        var stats = OdmMaterialResolver.resolve(material);
        if (stats.isEmpty()) return ItemStack.EMPTY;
        ItemStack result = blank.copy();
        result.setCount(1);
        OdmEquipment.bind(result, material, stats.orElseThrow());
        return result;
    }

    /** A manual native steam fallback: water bucket + coal/charcoal + container.
     * A partially filled or small tank accepts up to its remaining capacity. */
    private static ItemStack refill(List<ItemStack> inputs) {
        if (inputs.size() != 3) return ItemStack.EMPTY;
        ItemStack tank = ItemStack.EMPTY;
        boolean water = false, coal = false;
        for (ItemStack stack : inputs) {
            if (stack.is(Items.WATER_BUCKET) && !water) water = true;
            else if ((stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) && !coal) coal = true;
            else if (tank.isEmpty() && OdmEquipment.capacity(stack) > 0) tank = stack;
            else return ItemStack.EMPTY;
        }
        if (tank.isEmpty() || !water || !coal) return ItemStack.EMPTY;
        int room = OdmEquipment.capacity(tank) - OdmEquipment.fuel(tank);
        if (room <= 0) return ItemStack.EMPTY;
        ItemStack result = tank.copy();
        OdmEquipment.setFuel(result, OdmEquipment.fuel(tank) + Math.min(1000, room));
        return result;
    }

    private static java.util.Optional<OdmEquipment.CanisterSwap> swap(List<ItemStack> inputs) {
        if (inputs.size() != 2) return java.util.Optional.empty();
        boolean left = inputs.get(0).getItem() instanceof OdmPartItem;
        return OdmEquipment.swapPart(inputs.get(left ? 1 : 0), inputs.get(left ? 0 : 1), left);
    }

    private static ItemStack repair(List<ItemStack> inputs) {
        if (inputs.size() != 2) return ItemStack.EMPTY;
        boolean firstPart = inputs.get(0).getItem() instanceof OdmPartItem;
        return OdmEquipment.repairPart(inputs.get(firstPart ? 0 : 1), inputs.get(firstPart ? 1 : 0))
                .orElse(ItemStack.EMPTY);
    }

    private static java.util.Optional<OdmEquipment.TankTransfer> transfer(List<ItemStack> inputs) {
        return inputs.size() == 2 ? OdmEquipment.transferSteam(inputs.get(0), inputs.get(1)) : java.util.Optional.empty();
    }

    @Override public NonNullList<ItemStack> getRemainingItems(CraftingContainer grid) {
        if (operation != Operation.SWAP_CANISTER && operation != Operation.TRANSFER_STEAM)
            return super.getRemainingItems(grid);
        NonNullList<ItemStack> remains = NonNullList.withSize(grid.getContainerSize(), ItemStack.EMPTY);
        List<ItemStack> inputs = new ArrayList<>();
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < grid.getContainerSize(); i++) {
            if (!grid.getItem(i).isEmpty()) { inputs.add(grid.getItem(i)); slots.add(i); }
        }
        if (operation == Operation.SWAP_CANISTER) {
            swap(inputs).ifPresent(plan -> {
                int slot = slots.get(inputs.get(0).getItem() instanceof OdmPartItem ? 0 : 1);
                remains.set(slot, plan.removed());
            });
        } else {
            transfer(inputs).ifPresent(plan -> remains.set(slots.get(0), plan.donor()));
        }
        return remains;
    }

    @Override public boolean canCraftInDimensions(int width, int height) {
        return width * height >= (operation == Operation.ASSEMBLE ? 9 : operation == Operation.REFILL ? 3 : 2);
    }
    @Override public RecipeSerializer<?> getSerializer() {
        return switch (operation) {
            case BIND -> ModRecipes.ODM_BIND.get();
            case REPAIR_PART -> ModRecipes.ODM_REPAIR_PART.get();
            case ASSEMBLE -> ModRecipes.ODM_ASSEMBLE.get();
            case REFILL -> ModRecipes.ODM_REFILL.get();
            case SWAP_CANISTER -> ModRecipes.ODM_SWAP_CANISTER.get();
            case TRANSFER_STEAM -> ModRecipes.ODM_TRANSFER_STEAM.get();
        };
    }
}
