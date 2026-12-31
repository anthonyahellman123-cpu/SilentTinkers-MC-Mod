package com.anthonyahellman.silenttinkers.odm.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;

import static com.anthonyahellman.silenttinkers.odm.item.OdmPartItem.Role;

/** Versioned, bounded stack data. Each assembled side retains its own parts and source material NBT. */
public final class OdmEquipment {
    private static final String PART = "SilentTinkersOdmPart";
    private static final String EQUIPMENT = "SilentTinkersOdmEquipment";
    private static final String FUEL = "OdmSteam";
    public static final int VERSION = 1;

    private OdmEquipment() {}
    public record Part(ItemStack material, OdmMaterialStats stats) {}

    public static boolean isBlank(ItemStack stack) {
        return stack.getItem() instanceof OdmPartItem && !stack.hasTag();
    }

    public static void bind(ItemStack part, ItemStack material, OdmMaterialStats stats) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Version", VERSION);
        ItemStack source = material.copy();
        source.setCount(1);
        tag.put("Material", source.save(new CompoundTag()));
        tag.putInt("Durability", stats.durability());
        tag.putInt("Armor", stats.armor());
        tag.putDouble("Toughness", stats.toughness());
        tag.putDouble("Range", stats.range());
        tag.putDouble("Force", stats.force());
        tag.putDouble("Reel", stats.reel());
        tag.putDouble("Speed", stats.speed());
        tag.putInt("Capacity", stats.steamCapacity());
        tag.putDouble("Efficiency", stats.efficiency());
        tag.putDouble("MovementBonus", stats.movementBonus());
        tag.putDouble("AccelerationBonus", stats.accelerationBonus());
        part.getOrCreateTag().put(PART, tag);
    }

    public static Optional<Part> readPart(ItemStack stack) {
        if (!(stack.getItem() instanceof OdmPartItem) || !stack.hasTag()) return Optional.empty();
        CompoundTag t = stack.getTag().getCompound(PART);
        if (t.getInt("Version") != VERSION || !t.contains("Material", Tag.TAG_COMPOUND)
                || !t.contains("Capacity", Tag.TAG_ANY_NUMERIC)) return Optional.empty();
        ItemStack material = ItemStack.of(t.getCompound("Material"));
        if (material.isEmpty()) return Optional.empty();
        return Optional.of(new Part(material, new OdmMaterialStats(t.getInt("Durability"), t.getInt("Armor"),
                t.getDouble("Toughness"), t.getDouble("Range"), t.getDouble("Force"), t.getDouble("Reel"),
                t.getDouble("Speed"), t.getInt("Capacity"), t.getDouble("Efficiency"),
                t.getDouble("MovementBonus"), t.getDouble("AccelerationBonus"))));
    }

    public static int wear(ItemStack part) {
        return readPart(part).map(data -> OdmMaterialStats.addWear(
                part.getTag().getCompound(PART).getInt("Wear"), 0, data.stats().durability())).orElse(0);
    }

    public static boolean usable(ItemStack part) {
        return readPart(part).map(data -> wear(part) < data.stats().durability()).orElse(false);
    }

    public static Optional<ItemStack> repairPart(ItemStack part, ItemStack material) {
        var data = readPart(part);
        if (data.isEmpty() || wear(part) == 0 || !ItemStack.isSameItemSameTags(data.get().material(), material))
            return Optional.empty();
        ItemStack result = part.copy();
        int durability = data.get().stats().durability();
        result.getTag().getCompound(PART).putInt("Wear",
                Math.max(0, wear(part) - Math.max(1, durability / 4)));
        return Optional.of(result);
    }

    private static int componentIndex(List<ItemStack> parts, Role role, boolean left) {
        int occurrence = left ? 0 : 1;
        for (int i = 0; i < parts.size(); i++) {
            if (((OdmPartItem) parts.get(i).getItem()).role() == role && occurrence-- == 0) return i;
        }
        return -1;
    }

    public static boolean componentUsable(ItemStack harness, Role role, boolean left) {
        var installed = parts(harness);
        if (installed.isEmpty()) return true; // legacy/creative harness
        int index = componentIndex(installed, role, left);
        return index >= 0 && usable(installed.get(index));
    }

    public static boolean sideUsable(ItemStack harness, boolean left) {
        return componentUsable(harness, Role.CABLE, left) && componentUsable(harness, Role.ANCHOR, left)
                && componentUsable(harness, Role.LAUNCHER, left);
    }

    public static boolean boostUsable(ItemStack harness) {
        return componentUsable(harness, Role.CANISTER, true) && componentUsable(harness, Role.CANISTER, false);
    }

    public static void wearComponent(ItemStack harness, Role role, boolean left, int amount) {
        if (amount <= 0 || role == Role.FRAME) return; // vanilla armor durability owns the frame
        var installed = parts(harness);
        int index = componentIndex(installed, role, left);
        if (index < 0) return;
        ItemStack part = installed.get(index);
        int limit = readPart(part).orElseThrow().stats().durability();
        int updated = OdmMaterialStats.addWear(wear(part), amount, limit);
        part.getTag().getCompound(PART).putInt("Wear", updated);
        harness.getTag().getCompound(EQUIPMENT).getList("Parts", Tag.TAG_COMPOUND)
                .set(index, part.save(new CompoundTag()));
    }

    public static boolean validParts(List<ItemStack> parts) {
        if (parts.size() != 9) return false;
        EnumMap<Role, Integer> counts = new EnumMap<>(Role.class);
        for (ItemStack stack : parts) {
            if (!(stack.getItem() instanceof OdmPartItem p) || readPart(stack).isEmpty()) return false;
            counts.merge(p.role(), 1, Integer::sum);
        }
        for (Role role : Role.values()) if (counts.getOrDefault(role, 0) != (role == Role.FRAME ? 1 : 2)) return false;
        return true;
    }

    public static void assemble(ItemStack harness, List<ItemStack> parts) {
        if (!validParts(parts)) throw new IllegalArgumentException("Invalid ODM parts");
        CompoundTag root = new CompoundTag();
        root.putInt("Version", VERSION);
        ListTag list = new ListTag();
        int steam = 0;
        for (ItemStack p : parts) {
            steam += p.getItem() instanceof OdmPartItem part && part.role() == Role.CANISTER ? fuel(p) : 0;
            ItemStack copy = p.copy();
            copy.setCount(1);
            // Steam belongs to the assembled tank total; do not double-count nested amounts.
            if (copy.hasTag()) copy.getTag().remove(FUEL);
            list.add(copy.save(new CompoundTag()));
        }
        root.put("Parts", list);
        harness.getOrCreateTag().put(EQUIPMENT, root);
        setFuel(harness, steam);
    }

    public static List<ItemStack> parts(ItemStack harness) {
        if (!harness.hasTag()) return List.of();
        CompoundTag root = harness.getTag().getCompound(EQUIPMENT);
        if (root.getInt("Version") != VERSION) return List.of();
        ListTag list = root.getList("Parts", Tag.TAG_COMPOUND);
        if (list.size() != 9) return List.of();
        List<ItemStack> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) result.add(ItemStack.of(list.getCompound(i)));
        return validParts(result) ? List.copyOf(result) : List.of();
    }

    public record Profile(OdmMaterialStats frame, OdmMaterialStats leftCable, OdmMaterialStats rightCable,
                          OdmMaterialStats leftAnchor, OdmMaterialStats rightAnchor,
                          OdmMaterialStats leftLauncher, OdmMaterialStats rightLauncher, int capacity,
                          double efficiency, double maxSpeed, double boostMultiplier) {
        public double range(boolean left) { return (left ? leftCable : rightCable).range(); }
        public double pull(boolean left) { return Math.min((left ? leftAnchor : rightAnchor).force(), (left ? leftCable : rightCable).force()); }
        public double reel(boolean left) { return (left ? leftLauncher : rightLauncher).reel(); }
    }

    public static Profile profile(ItemStack harness) {
        List<ItemStack> parts = parts(harness);
        if (parts.isEmpty()) {
            // Untagged creative/test harnesses retain original handling.
            var i = OdmMaterialStats.IRON;
            return new Profile(i,i,i,i,i,i,i,8000,1,3.8,1);
        }
        EnumMap<Role, List<OdmMaterialStats>> byRole = new EnumMap<>(Role.class);
        double speedBonus = 0, accelBonus = 0;
        for (ItemStack stack : parts) {
            var p = readPart(stack).orElseThrow().stats();
            byRole.computeIfAbsent(((OdmPartItem) stack.getItem()).role(), r -> new ArrayList<>()).add(p);
            speedBonus += p.movementBonus();
            accelBonus += p.accelerationBonus();
        }
        var f = byRole.get(Role.FRAME).get(0);
        var c = byRole.get(Role.CABLE); var a = byRole.get(Role.ANCHOR);
        var l = byRole.get(Role.LAUNCHER); var t = byRole.get(Role.CANISTER);
        double baseSpeed = Math.min(f.speed(), Math.min(Math.min(c.get(0).speed(),c.get(1).speed()),
                Math.min(l.get(0).speed(), l.get(1).speed())));
        double eff = (l.get(0).efficiency() + l.get(1).efficiency() + t.get(0).efficiency() + t.get(1).efficiency()) / 4;
        double boost = Math.min(t.get(0).force(), t.get(1).force()) * (1 + accelBonus / 9);
        return new Profile(f,c.get(0),c.get(1),a.get(0),a.get(1),l.get(0),l.get(1),
                t.get(0).steamCapacity() + t.get(1).steamCapacity(), eff,
                OdmMaterialStats.combineMovement(baseSpeed, speedBonus / 9), boost);
    }

    public static int capacity(ItemStack stack) {
        if (stack.getItem() instanceof OdmPartItem p && p.role() == Role.CANISTER)
            return readPart(stack).map(x -> x.stats().steamCapacity()).orElse(0);
        return stack.getItem() instanceof OdmHarnessItem ? profile(stack).capacity() : 0;
    }
    public static int fuel(ItemStack stack) {
        return stack.hasTag() ? Math.max(0, Math.min(capacity(stack), stack.getTag().getInt(FUEL))) : 0;
    }
    public static void setFuel(ItemStack stack, int amount) {
        stack.getOrCreateTag().putInt(FUEL, Math.max(0, Math.min(capacity(stack), amount)));
    }
    public static int acceptFuel(ItemStack stack, long amount, boolean execute) {
        if (stack.getCount() != 1) return 0;
        int accepted = OdmMaterialStats.acceptedFuel(capacity(stack), fuel(stack), amount);
        if (execute && accepted > 0) setFuel(stack, fuel(stack) + accepted);
        return accepted;
    }

    public static boolean consume(ItemStack stack, int amount) {
        if (amount < 0 || fuel(stack) < amount) return false;
        setFuel(stack, fuel(stack) - amount);
        return true;
    }

    public static boolean isCanister(ItemStack stack) {
        return stack.getItem() instanceof OdmPartItem p && p.role() == Role.CANISTER && readPart(stack).isPresent();
    }

    public record CanisterSwap(ItemStack harness, ItemStack removed) {}

    /** Swap just one configured tank, preserving total steam and the equipped item's own wear. */
    public static Optional<CanisterSwap> swapCanister(ItemStack harness, ItemStack replacement, boolean left) {
        if (!(harness.getItem() instanceof OdmHarnessItem) || !isCanister(replacement)) return Optional.empty();
        var original = parts(harness);
        if (original.isEmpty()) return Optional.empty();
        var updated = new ArrayList<>(original);
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < updated.size(); i++) if (isCanister(updated.get(i))) slots.add(i);
        if (slots.size() != 2) return Optional.empty();
        int index = slots.get(left ? 0 : 1);
        ItemStack old = updated.get(index).copy();
        ItemStack other = updated.get(slots.get(left ? 1 : 0));
        int removedFuel = OdmMaterialStats.removedTankFuel(fuel(harness), capacity(old), capacity(other));
        setFuel(old, removedFuel);
        ItemStack incoming = replacement.copy();
        int newFuel = fuel(harness) - removedFuel + fuel(incoming);
        updated.set(index, incoming);
        ItemStack result = harness.copy();
        assemble(result, updated);
        setFuel(result, newFuel);
        return Optional.of(new CanisterSwap(result, old));
    }

    /** Frame replacement is deliberately excluded: its wear is managed by armor/anvil mechanics. */
    public static Optional<CanisterSwap> swapPart(ItemStack harness, ItemStack replacement, boolean left) {
        if (!(harness.getItem() instanceof OdmHarnessItem) || !(replacement.getItem() instanceof OdmPartItem item)
                || readPart(replacement).isEmpty() || item.role() == Role.FRAME) return Optional.empty();
        if (item.role() == Role.CANISTER) return swapCanister(harness, replacement, left);
        var original = parts(harness);
        int index = componentIndex(original, item.role(), left);
        if (index < 0) return Optional.empty();
        var updated = new ArrayList<>(original);
        ItemStack removed = updated.set(index, replacement.copy());
        ItemStack result = harness.copy();
        assemble(result, updated);
        setFuel(result, fuel(harness));
        return Optional.of(new CanisterSwap(result, removed));
    }

    public record TankTransfer(ItemStack donor, ItemStack receiver) {}

    public static Optional<TankTransfer> transferSteam(ItemStack donor, ItemStack receiver) {
        if (!isCanister(donor) || !isCanister(receiver)) return Optional.empty();
        int amount = OdmMaterialStats.transferableFuel(fuel(donor), fuel(receiver), capacity(receiver));
        if (amount <= 0) return Optional.empty();
        ItemStack from = donor.copy(), to = receiver.copy();
        setFuel(from, fuel(from) - amount);
        setFuel(to, fuel(to) + amount);
        return Optional.of(new TankTransfer(from, to));
    }
}
