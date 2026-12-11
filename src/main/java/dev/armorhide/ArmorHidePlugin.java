package dev.armorhide;

import com.github.retrooper.packetevents.PacketEvents;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class ArmorHidePlugin extends JavaPlugin {

    private HideManager manager;
    private EquipmentPacketListener packetListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        boolean hideSelf = getConfig().getBoolean("hide-self", true);

        manager = new HideManager(this);

        packetListener = new EquipmentPacketListener(manager, hideSelf);
        PacketEvents.getAPI().getEventManager().registerListener(packetListener);

        getServer().getPluginManager().registerEvents(new PlayerListener(this, manager), this);

        ToggleCommand toggle = new ToggleCommand(manager);
        for (String name : new String[] {"off", "on"}) {
            PluginCommand command = getCommand(name);
            if (command != null) {
                command.setExecutor(toggle);
                command.setTabCompleter(toggle);
            }
        }

        // Kalau plugin di-load saat server sudah jalan (reload).
        for (Player player : getServer().getOnlinePlayers()) {
            manager.register(player);
            manager.refreshViewers(player);
            manager.refreshSelf(player);
        }
    }

    @Override
    public void onDisable() {
        if (packetListener != null) {
            PacketEvents.getAPI().getEventManager().unregisterListener(packetListener);
        }
        // Munculkan lagi semua armor yang tadi disembunyikan.
        if (manager != null) {
            for (Player player : getServer().getOnlinePlayers()) {
                manager.refreshViewers(player);
                manager.refreshSelf(player);
            }
        }
    }
}
