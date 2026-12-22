package org.referix.birthDayReload.command;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.referix.birthDayReload.BirthDayReload;
import org.referix.birthDayReload.BirthdayService;
import org.referix.birthDayReload.inventory.PresentInventory;

public class InventoryCommand {

    private static final String USAGE = "§cUsage: /birthday present <open|give [player]>";

    private final BirthDayReload plugin;
    private final PresentInventory presentInventory;

    public InventoryCommand(BirthDayReload plugin, PresentInventory presentInventory) {
        this.plugin = plugin;
        this.presentInventory = presentInventory;
    }

    public void handleInventory(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(USAGE);
            return;
        }
        switch (args[1].toLowerCase()) {
            case "open" -> handleOpen(sender);
            case "give" -> {
                if (args.length > 2) handleGiveOther(sender, args[2]);
                else handleClaim(sender);
            }
            default -> sender.sendMessage(USAGE);
        }
    }

    private void handleOpen(CommandSender sender) {
        if (lacksPermission(sender, "birthday.present.open")) return;
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return;
        }
        presentInventory.open(player);
        player.sendMessage("§aYou have opened the birthday present inventory.");
    }

    /** /birthday present give <player> — видача адміністратором, без перевірки дати. */
    private void handleGiveOther(CommandSender sender, String name) {
        if (lacksPermission(sender, "birthday.present.give")) return;
        Player target = Bukkit.getPlayerExact(name);
        if (target == null) {
            sender.sendMessage(plugin.getMessageManager().BIRTHDAY_DELETE_PLAYER_NOT_FOUND);
            return;
        }
        plugin.getBirthdayService().givePresent(target);
        target.sendMessage("§aYou have received your birthday present!");
        if (sender != target) sender.sendMessage("§aThe present has been given to " + target.getName() + ".");
    }

    /** /birthday present give — гравець забирає власний подарунок. */
    private void handleClaim(CommandSender sender) {
        if (lacksPermission(sender, "birthday.present")) return;
        if (!(sender instanceof Player player)) {
            sender.sendMessage(USAGE);
            return;
        }
        BirthdayService service = plugin.getBirthdayService();
        if (!service.isBirthdayToday(plugin.getPlayerManager().getPlayerData(player))) {
            player.sendMessage("§cIt's not your birthday today!");
        } else if (service.claimPresent(player)) {
            player.sendMessage("§aYou have received your birthday present!");
        } else {
            player.sendMessage("§cYou have already received your birthday present.");
        }
    }

    private boolean lacksPermission(CommandSender sender, String permission) {
        if (sender.hasPermission(permission)) return false;
        sender.sendMessage("§cYou don't have permission to use this command.");
        return true;
    }
}
