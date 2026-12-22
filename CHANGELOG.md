# Changelog

## 1.1.0

### Fixed
- Players could no longer chat after entering their wishes when Discord was disabled.
- Presents could only be received once: they are now available every year.
- Presents are now really delivered automatically, also to players who are online at midnight.
- `/birthday present give <player>` now gives the present to that player.
- Breaking a present in a protected region no longer duplicates its items.
- The plugin failed to start without LuckPerms.
- The `currentDate` timezone from the config was ignored.
- An invalid date caused an internal error; dates such as 02-31 are now rejected.
- Discord messages no longer block the server, and support quotes and several lines.
- Present items that do not fit into the inventory are dropped next to the player instead of being lost.
- Placed presents are no longer destroyed by explosions or water.
- `/birthday list` shows all players, `/birthday delete` works for offline players and from the console.
- LuckPerms time in months (`3mo`) was read as minutes.
- Players born on February 29 are celebrated on February 28 in non-leap years.
- An emptied present inventory is now saved.

### Changed
- `/birthday reload` also reloads the Discord settings and the timezone.
- PlaceholderAPI is optional.
- `/birthday present open` requires `birthday.present.open`.
- The JAR is much smaller (about 90 KB instead of 3.6 MB).

### Added
- `Present.auto-give` (default `true`).
- `Present.allow-on-set-day` (default `false`): players who set their birthday to the current day get no present that year.

### Updating
Replace the old JAR. Birthdays are kept and new options are added to `config.yml` automatically.
Check two things first: `currentDate` now takes effect (default `Europe/Kiev`), and the present configured with
`/birthday present open` (5 diamonds by default) is now given out automatically.
