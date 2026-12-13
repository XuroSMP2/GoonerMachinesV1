package de.goonermachines;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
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
        GoonerMachinesCommand executor = new GoonerMachinesCommand(this);
        if (getCommand("gm") != null) {
            getCommand("gm").setExecutor(executor);
            getCommand("gm").setTabCompleter(executor);
        }
        getLogger().info("GoonerMachinesV1 wurde aktiviert!");
    }

    public void loadSettings() {
        reloadConfig();
        hopperCooldown = Math.max(0, Math.min(8, getConfig().getInt("hopper.cooldown-ticks", 1)));
        crafterTicks = Math.max(0, Math.min(100, getConfig().getInt("autocrafter.crafting-ticks", 0)));
    }

    public int getHopperCooldown() { return hopperCooldown; }
    public int getCrafterTicks() { return crafterTicks; }

    public void setHopperCooldown(int ticks) {
        hopperCooldown = Math.max(0, Math.min(8, ticks));
        getConfig().set("hopper.cooldown-ticks", hopperCooldown);
        saveConfig();
    }

    public void setCrafterTicks(int ticks) {
        crafterTicks = Math.max(0, Math.min(100, ticks));
        getConfig().set("autocrafter.crafting-ticks", crafterTicks);
        saveConfig();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInventoryMove(InventoryMoveItemEvent event) {
        Inventory initiator = event.getInitiator();
        if (!(initiator.getHolder() instanceof Hopper hopperState)) return;
        Block block = hopperState.getBlock();
        Bukkit.getScheduler().runTask(this, () -> {
            if (!block.getChunk().isLoaded() || block.getType() != Material.HOPPER) return;
            BlockState state = block.getState();
            if (state instanceof Hopper hopper) {
                hopper.setTransferCooldown(hopperCooldown);
                hopper.update(true, false);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCrafterPower(BlockRedstoneEvent event) {
        if (event.getBlock().getType() != Material.CRAFTER) return;
        if (event.getOldCurrent() > 0 || event.getNewCurrent() <= 0) return;
        Block block = event.getBlock();
        Bukkit.getScheduler().runTask(this, () -> {
            if (!block.getChunk().isLoaded() || block.getType() != Material.CRAFTER) return;
            BlockState state = block.getState();
            if (state instanceof Crafter crafter) {
                crafter.setCraftingTicks(crafterTicks);
                crafter.update(true, false);
            }
        });
    }
}
