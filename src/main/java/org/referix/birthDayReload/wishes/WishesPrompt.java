package org.referix.birthDayReload.wishes;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.referix.birthDayReload.BirthDayReload;
import org.referix.birthDayReload.playerdata.PlayerData;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Діалог "напиши побажання в чат" після /birthday set.
 * Перше повідомлення гравця стає побажаннями й не потрапляє в загальний чат.
 */
public class WishesPrompt implements Listener {

    private final BirthDayReload plugin;
    private final Set<UUID> pending = ConcurrentHashMap.newKeySet();

    public WishesPrompt(BirthDayReload plugin) {
        this.plugin = plugin;
    }

    public void ask(Player player) {
        pending.add(player.getUniqueId());
        player.sendMessage(plugin.getMessageManager().WISHES_PROMPT);
    }

    public void cancel(UUID uuid) {
        pending.remove(uuid);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void captureAnswer(AsyncPlayerChatEvent chat) {
        // remove() одразу знімає очікування: помилка під час збереження не заблокує чат
        if (pending.remove(chat.getPlayer().getUniqueId())) {
            chat.setCancelled(true);
            // Подія асинхронна, а база й повідомлення обробляються в основному потоці
            plugin.getServer().getScheduler().runTask(plugin, () -> save(chat.getPlayer(), chat.getMessage()));
        }
    }

    @EventHandler
    public void forgetOnQuit(PlayerQuitEvent quit) {
        cancel(quit.getPlayer().getUniqueId());
    }

    private void save(Player player, String answer) {
        PlayerData data = plugin.getPlayerManager().getPlayerData(player);
        if (data.getBirthday() == null) return; // адміністратор встиг видалити дату

        data.setWishes(answer);
        plugin.getPlayerManager().savePlayerData(data);
        player.sendMessage(plugin.getMessageManager().BIRTHDAY_SET_SUCCESS);
        plugin.getDiscordHttp().announceNewBirthday(player.getName(),
                plugin.getMessageManager().formatDate(data.getBirthday()), answer);
    }
}
