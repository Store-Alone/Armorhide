package dev.armorhide;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Menyimpan slot armor mana yang disembunyikan tiap player.
 * Disimpan permanen di PersistentDataContainer player (bitmask), dan di-cache
 * di memori supaya aman dibaca dari thread packet (netty).
 */
public final class HideManager {

    private final NamespacedKey maskKey;
    private final Map<UUID, Integer> masks = new ConcurrentHashMap<>();
    private final Map<Integer, UUID> entityIds = new ConcurrentHashMap<>();

    public HideManager(Plugin plugin) {
        this.maskKey = new NamespacedKey(plugin, "hidden_armor");
    }

    /** Daftarkan player (entity id + mask tersimpan). Panggil di main thread. */
    public void register(Player player) {
        UUID id = player.getUniqueId();
        entityIds.values().removeIf(id::equals);
        entityIds.put(player.getEntityId(), id);

        int mask = player.getPersistentDataContainer()
                .getOrDefault(maskKey, PersistentDataType.INTEGER, 0);
        if (mask == 0) {
            masks.remove(id);
        } else {
            masks.put(id, mask);
        }
    }

    public void unregister(Player player) {
        UUID id = player.getUniqueId();
        entityIds.values().removeIf(id::equals);
        masks.remove(id);
    }

    /** Dipanggil dari thread packet: hanya baca map thread-safe. */
    public boolean isHidden(int entityId, ArmorSlot slot) {
        UUID id = entityIds.get(entityId);
        if (id == null) {
            return false;
        }
        return (masks.getOrDefault(id, 0) & slot.bit()) != 0;
    }

    /** Dipanggil dari thread packet: dipakai untuk menyembunyikan armor dari layar pemiliknya sendiri. */
    public boolean isHiddenFor(UUID id, ArmorSlot slot) {
        return id != null && (masks.getOrDefault(id, 0) & slot.bit()) != 0;
    }

    /** Kirim ulang inventory ke pemiliknya (lewat listener, jadi armor yang di-off tampil kosong). */
    public void refreshSelf(Player owner) {
        owner.updateInventory();
    }

    public boolean isHidden(Player player, ArmorSlot slot) {
        return (masks.getOrDefault(player.getUniqueId(), 0) & slot.bit()) != 0;
    }

    public void setHidden(Player player, ArmorSlot slot, boolean hidden) {
        UUID id = player.getUniqueId();
        int mask = masks.getOrDefault(id, 0);
        int updated = hidden ? (mask | slot.bit()) : (mask & ~slot.bit());

        PersistentDataContainer pdc = player.getPersistentDataContainer();
        if (updated == 0) {
            masks.remove(id);
            pdc.remove(maskKey);
        } else {
            masks.put(id, updated);
            pdc.set(maskKey, PersistentDataType.INTEGER, updated);
        }
    }

    /**
     * Kirim ulang armor asli ke semua yang sedang melihat player ini.
     * Packet-nya tetap lewat listener, jadi slot yang di-off otomatis jadi kosong.
     */
    public void refreshViewers(Player owner) {
        PlayerInventory inventory = owner.getInventory();
        Map<EquipmentSlot, ItemStack> real = new EnumMap<>(EquipmentSlot.class);
        for (ArmorSlot slot : ArmorSlot.values()) {
            ItemStack item = slot.itemFrom(inventory);
            real.put(slot.bukkitSlot(), item == null ? new ItemStack(Material.AIR) : item);
        }
        for (Player viewer : owner.getTrackedBy()) {
            viewer.sendEquipmentChange(owner, real);
        }
    }
}
