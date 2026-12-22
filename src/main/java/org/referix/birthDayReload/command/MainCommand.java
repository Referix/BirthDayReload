package org.referix.birthDayReload.command;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.referix.birthDayReload.BirthDayReload;
import org.referix.birthDayReload.inventory.PresentInventory;
import org.referix.birthDayReload.playerdata.PlayerData;
import org.referix.birthDayReload.playerdata.PlayerManager;
import org.referix.birthDayReload.utils.configmannagers.MessageManager;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class MainCommand extends AbstractCommand {

    private final BirthDayReload plugin;
    private final MessageManager messageManager;
    private final PlayerManager playerManager;
    private final InventoryCommand inventoryCommand;

    public MainCommand(String command, BirthDayReload plugin, PresentInventory presentInventory) {
        super(command);
        this.plugin = plugin;
        this.messageManager = plugin.getMessageManager();
        this.playerManager = plugin.getPlayerManager();
        this.inventoryCommand = new InventoryCommand(plugin, presentInventory);
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (args.length < 1) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "set" -> handleSet(sender, args);
            case "delete" -> handleDelete(sender, args);
            case "list" -> handleList(sender);
            case "help" -> sendHelp(sender);
            case "reload" -> handleReload(sender);
            case "present" -> inventoryCommand.handleInventory(sender, args);
            default -> sender.sendMessage(messageManager.BIRTHDAY_UNKNOWN_COMMAND);
        }
        return true;
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("birthday.reload")) {
            sender.sendMessage("§cYou don't have permission to reload the plugin.");
            return;
        }
        try {
            plugin.reloadPlugin();
            sender.sendMessage("§aPlugin configuration and messages reloaded successfully.");
        } catch (RuntimeException e) {
            sender.sendMessage("§cAn error occurred while reloading the plugin. Check the console for details.");
            plugin.getLogger().log(Level.SEVERE, "Cannot reload the plugin", e);
        }
    }

    private void handleSet(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(messageManager.BIRTHDAY_ONLY_PLAYERS);
            return;
        }
        if (args.length != 2) {
            sendFormatError(player);
            return;
        }

        PlayerData data = playerManager.getPlayerData(player);
        if (data.getBirthday() != null) {
            player.sendMessage(MessageManager.replace(messageManager.BIRTHDAY_ALREADY_SET,
                    "date", messageManager.formatDate(data.getBirthday())));
            return;
        }

        LocalDate birthday;
        try {
            birthday = messageManager.parseDate(args[1]);
        } catch (DateTimeException e) {
            sendFormatError(player);
            return;
        }
        if (birthday.isAfter(plugin.getCalendar().today())) {
            player.sendMessage(messageManager.BIRTHDAY_SET_FUTURE_ERROR);
            return;
        }

        data.setBirthday(birthday);
        playerManager.savePlayerData(data);
        plugin.getBirthdayService().onBirthdaySet(player);

        plugin.getWishesPrompt().ask(player);
    }

    private void sendFormatError(Player player) {
        player.sendMessage(MessageManager.replace(messageManager.BIRTHDAY_SET_FORMAT_ERROR,
                "date", messageManager.getDateFormat()));
    }

    private void handleDelete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("birthday.delete")) {
            sender.sendMessage(messageManager.BIRTHDAY_DELETE_NO_PERMISSION);
            return;
        }
        if (args.length != 2) {
            sender.sendMessage(messageManager.BIRTHDAY_DELETE_USAGE);
            return;
        }

        OfflinePlayer target = Bukkit.getPlayerExact(args[1]);
        if (target == null) target = Bukkit.getOfflinePlayerIfCached(args[1]);
        if (target == null || !playerManager.removePlayerData(target.getUniqueId())) {
            sender.sendMessage(messageManager.BIRTHDAY_DELETE_PLAYER_NOT_FOUND);
            return;
        }

        plugin.getWishesPrompt().cancel(target.getUniqueId());

        String name = target.getName() == null ? args[1] : target.getName();
        sender.sendMessage(MessageManager.replace(messageManager.BIRTHDAY_DELETE_SUCCESS, "player", name));
        plugin.getDiscordHttp().sendAdminDeleteBirthdayMessage(sender.getName(), name);
    }

    private void handleList(CommandSender sender) {
        if (!sender.hasPermission("birthday.list")) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return;
        }
        // Читання бази та імен офлайн-гравців з диска не повинно гальмувати сервер
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            List<PlayerData> birthdays = playerManager.loadAllBirthdays();
            sender.sendMessage("§aList of all players' birthdays (" + birthdays.size() + "):");
            for (PlayerData data : birthdays) {
                String name = Bukkit.getOfflinePlayer(data.getUniqueId()).getName();
                sender.sendMessage("§7" + (name == null ? data.getUniqueId() : name)
                        + ": §e" + messageManager.formatDate(data.getBirthday()));
            }
        });
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§a===== §6Birthday Commands §a=====");
        sender.sendMessage("§e/birthday set <" + messageManager.getDateFormat() + "> §7- Set your birthday.");
        if (sender.hasPermission("birthday.delete")) {
            sender.sendMessage("§e/birthday delete <player> §7- Delete a player's birthday.");
        }
        if (sender.hasPermission("birthday.list")) {
            sender.sendMessage("§e/birthday list §7- List all players' birthdays.");
        }
        if (sender.hasPermission("birthday.present.open")) {
            sender.sendMessage("§e/birthday present open §7- Edit the birthday present.");
        }
        if (sender.hasPermission("birthday.present.give")) {
            sender.sendMessage("§e/birthday present give <player> §7- Give the present to a player.");
        }
        if (sender.hasPermission("birthday.reload")) {
            sender.sendMessage("§e/birthday reload §7- Reload the configuration.");
        }
        sender.sendMessage("§e/birthday help §7- Show this help message.");
        sender.sendMessage("§a================================");
    }

    /** Фільтрацію за введеним текстом робить AbstractCommand. */
    @Override
    public List<String> complete(CommandSender sender, String[] args) {
        List<String> completions = new ArrayList<>();
        String subCommand = args[0].toLowerCase();

        if (args.length == 1) {
            completions.add("set");
            completions.add("help");
            for (String name : List.of("delete", "list", "reload", "present")) {
                if (sender.hasPermission("birthday." + name)) completions.add(name);
            }
        } else if (args.length == 2 && subCommand.equals("set")) {
            completions.add(messageManager.getDateFormat());
        } else if (args.length == 2 && subCommand.equals("delete") && sender.hasPermission("birthday.delete")) {
            Bukkit.getOnlinePlayers().forEach(p -> completions.add(p.getName()));
        } else if (args.length == 2 && subCommand.equals("present")) {
            if (sender.hasPermission("birthday.present.open")) completions.add("open");
            if (sender.hasPermission("birthday.present") || sender.hasPermission("birthday.present.give")) completions.add("give");
        } else if (args.length == 3 && subCommand.equals("present") && args[1].equalsIgnoreCase("give")
                && sender.hasPermission("birthday.present.give")) {
            Bukkit.getOnlinePlayers().forEach(p -> completions.add(p.getName()));
        }
        return completions;
    }
}
