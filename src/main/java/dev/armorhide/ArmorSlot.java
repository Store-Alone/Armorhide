package dev.armorhide;

import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.Locale;

/** Empat slot armor yang bisa disembunyikan. */
public enum ArmorSlot {
    HELMET("helmet", 1, EquipmentSlot.HEAD,
            com.github.retrooper.packetevents.protocol.player.EquipmentSlot.HELMET),
    CHESTPLATE("chestplate", 2, EquipmentSlot.CHEST,
            com.github.retrooper.packetevents.protocol.player.EquipmentSlot.CHEST_PLATE),
    LEGGINGS("leggings", 4, EquipmentSlot.LEGS,
            com.github.retrooper.packetevents.protocol.player.EquipmentSlot.LEGGINGS),
    BOOTS("boots", 8, EquipmentSlot.FEET,
            com.github.retrooper.packetevents.protocol.player.EquipmentSlot.BOOTS);

    private final String label;
    private final int bit;
    private final EquipmentSlot bukkitSlot;
    private final com.github.retrooper.packetevents.protocol.player.EquipmentSlot packetSlot;

    ArmorSlot(String label, int bit, EquipmentSlot bukkitSlot,
              com.github.retrooper.packetevents.protocol.player.EquipmentSlot packetSlot) {
        this.label = label;
        this.bit = bit;
        this.bukkitSlot = bukkitSlot;
        this.packetSlot = packetSlot;
    }

    /** Index slot armor di menu inventory player (window id 0): 5 helm, 6 chest, 7 legging, 8 boots. */
    public static ArmorSlot fromMenuSlot(int index) {
        return switch (index) {
            case 5 -> HELMET;
            case 6 -> CHESTPLATE;
            case 7 -> LEGGINGS;
            case 8 -> BOOTS;
            default -> null;
        };
    }

    public String label() {
        return label;
    }

    public int bit() {
        return bit;
    }

    public EquipmentSlot bukkitSlot() {
        return bukkitSlot;
    }

    public ItemStack itemFrom(PlayerInventory inventory) {
        return switch (this) {
            case HELMET -> inventory.getHelmet();
            case CHESTPLATE -> inventory.getChestplate();
            case LEGGINGS -> inventory.getLeggings();
            case BOOTS -> inventory.getBoots();
        };
    }

    public static ArmorSlot fromPacketSlot(
            com.github.retrooper.packetevents.protocol.player.EquipmentSlot slot) {
        for (ArmorSlot armorSlot : values()) {
            if (armorSlot.packetSlot == slot) {
                return armorSlot;
            }
        }
        return null;
    }

    /** Terima beberapa nama/alias, termasuk ejaan "laggings". */
    public static ArmorSlot fromInput(String input) {
        return switch (input.toLowerCase(Locale.ROOT)) {
            case "helmet", "helm", "head", "kepala" -> HELMET;
            case "chestplate", "chest", "chest_plate", "baju" -> CHESTPLATE;
            case "leggings", "legging", "laggings", "pants", "celana" -> LEGGINGS;
            case "boots", "boot", "sepatu" -> BOOTS;
            default -> null;
        };
    }
}
