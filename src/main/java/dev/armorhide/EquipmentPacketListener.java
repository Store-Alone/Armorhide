package dev.armorhide;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import com.github.retrooper.packetevents.protocol.component.builtin.item.ItemEquippable;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowItems;

import java.util.List;
import java.util.UUID;

/**
 * Mencegat packet ENTITY_EQUIPMENT yang dikirim server ke viewer.
 * Kalau slot armor milik player itu di-off, itemnya diganti kosong.
 * Inventory asli tidak disentuh (proteksi & durability tetap normal).
 */
public final class EquipmentPacketListener extends PacketListenerAbstract {

    /** Asset armor yang sengaja tidak ada: klien menggambar "tidak ada armor". */
    private static final ResourceLocation HIDDEN_ASSET = new ResourceLocation("armorhide", "hidden");

    private final HideManager manager;
    private final boolean hideSelf;

    public EquipmentPacketListener(HideManager manager, boolean hideSelf) {
        super(PacketListenerPriority.NORMAL);
        this.manager = manager;
        this.hideSelf = hideSelf;
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (hideSelf) {
            if (event.getPacketType() == PacketType.Play.Server.WINDOW_ITEMS) {
                hideInOwnWindowItems(event);
                return;
            }
            if (event.getPacketType() == PacketType.Play.Server.SET_SLOT) {
                hideInOwnSetSlot(event);
                return;
            }
        }
        if (event.getPacketType() != PacketType.Play.Server.ENTITY_EQUIPMENT) {
            return;
        }

        WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(event);
        int entityId = packet.getEntityId();

        boolean changed = false;
        for (Equipment equipment : packet.getEquipment()) {
            ArmorSlot slot = ArmorSlot.fromPacketSlot(equipment.getSlot());
            if (slot != null && manager.isHidden(entityId, slot)) {
                equipment.setItem(ItemStack.EMPTY);
                changed = true;
            }
        }

        if (changed) {
            event.markForReEncode(true);
        }
    }

    /** Isi penuh inventory (window 0): armor slot 5..8 yang di-off dibuat tidak tergambar. */
    private void hideInOwnWindowItems(PacketSendEvent event) {
        WrapperPlayServerWindowItems packet = new WrapperPlayServerWindowItems(event);
        if (packet.getWindowId() != 0) {
            return;
        }
        UUID owner = event.getUser().getUUID();
        List<ItemStack> items = new java.util.ArrayList<>(packet.getItems());
        boolean changed = false;
        for (int index = 5; index <= 8 && index < items.size(); index++) {
            ArmorSlot slot = ArmorSlot.fromMenuSlot(index);
            if (slot != null && manager.isHiddenFor(owner, slot)) {
                ItemStack original = items.get(index);
                ItemStack invisible = invisibleWhenWorn(original);
                if (invisible != original) {
                    items.set(index, invisible);
                    changed = true;
                }
            }
        }
        if (changed) {
            packet.setItems(items);
            event.markForReEncode(true);
        }
    }

    /** Update satu slot di inventory (window 0). */
    private void hideInOwnSetSlot(PacketSendEvent event) {
        WrapperPlayServerSetSlot packet = new WrapperPlayServerSetSlot(event);
        if (packet.getWindowId() != 0) {
            return;
        }
        ArmorSlot slot = ArmorSlot.fromMenuSlot(packet.getSlot());
        if (slot != null && manager.isHiddenFor(event.getUser().getUUID(), slot)) {
            ItemStack original = packet.getItem();
            ItemStack invisible = invisibleWhenWorn(original);
            if (invisible != original) {
                packet.setItem(invisible);
                event.markForReEncode(true);
            }
        }
    }

    /**
     * Salinan item yang tetap sama persis di slot/tooltip (ikon 2D tidak berubah),
     * tapi model armor yang dipakai diarahkan ke asset yang tidak ada, jadi klien
     * tidak menggambar armornya (third person dan preview player di inventory).
     * Kalau item tidak punya komponen equippable, item dikembalikan apa adanya.
     */
    private static ItemStack invisibleWhenWorn(ItemStack item) {
        if (item == null || item.isEmpty()) {
            return item;
        }
        ItemEquippable current = item.getComponent(ComponentTypes.EQUIPPABLE).orElse(null);
        if (current == null) {
            return item;
        }
        ItemEquippable hidden = new ItemEquippable(
                current.getSlot(),
                current.getEquipSound(),
                HIDDEN_ASSET,
                current.getCameraOverlay(),
                current.getAllowedEntities(),
                current.isDispensable(),
                current.isSwappable(),
                current.isDamageOnHurt(),
                current.isEquipOnInteract(),
                current.isCanBeSheared(),
                current.getShearingSound());
        ItemStack copy = item.copy();
        copy.setComponent(ComponentTypes.EQUIPPABLE, hidden);
        return copy;
    }
}
