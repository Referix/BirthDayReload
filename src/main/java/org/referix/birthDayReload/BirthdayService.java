package org.referix.birthDayReload;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.referix.birthDayReload.discord.DiscordHttp;
import org.referix.birthDayReload.playerdata.PlayerData;
import org.referix.birthDayReload.playerdata.PlayerManager;
import org.referix.birthDayReload.utils.BirthdayCalendar;
import org.referix.birthDayReload.utils.configmannagers.MessageManager;
import org.referix.birthDayReload.utils.headutils.CustomHeadUtil;

/**
 * Святкування дня народження: привітання, Discord і подарунок — кожне один раз на рік.
 */
public class BirthdayService {

    private final BirthDayReload plugin;
    private final PlayerManager playerManager;
    private final MessageManager messages;
    private final BirthdayCalendar calendar;
    private final DiscordHttp discord;

    public BirthdayService(BirthDayReload plugin, PlayerManager playerManager, MessageManager messages,
                           BirthdayCalendar calendar, DiscordHttp discord) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.messages = messages;
        this.calendar = calendar;
        this.discord = discord;
    }

    public boolean isBirthdayToday(PlayerData data) {
        return calendar.isBirthdayToday(data.getBirthday());
    }

    /** Викликається при вході гравця, о півночі та після встановлення дати. */
    public void celebrate(Player player) {
        PlayerData data = playerManager.getPlayerData(player);
        if (!isBirthdayToday(data)) return;

        int year = calendar.today().getYear();
        boolean greet = data.getGreetedYear() != year;
        boolean give = messages.PRESENT_AUTO_GIVE && data.getPresentYear() != year;
        if (!greet && !give) return;

        // Спочатку зберігаємо, щоб помилка нижче не призвела до повторної видачі
        if (greet) data.setGreetedYear(year);
        if (give) data.setPresentYear(year);
        playerManager.savePlayerData(data);

        if (greet) {
            player.sendMessage(MessageManager.replace(messages.BIRTHDAY_SELEBRATION_MESSAGE_FIRST, "player", player.getName()));
            player.sendMessage(MessageManager.replace(messages.BIRTHDAY_SELEBRATION_MESSAGE_SECOND, "player", player.getName()));
            discord.sendHappyBirthdayMessage(player.getName());
        }
        if (give) givePresent(player);
    }

    /** Гравець щойно вказав дату. */
    public void onBirthdaySet(Player player) {
        PlayerData data = playerManager.getPlayerData(player);
        if (isBirthdayToday(data) && !messages.PRESENT_ALLOW_ON_SET_DAY) {
            data.setPresentYear(calendar.today().getYear());
            playerManager.savePlayerData(data);
        }
        celebrate(player);
    }

    /** @return false, якщо подарунок цього року вже отримано */
    public boolean claimPresent(Player player) {
        PlayerData data = playerManager.getPlayerData(player);
        int year = calendar.today().getYear();
        if (data.getPresentYear() == year) return false;
        data.setPresentYear(year);
        playerManager.savePlayerData(data);
        givePresent(player);
        return true;
    }

    public void givePresent(Player player) {
        giveOrDrop(player, CustomHeadUtil.getNumberHead(1, plugin.getTextureKey()));
    }

    /** Кладе предмет в інвентар, а те, що не влізло, кидає під ноги. */
    public static void giveOrDrop(Player player, ItemStack item) {
        for (ItemStack left : player.getInventory().addItem(item.clone()).values()) {
            player.getWorld().dropItem(player.getLocation(), left);
        }
    }
}
