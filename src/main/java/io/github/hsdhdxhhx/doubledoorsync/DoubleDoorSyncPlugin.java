package io.github.hsdhdxhhx.doubledoorsync;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DoubleDoorSyncPlugin extends JavaPlugin {

    private final Set<UUID> disabledPlayers = ConcurrentHashMap.newKeySet();
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    private boolean ignoreWhileSneaking;
    private boolean syncDoors;
    private boolean syncTrapdoors;
    private boolean syncFenceGates;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();

        getServer().getPluginManager().registerEvents(new DoorSyncListener(this), this);

        PluginCommand command = getCommand("doubledoorsync");
        if (command != null) {
            DoubleDoorSyncCommand executor = new DoubleDoorSyncCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
    }

    public void loadSettings() {
        reloadConfig();
        ignoreWhileSneaking = getConfig().getBoolean("ignore-while-sneaking", true);
        syncDoors = getConfig().getBoolean("sync-doors", true);
        syncTrapdoors = getConfig().getBoolean("sync-trapdoors", true);
        syncFenceGates = getConfig().getBoolean("sync-fence-gates", true);
    }

    public boolean isIgnoreWhileSneaking() {
        return ignoreWhileSneaking;
    }

    public boolean isSyncDoors() {
        return syncDoors;
    }

    public boolean isSyncTrapdoors() {
        return syncTrapdoors;
    }

    public boolean isSyncFenceGates() {
        return syncFenceGates;
    }

    public boolean isSyncEnabled(UUID playerId) {
        return !disabledPlayers.contains(playerId);
    }

    public boolean toggleSync(UUID playerId) {
        if (disabledPlayers.remove(playerId)) {
            return true;
        }
        disabledPlayers.add(playerId);
        return false;
    }

    public Component getMessage(String key, String fallback) {
        String prefix = getConfig().getString("messages.prefix", "<gray>[<gold>DoubleDoorSync<gray>] ");
        String body = getConfig().getString("messages." + key, fallback);
        return miniMessage.deserialize(prefix + body);
    }
}
