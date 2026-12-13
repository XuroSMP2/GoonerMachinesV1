package de.goonermachines;

import org.bukkit.Bukkit;
import org.bukkit.block.BlockState;
import org.bukkit.block.Crafter;
import org.bukkit.block.Hopper;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

public final class GoonerMachinesV1 extends JavaPlugin implements Listener {

    private int hopperCooldown;
    private int crafterTicks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("GoonerMachinesV1 wurde aktiviert!");
    }

    private void loadSettings() {
        hopperCooldown = Math.max(0, getConfig().getInt("hopper.cooldown-ticks", 1));
        crafterTicks = Math.max(0, getConfig().getInt("autocrafter.crafting-ticks", 0));
    }

    // Nach einem Hopper-Transfer den Cooldown des beteiligten Hopper-Blocks anpassen.
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryMove(InventoryMoveItemEvent event) {
        Inventory initiator = event.getInitiator();
        if (initiator.getHolder() instanceof Hopper hopperState) {
            var block = hopperState.getBlock();
            Bukkit.getScheduler().runTask(this, () -> {
                if (!block.getChunk().isLoaded() || block.getType().isAir()) return;
                BlockState state = block.getState();
                if (state instanceof Hopper hopper) {
                    hopper.setTransferCooldown(hopperCooldown);
                    hopper.update(true, false);
                }
            });
        }
    }

    // Beim Einschalten eines Crafters seine Crafting-Dauer verkürzen.
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCrafterPower(BlockRedstoneEvent event) {
        if (event.getBlock().getType() != org.bukkit.Material.CRAFTER) return;
        if (event.getOldCurrent() > 0 || event.getNewCurrent() <= 0) return;

        var block = event.getBlock();
        Bukkit.getScheduler().runTask(this, () -> {
            if (!block.getChunk().isLoaded() || block.getType() != org.bukkit.Material.CRAFTER) return;
            BlockState state = block.getState();
            if (state instanceof Crafter crafter) {
                crafter.setCraftingTicks(crafterTicks);
                crafter.update(true, false);
            }
        });
    }
}
