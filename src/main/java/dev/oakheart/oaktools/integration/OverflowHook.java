package dev.oakheart.oaktools.integration;

import dev.oakheart.oaktools.OakTools;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * Soft dependency integration with OakOverflow via reflection.
 * Sends overflow items to OakOverflow's storage when a player's inventory is full.
 */
public class OverflowHook {

    private final OakTools plugin;
    private boolean available;
    private Object api;
    private Method addOverflowItemMethod;

    public OverflowHook(OakTools plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        available = false;
        api = null;
        addOverflowItemMethod = null;

        Plugin overflowPlugin = Bukkit.getPluginManager().getPlugin("OakOverflow");
        if (overflowPlugin == null || !overflowPlugin.isEnabled()) {
            return;
        }

        try {
            Method getApiMethod = overflowPlugin.getClass().getMethod("getAPI");
            api = getApiMethod.invoke(overflowPlugin);
            if (api == null) {
                plugin.getLogger().warning("OakOverflow API returned null");
                return;
            }

            addOverflowItemMethod = api.getClass().getMethod(
                    "addOverflowItem", Player.class, ItemStack.class, int.class, String.class);
            available = true;
            plugin.getLogger().info("OakOverflow integration enabled");
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Failed to initialize OakOverflow integration", e);
        }
    }

    public boolean isAvailable() {
        return available;
    }

    /**
     * Sends items to OakOverflow storage. Async fire-and-forget with error logging.
     */
    @SuppressWarnings("unchecked")
    public void sendToOverflow(Player player, ItemStack item, int amount) {
        if (!available || api == null || addOverflowItemMethod == null) {
            fallback(player, item, amount, null);
            return;
        }

        try {
            CompletableFuture<?> future = (CompletableFuture<?>) addOverflowItemMethod.invoke(
                    api, player, item, amount, "OakTools");
            future.exceptionally(throwable -> {
                fallback(player, item, amount, (Throwable) throwable);
                return null;
            });
        } catch (Exception e) {
            fallback(player, item, amount, e);
        }
    }

    /**
     * OakOverflow did not take the items: hand them back on the main thread (inventory, then the
     * ground at the player). Only logging lost them. If that is impossible (the player left, or
     * OakTools is disabling and can't schedule), the items are logged at SEVERE for staff.
     */
    private void fallback(Player player, ItemStack item, int amount, Throwable cause) {
        ItemStack stack = item.clone();
        stack.setAmount(amount);
        Runnable giveBack = () -> {
            if (player.isOnline()) {
                for (ItemStack left : player.getInventory().addItem(stack).values()) {
                    dev.oakheart.oaktools.util.DropHandler.dropStacks(player, left, left.getAmount());
                }
                plugin.getLogger().log(Level.WARNING, "OakOverflow did not take " + amount + "x "
                        + stack.getType() + " for " + player.getName() + "; handed back instead", cause);
            } else {
                logLost(player, stack, cause);
            }
        };
        if (Bukkit.isPrimaryThread()) {
            giveBack.run();
        } else if (plugin.isEnabled()) {
            try {
                Bukkit.getScheduler().runTask(plugin, giveBack);
            } catch (IllegalStateException e) {
                logLost(player, stack, cause);
            }
        } else {
            logLost(player, stack, cause);
        }
    }

    private void logLost(Player player, ItemStack stack, Throwable cause) {
        plugin.getLogger().log(Level.SEVERE, "Could not deliver " + stack.getAmount() + "x " + stack.getType()
                + " to " + player.getName() + " (OakOverflow failed and the player is unavailable). Item "
                + "(base64) for staff: " + java.util.Base64.getEncoder()
                .encodeToString(ItemStack.serializeItemsAsBytes(java.util.List.of(stack))), cause);
    }
}
