package com.itemmagnet.event;

import com.itemmagnet.ItemMagnetMod;
import com.itemmagnet.config.ModConfig;
import com.itemmagnet.registry.ModItems;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * ItemMagnetEventHandler
 * -----------------------
 * This class contains the actual gameplay logic for the Item Magnet.
 *
 * We listen to TickEvent.PlayerTickEvent, which fires once per player,
 * every single game tick (20 times per second). Inside it we:
 *   1. Make sure we only run on the server (never on the client).
 *   2. Check the mod is enabled in the config.
 *   3. Check whether the player is holding the magnet in either hand.
 *   4. Respect the configured cooldown, so we don't do this work every
 *      tick if the server admin wants a slower pulse rate.
 *   5. Find every dropped item (ItemEntity) within the configured radius
 *      and nudge its velocity toward the player, instead of teleporting
 *      it. Vanilla Minecraft then naturally moves the item and picks it
 *      up once it gets close enough to the player.
 *
 * @Mod.EventBusSubscriber automatically registers this class's
 * @SubscribeEvent methods on the Forge event bus, and restricting the
 * bus to "FORGE" (the default) is what we want for gameplay events like
 * this one (as opposed to registry events, which use the mod bus).
 */
@Mod.EventBusSubscriber(modid = ItemMagnetMod.MOD_ID)
public class ItemMagnetEventHandler {

    // Tracks how many ticks have passed since each player's last magnet
    // "pulse", so we can implement the configurable cooldown.
    // Keyed by player UUID so this works correctly with multiple players
    // on a multiplayer server.
    private static final Map<UUID, Integer> COOLDOWN_TRACKER = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        // Only act once per tick per player, at the END phase (after all
        // vanilla tick logic has run), not at the START phase, to avoid
        // doing this work twice per tick.
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Player player = event.player;

        // --- SERVER-SIDE ONLY -------------------------------------------
        // player.level() is a ClientLevel on the client and a ServerLevel
        // on the server. Checking isClientSide() lets us bail out
        // immediately on the client, satisfying the "server side only"
        // requirement. (In single-player, the integrated server still
        // runs this logic, so it works there too.)
        if (player.level().isClientSide()) {
            return;
        }

        // --- CONFIG: ENABLED TOGGLE --------------------------------------
        if (!ModConfig.ENABLED.get()) {
            return;
        }

        // --- CHECK IF PLAYER IS HOLDING THE MAGNET -----------------------
        boolean holdingMagnet = isHoldingMagnet(player);
        if (!holdingMagnet) {
            // Not holding the magnet: make sure we clear any stale
            // cooldown entry so it doesn't linger in memory forever.
            COOLDOWN_TRACKER.remove(player.getUUID());
            return;
        }

        // --- COOLDOWN HANDLING --------------------------------------------
        int cooldownTicks = ModConfig.COOLDOWN_TICKS.get();
        if (cooldownTicks > 0) {
            int ticksSinceLastPulse = COOLDOWN_TRACKER.getOrDefault(player.getUUID(), 0);
            if (ticksSinceLastPulse < cooldownTicks) {
                // Still cooling down: just increment the counter and wait.
                COOLDOWN_TRACKER.put(player.getUUID(), ticksSinceLastPulse + 1);
                return;
            }
            // Cooldown finished: reset the counter and continue to pull items.
            COOLDOWN_TRACKER.put(player.getUUID(), 0);
        }

        // --- PULL NEARBY ITEMS ---------------------------------------------
        pullNearbyItems(player);
    }

    /**
     * Returns true if the given player is holding the Item Magnet in
     * their main hand OR their off hand, as required.
     */
    private static boolean isHoldingMagnet(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        return mainHand.is(ModItems.ITEM_MAGNET.get()) || offHand.is(ModItems.ITEM_MAGNET.get());
    }

    /**
     * Finds every dropped ItemEntity within the configured radius of the
     * player and applies a small velocity nudge pulling it toward the
     * player, instead of teleporting it directly.
     */
    private static void pullNearbyItems(Player player) {
        double radius = ModConfig.ATTRACTION_RADIUS.get();
        double pullStrength = ModConfig.PULL_STRENGTH.get();

        // Build a search box (a cube) centered on the player, expanded
        // outward by the radius in every direction.
        AABB searchArea = player.getBoundingBox().inflate(radius);

        // Ask the level (world) for every ItemEntity inside that box.
        // Note: ItemEntity only exists for items dropped/lying in the
        // world - items already inside a player's inventory are simple
        // ItemStack data on the player, not entities, so they are
        // automatically excluded here and never touched by this logic.
        List<ItemEntity> nearbyItems = player.level().getEntitiesOfClass(
                ItemEntity.class,
                searchArea,
                itemEntity -> itemEntity.isAlive() && !itemEntity.getItem().isEmpty()
        );

        for (ItemEntity itemEntity : nearbyItems) {
            double distance = itemEntity.distanceTo(player);

            // Skip items that are essentially already at the player - let
            // vanilla pickup logic handle those instead of jittering them.
            if (distance < 0.5D) {
                continue;
            }

            // Also respect the exact radius (inflate() gives us a cube,
            // but we want a proper sphere of effect).
            if (distance > radius) {
                continue;
            }

            // Direction vector pointing from the item toward the player.
            Vec3 directionToPlayer = player.position()
                    .add(0, player.getBbHeight() / 2.0, 0) // aim roughly at player's center, not their feet
                    .subtract(itemEntity.position())
                    .normalize();

            // Pull harder when farther away is unnecessary; instead we
            // scale slightly so the pull feels smooth and not jerky up
            // close. This keeps items "flying" toward the player rather
            // than snapping instantly.
            Vec3 pullVelocity = directionToPlayer.scale(pullStrength);

            // Add our pull to the item's existing velocity (instead of
            // overwriting it) so gravity and other physics still apply
            // naturally alongside the magnet's pull.
            itemEntity.setDeltaMovement(itemEntity.getDeltaMovement().add(pullVelocity));

            // Tell the server to sync this entity's new velocity to
            // nearby clients so the item visually moves the same way for
            // everyone in multiplayer, not just on the server.
            itemEntity.hurtMarked = true;
        }
    }
}
