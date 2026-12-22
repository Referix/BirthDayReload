package org.referix.birthDayReload.papi;

import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.referix.birthDayReload.BirthDayReload;
import org.referix.birthDayReload.playerdata.PlayerData;

public class BirthdayPlaceholder extends PlaceholderExpansion {

    private final BirthDayReload plugin;

    public BirthdayPlaceholder(BirthDayReload plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "birthday";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Referix";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true; // Розширення лишається після /papi reload
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String identifier) {
        if (player == null) return "";

        PlayerData data = plugin.getPlayerManager().getPlayerData(player);
        boolean today = plugin.getBirthdayService().isBirthdayToday(data);

        return switch (identifier) {
            case "date" -> data.getBirthday() == null ? "Not set" : plugin.getMessageManager().formatDate(data.getBirthday());
            case "is_today" -> today ? "Yes" : "No";
            case "wished" -> data.getPresentYear() == plugin.getCalendar().today().getYear() ? "Yes" : "No";
            case "prefix" -> {
                if (!today) yield "";
                String prefix = LegacyComponentSerializer.legacyAmpersand().serialize(plugin.getMessageManager().BIRTHDAY_BOY_PREFIX);
                yield PlaceholderAPI.setPlaceholders(player, prefix) + "&r";
            }
            default -> null;
        };
    }
}
