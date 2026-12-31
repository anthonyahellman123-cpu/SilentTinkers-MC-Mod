package com.anthonyahellman.silenttinkers.odm.item;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** Optional Mekanism 1.20.1 gas capability. Only steam is accepted, sharing the Forge fluid balance.
 * No Mekanism classes are linked when the mod is absent. */
final class OdmMekanismSteam {
    private static boolean checked;
    private static Capability<?> capability;
    private static Class<?> handler;
    private static Object empty, steam;
    private static Constructor<?> copyWithAmount;
    private static Method amount, typeName, execute;

    private OdmMekanismSteam() {}

    private static synchronized void init() {
        if (checked) return;
        checked = true;
        if (!ModList.get().isLoaded("mekanism")) return;
        try {
            Class<?> gasStack = Class.forName("mekanism.api.chemical.gas.GasStack");
            handler = Class.forName("mekanism.api.chemical.gas.IGasHandler");
            Class<?> provider = Class.forName("mekanism.api.chemical.gas.IGasProvider");
            empty = gasStack.getField("EMPTY").get(null);
            copyWithAmount = gasStack.getConstructor(gasStack, long.class);
            amount = gasStack.getMethod("getAmount");
            typeName = gasStack.getMethod("getTypeRegistryName");
            execute = Class.forName("mekanism.api.Action").getMethod("execute");
            Object steamProvider = Class.forName("mekanism.common.registries.MekanismGases").getField("STEAM").get(null);
            steam = gasStack.getConstructor(provider, long.class).newInstance(steamProvider, 1L);
            capability = (Capability<?>) Class.forName("mekanism.common.capabilities.Capabilities").getField("GAS_HANDLER").get(null);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            SilentTinkersMod.LOGGER.warn("ODM Mekanism steam capability unavailable; Forge steam remains enabled", e);
        }
    }

    static boolean matches(Capability<?> requested) {
        init();
        return capability != null && capability == requested;
    }

    static LazyOptional<Object> create(ItemStack stack) {
        return LazyOptional.of(() -> Proxy.newProxyInstance(handler.getClassLoader(), new Class<?>[]{handler},
                (proxy, method, args) -> {
                    int count = args == null ? 0 : args.length;
                    return switch (method.getName()) {
                        case "getTanks" -> 1;
                        case "getTankCapacity" -> (Integer) args[0] == 0 ? (long) OdmEquipment.capacity(stack) : 0L;
                        case "getChemicalInTank" -> (Integer) args[0] == 0
                                ? gasAmount(steam, OdmEquipment.fuel(stack)) : empty;
                        case "getEmptyStack" -> empty;
                        case "isValid" -> (Integer) args[0] == 0 && isSteam(args[1]);
                        case "setChemicalInTank" -> throw new UnsupportedOperationException("ODM steam is input-only");
                        case "insertChemical" -> {
                            Object incoming = args[count - 2];
                            if ((count == 3 && (Integer) args[0] != 0) || !isSteam(incoming)) yield incoming;
                            long offered = (Long) amount.invoke(incoming);
                            int accepted = OdmEquipment.acceptFuel(stack, offered, (Boolean) execute.invoke(args[count - 1]));
                            yield accepted == 0 ? incoming : gasAmount(incoming, offered - accepted);
                        }
                        case "extractChemical" -> empty;
                        case "toString" -> "ODM steam gas handler";
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        default -> throw new UnsupportedOperationException(method.toString());
                    };
                }));
    }

    private static boolean isSteam(Object gas) throws ReflectiveOperationException {
        return gas != null && (Long) amount.invoke(gas) > 0 && "mekanism:steam".equals(String.valueOf(typeName.invoke(gas)));
    }

    private static Object gasAmount(Object template, long quantity) throws ReflectiveOperationException {
        return quantity <= 0 ? empty : copyWithAmount.newInstance(template, quantity);
    }
}
