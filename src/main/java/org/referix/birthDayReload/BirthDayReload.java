package org.referix.birthDayReload;

import net.luckperms.api.LuckPermsProvider;
import org.bstats.bukkit.Metrics;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.referix.birthDayReload.command.MainCommand;
import org.referix.birthDayReload.database.Database;
import org.referix.birthDayReload.database.PlayerDataDAO;
import org.referix.birthDayReload.discord.DiscordHttp;
import org.referix.birthDayReload.inventory.InventoryClickHandler;
import org.referix.birthDayReload.inventory.InventoryManager;
import org.referix.birthDayReload.inventory.PresentInventory;
import org.referix.birthDayReload.papi.BirthdayPlaceholder;
import org.referix.birthDayReload.playerdata.PlayerManager;
import org.referix.birthDayReload.playerdata.PlayerRunnable;
import org.referix.birthDayReload.utils.BirthdayCalendar;
import org.referix.birthDayReload.utils.configmannagers.DiscordConfig;
import org.referix.birthDayReload.utils.configmannagers.ItemManagerConfig;
import org.referix.birthDayReload.utils.configmannagers.MessageManager;
import org.referix.birthDayReload.utils.luckperm.LuckPerm;
import org.referix.birthDayReload.wishes.WishesPrompt;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.Clock;
import java.util.logging.Level;

public class BirthDayReload extends JavaPlugin {

    private static final int BSTATS_ID = 24407;

    private static BirthDayReload instance;

    private final BirthdayCalendar calendar = new BirthdayCalendar(Clock.systemDefaultZone());
    private NamespacedKey textureKey;
    private Database database;
    private PlayerManager playerManager;
    private MessageManager messageManager;
    private DiscordHttp discordHttp;
    private BirthdayService birthdayService;
    private WishesPrompt wishesPrompt;

    @Override
    public void onEnable() {
        instance = this;
        textureKey = new NamespacedKey(this, "custom_texture");

        saveDefaultConfig();
        syncConfigWithDefaults();
        reloadConfig();

        try {
            database = new Database(getDataFolder());
        } catch (SQLException | IOException e) {
            getLogger().log(Level.SEVERE, "Cannot open the database, disabling the plugin", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        playerManager = new PlayerManager(new PlayerDataDAO(database));
        messageManager = new MessageManager(this);
        calendar.setZone(getConfig().getString("currentDate"), getLogger());
        discordHttp = new DiscordHttp(new DiscordConfig(getConfig()), getLogger());
        birthdayService = new BirthdayService(this, playerManager, messageManager, calendar, discordHttp);
        wishesPrompt = new WishesPrompt(this);

        PresentInventory presentInventory = new PresentInventory("Present", 45, new ItemManagerConfig(this));
        InventoryManager.registerInventory(presentInventory);

        new MainCommand("birthday", this, presentInventory);
        getServer().getPluginManager().registerEvents(new InventoryClickHandler(), this);
        getServer().getPluginManager().registerEvents(wishesPrompt, this);
        getServer().getPluginManager().registerEvents(new MainListener(this, presentInventory, createLuckPerm()), this);

        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new BirthdayPlaceholder(this).register();
        } else {
            getLogger().info("PlaceholderAPI not found, %birthday_...% placeholders are unavailable.");
        }

        new PlayerRunnable(calendar, birthdayService)
                .runTaskTimer(this, PlayerRunnable.PERIOD_TICKS, PlayerRunnable.PERIOD_TICKS);
        new Metrics(this, BSTATS_ID);
    }

    @Override
    public void onDisable() {
        if (database == null) return;
        try {
            database.close();
        } catch (SQLException e) {
            getLogger().log(Level.WARNING, "Cannot close the database", e);
        }
    }

    /** /birthday reload: конфіг, повідомлення, часовий пояс і Discord. */
    public void reloadPlugin() {
        messageManager.reloadMessages();
        reloadConfig();
        calendar.setZone(getConfig().getString("currentDate"), getLogger());
        discordHttp.setConfig(new DiscordConfig(getConfig()));
        getServer().getOnlinePlayers().forEach(birthdayService::celebrate);
    }

    // Класи LuckPerms відсутні, якщо плагін не встановлено, тому спершу перевіряємо його наявність
    private LuckPerm createLuckPerm() {
        if (!getServer().getPluginManager().isPluginEnabled("LuckPerms")) return null;
        getLogger().info("LuckPerms detected. Enabling related features.");
        return new LuckPerm(LuckPermsProvider.get(), messageManager);
    }

    /** Додає в config.yml на сервері ключі, що з'явилися в нових версіях. */
    private void syncConfigWithDefaults() {
        File configFile = new File(getDataFolder(), "config.yml");
        try (InputStream stream = getResource("config.yml")) {
            if (stream == null) return;
            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
            YamlConfiguration server = YamlConfiguration.loadConfiguration(configFile);

            boolean updated = false;
            for (String key : defaults.getKeys(true)) {
                if (defaults.isConfigurationSection(key) || server.contains(key)) continue;
                server.set(key, defaults.get(key));
                updated = true;
            }
            if (updated) server.save(configFile);
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Cannot add new options to config.yml", e);
        }
    }

    public NamespacedKey getTextureKey() {
        return textureKey;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public BirthdayCalendar getCalendar() {
        return calendar;
    }

    public DiscordHttp getDiscordHttp() {
        return discordHttp;
    }

    public BirthdayService getBirthdayService() {
        return birthdayService;
    }

    public WishesPrompt getWishesPrompt() {
        return wishesPrompt;
    }

    public static BirthDayReload getInstance() {
        return instance;
    }
}
