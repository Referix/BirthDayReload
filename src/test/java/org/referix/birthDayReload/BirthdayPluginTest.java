package org.referix.birthDayReload;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.referix.birthDayReload.playerdata.PlayerData;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Стандартний config.yml: Discord вимкнено, LuckPerms і PlaceholderAPI відсутні. */
class BirthdayPluginTest {

    private static final ZoneId KYIV = ZoneId.of("Europe/Kiev");

    private ServerMock server;
    private BirthDayReload plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        server.addSimpleWorld("world");
        plugin = MockBukkit.load(BirthDayReload.class);
        setDate("2026-05-10");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void setDate(String date) {
        setInstant(LocalDate.parse(date).atTime(12, 0).atZone(KYIV).toInstant().toString());
    }

    private void setInstant(String instant) {
        plugin.getCalendar().setClock(Clock.fixed(Instant.parse(instant), KYIV));
    }

    private PlayerMock playerWithBirthday(String name, String date) {
        PlayerMock player = server.addPlayer(name);
        PlayerData data = plugin.getPlayerManager().getPlayerData(player);
        data.setBirthday(LocalDate.parse(date));
        plugin.getPlayerManager().savePlayerData(data);
        messages(player);
        return player;
    }

    private void rejoin(PlayerMock player) {
        player.disconnect();
        player.reconnect();
    }

    private static int presents(PlayerMock player) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.PLAYER_HEAD) count += item.getAmount();
        }
        return count;
    }

    private static String messages(PlayerMock player) {
        StringBuilder text = new StringBuilder();
        for (var m = player.nextComponentMessage(); m != null; m = player.nextComponentMessage()) {
            text.append(PlainTextComponentSerializer.plainText().serialize(m)).append('\n');
        }
        return text.toString();
    }

    @SuppressWarnings("deprecation")
    private boolean chatIsSwallowed(PlayerMock player, String text) {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, player, text, new HashSet<>(Set.of(player)));
        server.getPluginManager().callEvent(event);
        server.getScheduler().performOneTick();
        return event.isCancelled();
    }

    private Block placedPresent() {
        Block block = server.getWorld("world").getBlockAt(0, 10, 0);
        block.setType(Material.PLAYER_HEAD);
        Skull skull = (Skull) block.getState();
        skull.getPersistentDataContainer().set(plugin.getTextureKey(), PersistentDataType.STRING, "x");
        skull.update();
        return block;
    }

    @Test
    void enablesWithoutLuckPermsAndPlaceholderApi() {
        assertTrue(plugin.isEnabled());
        assertEquals("1.1.0", plugin.getDescription().getVersion());
    }

    @Test
    void chatWorksAfterEnteringWishesWithDiscordDisabled() {
        PlayerMock player = server.addPlayer();
        player.performCommand("birthday set 12-31");
        assertTrue(chatIsSwallowed(player, "a bike"));
        assertFalse(chatIsSwallowed(player, "hello"));
        assertEquals("a bike", plugin.getPlayerManager().getPlayerData(player).getWishes());
        assertTrue(messages(player).contains("We will remember your birthday"));
    }

    @Test
    void presentIsGivenAutomaticallyOncePerYearEveryYear() {
        PlayerMock player = playerWithBirthday("Steve", "2000-05-11");
        rejoin(player);
        assertEquals(0, presents(player));

        setDate("2026-05-11");
        rejoin(player);
        assertEquals(1, presents(player));
        assertTrue(messages(player).contains("Happy Birthday, Steve"));
        rejoin(player);
        assertEquals(1, presents(player));
        assertEquals("", messages(player));

        // Між святами гравець не заходив
        setDate("2027-05-11");
        rejoin(player);
        assertEquals(2, presents(player));
    }

    @Test
    void onlinePlayerIsCelebratedAtMidnight() {
        PlayerMock player = playerWithBirthday("Steve", "2000-05-11");
        setDate("2026-05-11");
        server.getScheduler().performTicks(60 * 20 * 2 + 1);
        assertEquals(1, presents(player));
    }

    @Test
    void configuredTimezoneIsUsed() {
        // У Києві вже 11 травня, за UTC ще 10-те
        plugin.getCalendar().setClock(Clock.fixed(Instant.parse("2026-05-10T22:30:00Z"), ZoneId.of("UTC")));
        assertEquals(LocalDate.of(2026, 5, 10), plugin.getCalendar().today());
        plugin.reloadPlugin();
        assertEquals(LocalDate.of(2026, 5, 11), plugin.getCalendar().today());
    }

    @Test
    void settingTodayAsBirthdayDoesNotGivePresent() {
        PlayerMock player = server.addPlayer();
        player.performCommand("birthday set 05-10");
        assertTrue(messages(player).contains("Happy Birthday"));
        rejoin(player);
        assertEquals(0, presents(player));
    }

    @Test
    void invalidDatesShowTheFormatHint() {
        PlayerMock player = server.addPlayer();
        for (String date : new String[]{"abc", "13-40", "02-31"}) {
            player.performCommand("birthday set " + date);
            assertTrue(messages(player).contains("Use MM-dd"), date);
            assertNull(plugin.getPlayerManager().getPlayerData(player).getBirthday());
        }
    }

    @Test
    void presentGoesToTheNamedPlayer() {
        PlayerMock admin = server.addPlayer("Admin");
        admin.setOp(true);
        PlayerMock target = server.addPlayer("Alex");
        admin.performCommand("birthday present give Alex");
        assertEquals(1, presents(target));
        assertEquals(0, presents(admin));

        target.performCommand("birthday present give Alex");
        assertEquals(1, presents(target));
    }

    @Test
    void protectedPresentGivesNothing() {
        PlayerMock player = server.addPlayer();
        server.getPluginManager().registerEvents(new Listener() {
            @EventHandler(priority = EventPriority.LOW)
            public void protect(BlockBreakEvent e) {
                e.setCancelled(true);
            }
        }, plugin);
        server.getPluginManager().callEvent(new BlockBreakEvent(placedPresent(), player));
        assertFalse(player.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void brokenPresentGivesItems() {
        PlayerMock player = server.addPlayer();
        BlockBreakEvent event = new BlockBreakEvent(placedPresent(), player);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isDropItems());
        assertTrue(player.getInventory().contains(Material.DIAMOND, 5));
    }

    @Test
    void itemsThatDoNotFitAreDropped() {
        PlayerMock player = server.addPlayer();
        // MockBukkit, на відміну від сервера, кладе предмети й у слоти броні
        for (int i = 0; i < player.getInventory().getSize(); i++) player.getInventory().setItem(i, new ItemStack(Material.STONE, 64));
        plugin.getBirthdayService().givePresent(player);
        assertEquals(1, player.getWorld().getEntitiesByClass(org.bukkit.entity.Item.class).size());
    }

    @Test
    void listAndDeleteWorkForOfflinePlayers() {
        PlayerMock offline = playerWithBirthday("Alex", "2000-01-07");
        offline.disconnect();
        PlayerMock admin = server.addPlayer("Admin");
        admin.setOp(true);

        admin.performCommand("birthday list");
        server.getScheduler().waitAsyncTasksFinished();
        String list = messages(admin);
        assertTrue(list.contains("Alex") && list.contains("01-07"), list);
        assertEquals(1, plugin.getPlayerManager().loadAllBirthdays().size());

        server.dispatchCommand(server.getConsoleSender(), "birthday delete Alex");
        assertEquals(0, plugin.getPlayerManager().loadAllBirthdays().size());
    }
}
