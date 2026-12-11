package dev.armorhide;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Menangani /off dan /on (dibedakan lewat nama command). */
public final class ToggleCommand implements TabExecutor {

    private static final List<String> OPTIONS = List.of("helmet", "chestplate", "leggings", "boots", "all");

    private final HideManager manager;

    public ToggleCommand(HideManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Command ini hanya untuk player.", NamedTextColor.RED));
            return true;
        }

        boolean hide = command.getName().equalsIgnoreCase("off");

        if (args.length != 1) {
            player.sendMessage(Component.text(
                    "Pemakaian: /" + command.getName() + " <helmet|chestplate|leggings|boots|all>",
                    NamedTextColor.YELLOW));
            return true;
        }

        String input = args[0].toLowerCase(Locale.ROOT);
        List<ArmorSlot> targets;
        String shown;
        if (input.equals("all") || input.equals("semua")) {
            targets = List.of(ArmorSlot.values());
            shown = "semua armor";
        } else {
            ArmorSlot slot = ArmorSlot.fromInput(input);
            if (slot == null) {
                player.sendMessage(Component.text(
                        "Slot tidak dikenal. Pilih: helmet, chestplate, leggings, boots, all.",
                        NamedTextColor.RED));
                return true;
            }
            targets = List.of(slot);
            shown = slot.label();
        }

        for (ArmorSlot slot : targets) {
            manager.setHidden(player, slot, hide);
        }
        manager.refreshViewers(player);
        manager.refreshSelf(player);

        if (hide) {
            player.sendMessage(Component.text("Disembunyikan dari pemain lain: " + shown, NamedTextColor.GREEN));
        } else {
            player.sendMessage(Component.text("Ditampilkan ke pemain lain: " + shown, NamedTextColor.GREEN));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            for (String option : OPTIONS) {
                if (option.startsWith(prefix)) {
                    result.add(option);
                }
            }
        }
        return result;
    }
}
