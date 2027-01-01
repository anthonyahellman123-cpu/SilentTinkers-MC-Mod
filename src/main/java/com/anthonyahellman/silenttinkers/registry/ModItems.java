package com.anthonyahellman.silenttinkers.registry;

import com.anthonyahellman.silenttinkers.SilentTinkersMod;
import com.anthonyahellman.silenttinkers.item.CompositeAlloySampleItem;
import net.minecraft.world.item.Item;
import com.anthonyahellman.silenttinkers.odm.item.OdmPartItem;
import com.anthonyahellman.silenttinkers.odm.item.OdmHarnessItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SilentTinkersMod.MOD_ID);

    public static final RegistryObject<Item> COMPOSITE_ALLOY_SAMPLE = ITEMS.register(
            "composite_alloy_sample", () -> new CompositeAlloySampleItem(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> ODM_HARNESS = ITEMS.register("odm_harness", OdmHarnessItem::new);
    public static final RegistryObject<Item> ODM_FRAME = ITEMS.register("odm_frame", () -> new OdmPartItem(OdmPartItem.Role.FRAME));
    public static final RegistryObject<Item> ODM_CANISTER = ITEMS.register("odm_canister", () -> new OdmPartItem(OdmPartItem.Role.CANISTER));
    public static final RegistryObject<Item> ODM_ANCHOR = ITEMS.register("odm_anchor", () -> new OdmPartItem(OdmPartItem.Role.ANCHOR));
    public static final RegistryObject<Item> ODM_CABLE = ITEMS.register("odm_cable", () -> new OdmPartItem(OdmPartItem.Role.CABLE));
    public static final RegistryObject<Item> ODM_LAUNCHER = ITEMS.register("odm_launcher", () -> new OdmPartItem(OdmPartItem.Role.LAUNCHER));

    private ModItems() {}
}
