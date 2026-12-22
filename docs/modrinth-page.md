![BirthdayReload](https://raw.githubusercontent.com/Referix/BirthDayReload/master/assets/header.png)

**Make every player's birthday a server event.** Players enter their birthday once, and every year the plugin greets them, hands out a present, shows a birthday prefix and tells your Discord.

**Paper / Purpur 1.20+ · Java 17+ · No dependencies required**

![Features](https://raw.githubusercontent.com/Referix/BirthDayReload/master/assets/features.png)

- 🎁 **Presents:** build the present in an in-game menu. On their birthday the player gets a gift block: place it, break it, and out come the items with fireworks.
- 🕛 **Fully automatic:** works when a player joins, and at midnight for those already online. One present per year.
- 🏷️ **Birthday prefix:** show it in chat, tab or scoreboard through PlaceholderAPI. Oraxen and ItemsAdder glyphs are supported.
- 💬 **Wishes:** after setting the date, players write what they would like to get.
- 📢 **Discord:** customizable messages for new birthdays and celebrations.
- ⭐ **LuckPerms:** add the player to a group for a limited time, for example VIP for 7 days.
- 🌍 **Your format, your timezone:** dates with or without a year, any order, any separator.

![Quick start](https://raw.githubusercontent.com/Referix/BirthDayReload/master/assets/quick-start.png)

1. Put the JAR into `plugins` and restart the server.
2. Set your timezone in `config.yml` (`currentDate`) and run `/birthday reload`.
3. Run `/birthday present open` and put in the items you want to give. The default is 5 diamonds.

Optional: PlaceholderAPI for the prefix, LuckPerms for temporary groups, a Discord bot token for announcements.

![Commands](https://raw.githubusercontent.com/Referix/BirthDayReload/master/assets/commands.png)

| Command | What it does | Permission |
|---|---|---|
| `/birthday set <date>` | Set your birthday | `birthday.use` (everyone) |
| `/birthday delete <player>` | Delete a player's birthday | `birthday.delete` |
| `/birthday list` | Show all birthdays | `birthday.list` |
| `/birthday present open` | Edit the present | `birthday.present.open` |
| `/birthday present give <player>` | Give the present to a player | `birthday.present.give` |
| `/birthday present give` | Claim your own present if `auto-give` is off | `birthday.present` |
| `/birthday reload` | Reload the configuration | `birthday.reload` |

Everything except `birthday.use` is for operators by default.

![Placeholders](https://raw.githubusercontent.com/Referix/BirthDayReload/master/assets/placeholders.png)

| Placeholder | Result |
|---|---|
| `%birthday_prefix%` | Birthday prefix, empty on other days |
| `%birthday_date%` | The player's birthday, or `Not set` |
| `%birthday_is_today%` | `Yes` / `No` |
| `%birthday_wished%` | Present received this year: `Yes` / `No` |

![Support](https://raw.githubusercontent.com/Referix/BirthDayReload/master/assets/support.png)

Found a bug or have an idea? Write to us on [Discord](https://discord.gg/2dPFvFDRCH) or open an issue on [GitHub](https://github.com/Referix/BirthDayReload/issues).

This plugin uses [bStats](https://bstats.org) to collect anonymous usage statistics. You can turn it off in `plugins/bStats/config.yml`.
