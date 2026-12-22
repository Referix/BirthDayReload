package org.referix.birthDayReload.playerdata;

import org.bukkit.entity.Player;
import org.referix.birthDayReload.database.PlayerDataDAO;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Кеш даних гравців онлайн. Зміни одразу пишуться в базу. */
public class PlayerManager {

    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();
    private final PlayerDataDAO dao;

    public PlayerManager(PlayerDataDAO dao) {
        this.dao = dao;
    }

    public PlayerData getPlayerData(Player player) {
        return cache.computeIfAbsent(player.getUniqueId(),
                uuid -> dao.loadPlayerData(uuid).orElseGet(() -> new PlayerData(uuid)));
    }

    public void savePlayerData(PlayerData data) {
        dao.savePlayerData(data);
    }

    /** @return true, якщо дані існували */
    public boolean removePlayerData(UUID uuid) {
        cache.remove(uuid);
        return dao.deletePlayerData(uuid);
    }

    public void unload(UUID uuid) {
        cache.remove(uuid);
    }

    public List<PlayerData> loadAllBirthdays() {
        return dao.loadAllBirthdays();
    }
}
