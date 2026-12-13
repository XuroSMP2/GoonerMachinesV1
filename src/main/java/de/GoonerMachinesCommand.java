package de.goonermachines;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public final class GoonerMachinesCommand implements CommandExecutor, TabCompleter {
    private final GoonerMachinesV1 plugin;
    public GoonerMachinesCommand(GoonerMachinesV1 plugin) { this.plugin = plugin; }

    private String prefix() {
        return ChatColor.DARK_GRAY + "[" + ChatColor.GREEN + "GoonerMachines" + ChatColor.DARK_GRAY + "] " + ChatColor.GRAY;
    }

    private boolean hasAdmin(CommandSender sender) {
        if (sender.hasPermission("goonermachines.admin")) return true;
        sender.sendMessage(prefix() + ChatColor.RED + "Dafür hast du keine Permission.");
        return false;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            if (!hasAdmin(sender)) return true;
            sender.sendMessage(prefix() + ChatColor.GREEN + "Commands:");
            sender.sendMessage(ChatColor.YELLOW + "/" + label + " reload" + ChatColor.GRAY + " - Config neu laden");
            sender.sendMessage(ChatColor.YELLOW + "/" + label + " hopper <0-8>" + ChatColor.GRAY + " - Hopper-Cooldown setzen");
            sender.sendMessage(ChatColor.YELLOW + "/" + label + " crafter <0-100>" + ChatColor.GRAY + " - Crafter-Ticks setzen");
            sender.sendMessage(ChatColor.YELLOW + "/" + label + " info" + ChatColor.GRAY + " - Einstellungen anzeigen");
            return true;
        }
        if (!hasAdmin(sender)) return true;

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload" -> {
                plugin.loadSettings();
                sender.sendMessage(prefix() + ChatColor.GREEN + "Config neu geladen.");
                sendInfo(sender);
            }
            case "hopper" -> {
                Integer ticks = args.length == 2 ? parseTicks(args[1]) : null;
                if (ticks == null || ticks < 0 || ticks > 8) {
                    sender.sendMessage(prefix() + ChatColor.RED + "Benutzung: /" + label + " hopper <0-8>");
                    return true;
                }
                plugin.setHopperCooldown(ticks);
                sender.sendMessage(prefix() + ChatColor.GREEN + "Hopper-Cooldown auf " + ChatColor.YELLOW + ticks + ChatColor.GREEN + " Tick(s) gesetzt.");
            }
            case "crafter" -> {
                Integer ticks = args.length == 2 ? parseTicks(args[1]) : null;
                if (ticks == null || ticks < 0 || ticks > 100) {
                    sender.sendMessage(prefix() + ChatColor.RED + "Benutzung: /" + label + " crafter <0-100>");
                    return true;
                }
                plugin.setCrafterTicks(ticks);
                sender.sendMessage(prefix() + ChatColor.GREEN + "Crafter-Ticks auf " + ChatColor.YELLOW + ticks + ChatColor.GREEN + " gesetzt.");
            }
            case "info" -> sendInfo(sender);
            default -> sender.sendMessage(prefix() + ChatColor.RED + "Unbekannter Command. Nutze /" + label + " help");
        }
        return true;
    }

    private Integer parseTicks(String input) {
        try { return Integer.parseInt(input); }
        catch (NumberFormatException exception) { return null; }
    }

    private void sendInfo(CommandSender sender) {
        sender.sendMessage(prefix() + ChatColor.GREEN + "Aktuelle Einstellungen:");
        sender.sendMessage(ChatColor.GRAY + "Hopper-Cooldown: " + ChatColor.YELLOW + plugin.getHopperCooldown() + " Tick(s)");
        sender.sendMessage(ChatColor.GRAY + "Crafter-Ticks: " + ChatColor.YELLOW + plugin.getCrafterTicks());
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("goonermachines.admin")) return List.of();
        if (args.length == 1) return filter(List.of("help", "reload", "hopper", "crafter", "info"), args[0]);
        if (args.length == 2 && args[0].equalsIgnoreCase("hopper"))
            return filter(List.of("0", "1", "2", "3", "4", "5", "6", "7", "8"), args[1]);
        if (args.length == 2 && args[0].equalsIgnoreCase("crafter"))
            return filter(List.of("0", "1", "2", "5", "10", "20", "40", "60", "100"), args[1]);
        return List.of();
    }

    private List<String> filter(List<String> options, String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String option : options) if (option.startsWith(lower)) matches.add(option);
        return matches;
    }
}
