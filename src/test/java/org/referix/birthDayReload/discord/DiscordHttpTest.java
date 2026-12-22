package org.referix.birthDayReload.discord;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscordHttpTest {

    @Test
    void quotesAndLineBreaksAreEscaped() {
        String text = "line 1\nsays \"hi\" \\ end";
        var embed = JsonParser.parseString(DiscordHttp.buildEmbed("t", text, 255))
                .getAsJsonObject().getAsJsonArray("embeds").get(0).getAsJsonObject();
        assertEquals(text, embed.get("description").getAsString());
        assertEquals(255, embed.get("color").getAsInt());
    }
}
