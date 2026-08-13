package com.itemmagnet.registry;

import com.itemmagnet.ItemMagnetMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * ModItems
 * --------
 * Central place where every item added by this mod gets registered.
 *
 * DeferredRegister is Forge's recommended, modern way to register game
 * objects. Instead of registering items immediately (which can cause
 * timing issues), we "defer" the registration: we describe what we want
 * to register now, and Forge actually creates/registers it later, at the
 * correct point during mod loading.
 */
public class ModItems {

    // Create a DeferredRegister tied to the ITEMS registry, namespaced
    // under our mod id ("itemmagnet"). Every item we register through
    // this object will automatically get the id "itemmagnet:<name>".
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ItemMagnetMod.MOD_ID);

    // Register the "Item Magnet" item itself.
    // RegistryObject<Item> is a lazy handle: the real Item instance isn't
    // created until Forge processes the registry event, but we can safely
    // hold onto this reference and call .get() on it anytime after that.
    public static final RegistryObject<Item> ITEM_MAGNET = ITEMS.register("item_magnet",
            () -> new Item(new Item.Properties()
                    // Only one magnet is needed at a time, like most tools.
                    .stacksTo(1)
            ));

    /**
     * Call this once from the mod's constructor to hook this
     * DeferredRegister into the mod event bus so registration actually
     * happens.
     */
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
