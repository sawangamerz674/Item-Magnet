package com.itemmagnet.registry;

import com.itemmagnet.ItemMagnetMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * ModCreativeTabs
 * ---------------
 * Creates a Creative Mode inventory tab for our mod so players can easily
 * find the Item Magnet in the creative menu, using the same
 * DeferredRegister pattern we used for items.
 */
public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ItemMagnetMod.MOD_ID);

    // Register a new creative tab. Its icon is the Item Magnet itself,
    // and its single entry (added in withTabsBefore/displayItems) is
    // also the Item Magnet.
    public static final RegistryObject<CreativeModeTab> ITEM_MAGNET_TAB = CREATIVE_MODE_TABS.register(
            "item_magnet_tab",
            () -> CreativeModeTab.builder()
                    // Text shown when hovering over the tab.
                    .title(Component.translatable("itemGroup.itemmagnet"))
                    // The icon shown on the tab button.
                    .icon(() -> new ItemStack(ModItems.ITEM_MAGNET.get()))
                    // Called to populate the tab's contents.
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.ITEM_MAGNET.get());
                    })
                    .build()
    );

    /**
     * Call this once from the mod's constructor to hook this
     * DeferredRegister into the mod event bus.
     */
    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
