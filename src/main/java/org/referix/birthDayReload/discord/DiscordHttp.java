package org.referix.birthDayReload.discord;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.referix.birthDayReload.utils.configmannagers.DiscordConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;

/**
 * Надсилає повідомлення в Discord. Об'єкт існує завжди: якщо Discord вимкнено, методи нічого не роблять.
 */
public class DiscordHttp {

    private final Logger logger;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private volatile DiscordConfig config;

    public DiscordHttp(DiscordConfig config, Logger logger) {
        this.config = config;
        this.logger = logger;
    }

    public void setConfig(DiscordConfig config) {
        this.config = config;
    }

    public void announceNewBirthday(String playerName, String birthday, String playerWishes) {
        DiscordConfig c = config;
        if (!c.isEnabled() || !c.isEnableSetBirthdayMessage()) return;
        send(c, c.getSetBirthdayTitle(), c.getSetBirthdayMessage(), c.getSetBirthdayColor(),
                "%player%", playerName, "%date%", birthday, "%wishes%", playerWishes);
    }

    public void sendHappyBirthdayMessage(String player) {
        DiscordConfig c = config;
        if (!c.isEnabled() || !c.isEnableHappyBirthdayMessage()) return;
        send(c, c.getHappyBirthdayTitle(), c.getHappyBirthdayMessage(), c.getHappyBirthdayColor(), "%player%", player);
    }

    public void sendAdminDeleteBirthdayMessage(String admin, String target) {
        DiscordConfig c = config;
        if (!c.isEnabled() || !c.isEnableDeleteBirthdayMessage()) return;
        send(c, c.getAdminDeleteBirthdayTitle(), c.getAdminDeleteBirthdayMessage(), c.getAdminDeleteBirthdayColor(),
                "%player%", admin, "%target_player%", target);
    }

    private void send(DiscordConfig c, String title, List<String> lines, String color, String... placeholders) {
        String body = buildEmbed(replace(title, placeholders), replace(String.join("\n", lines), placeholders), parseColor(color));
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://discord.com/api/v10/channels/" + c.getChannelId() + "/messages"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bot " + c.getToken())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).whenComplete((response, error) -> {
                if (error != null) {
                    logger.warning("Failed to send Discord message: " + error.getMessage());
                } else if (response.statusCode() / 100 != 2) {
                    logger.warning("Discord rejected the message (HTTP " + response.statusCode() + "): " + response.body());
                }
            });
        } catch (IllegalArgumentException e) {
            // Текст винятку може містити токен, тому не виводимо його
            logger.warning("Discord.token or Discord.channel-id in config.yml is invalid.");
        }
    }

    static String buildEmbed(String title, String description, int color) {
        JsonObject embed = new JsonObject();
        embed.addProperty("title", title);
        embed.addProperty("description", description);
        embed.addProperty("color", color);
        JsonArray embeds = new JsonArray();
        embeds.add(embed);
        JsonObject root = new JsonObject();
        root.add("embeds", embeds);
        return root.toString();
    }

    private static String replace(String text, String... placeholders) {
        for (int i = 0; i < placeholders.length; i += 2) {
            text = text.replace(placeholders[i], placeholders[i + 1]);
        }
        return text;
    }

    private int parseColor(String hexColor) {
        try {
            return Integer.parseInt(hexColor.replace("#", ""), 16);
        } catch (NumberFormatException e) {
            logger.warning("Invalid Discord color: " + hexColor + ". Using white.");
            return 0xFFFFFF;
        }
    }
}
