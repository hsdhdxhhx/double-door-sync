package io.github.hsdhdxhhx.doubledoorsync;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class DoubleDoorSyncCommand implements CommandExecutor, TabCompleter {

    private final DoubleDoorSyncPlugin plugin;

    public DoubleDoorSyncCommand(DoubleDoorSyncPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(plugin.getMessage("usage", "<yellow>Usage: /doubledoorsync <toggle|reload>"));
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "toggle" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.getMessage("players-only", "<red>This command can only be used by players."));
                    return true;
                }
                if (!player.hasPermission("doubledoorsync.use")) {
                    player.sendMessage(plugin.getMessage("no-permission", "<red>You do not have permission to use this command."));
                    return true;
                }
                boolean enabled = plugin.toggleSync(player.getUniqueId());
                if (enabled) {
                    player.sendMessage(plugin.getMessage("toggled-on", "<green>Double door syncing enabled."));
                } else {
                    player.sendMessage(plugin.getMessage("toggled-off", "<yellow>Double door syncing disabled."));
                }
                return true;
            }
            case "reload" -> {
                if (!sender.hasPermission("doubledoorsync.admin")) {
                    sender.sendMessage(plugin.getMessage("no-permission", "<red>You do not have permission to use this command."));
                    return true;
                }
                plugin.loadSettings();
                sender.sendMessage(plugin.getMessage("reloaded", "<green>Configuration reloaded."));
                return true;
            }
            default -> {
                sender.sendMessage(plugin.getMessage("usage", "<yellow>Usage: /doubledoorsync <toggle|reload>"));
                return true;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }

        String input = args[0].toLowerCase(Locale.ROOT);
        List<String> completions = new ArrayList<>();
        if (sender instanceof Player && sender.hasPermission("doubledoorsync.use") && "toggle".startsWith(input)) {
            completions.add("toggle");
        }
        if (sender.hasPermission("doubledoorsync.admin") && "reload".startsWith(input)) {
            completions.add("reload");
        }
        return completions;
    }
}
