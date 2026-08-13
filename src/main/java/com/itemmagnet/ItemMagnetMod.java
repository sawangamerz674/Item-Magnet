package com.itemmagnet;

import com.itemmagnet.config.ModConfig;
import com.itemmagnet.registry.ModCreativeTabs;
import com.itemmagnet.registry.ModItems;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * ItemMagnetMod
 * -------------
 * This is the main entry point of the mod. Forge finds this class because
 * of the @Mod annotation, and its no-argument constructor is called once
 * when the mod is loaded.
 *
 * All this class does is:
 *   1. Hook our DeferredRegisters (items, creative tabs) into the mod
 *      event bus so they actually register their content.
 *   2. Register our config spec so Forge creates/reads the config file.
 *
 * The actual gameplay logic lives in ItemMagnetEventHandler, and is
 * registered separately via @Mod.EventBusSubscriber on that class.
 */
@Mod(ItemMagnetMod.MOD_ID)
public class ItemMagnetMod {

    // The mod id MUST exactly match the modId in mods.toml.
    // This is also used as the namespace for all our registered content,
    // e.g. the item's registry name becomes "itemmagnet:item_magnet".
    public static final String MOD_ID = "itemmagnet";

    public ItemMagnetMod() {
        // The "mod event bus" is used for setup-time events, such as
        // registering items, blocks, and creative tabs. It's different
        // from the regular "Forge event bus" used for gameplay events
        // like player ticks (see ItemMagnetEventHandler).
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Hook our DeferredRegisters into the mod event bus so Forge
        // actually creates and registers our item and creative tab.
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        // Register our config spec as a "COMMON" config. Common configs
        // are synced/relevant on the logical server (and therefore also
        // apply in single-player, since single-player runs an internal
        // server), which is exactly what we want since the magnet logic
        // is server-side only.
        ModLoadingContext.get().registerConfig(Type.COMMON, ModConfig.SPEC);
    }
}
