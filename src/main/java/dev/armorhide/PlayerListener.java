package dev.armorhide;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;

public final class PlayerListener implements Listener {

    private final Plugin plugin;
    private final HideManager manager;

    public PlayerListener(Plugin plugin, HideManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        manager.register(player);
        reapplyLater(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        manager.unregister(event.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        reapplyLater(event.getPlayer());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        reapplyLater(event.getPlayer());
    }

    /** Entity id bisa berubah (respawn), jadi daftarkan ulang lalu kirim ulang armor. */
    private void reapplyLater(Player player) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                manager.register(player);
                manager.refreshViewers(player);
                manager.refreshSelf(player);
            }
        }, 2L);
    }
}
