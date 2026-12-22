package org.referix.birthDayReload.database;

import org.referix.birthDayReload.playerdata.PlayerData;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Методи synchronized, бо з'єднання одне, а список читається асинхронно. */
public class PlayerDataDAO {

    private final Database database;

    public PlayerDataDAO(Database database) {
        this.database = database;
    }

    public synchronized void savePlayerData(PlayerData data) {
        String sql = "INSERT INTO player_data (player_uuid, birthday, is_wished, wished, greeted_year) VALUES (?, ?, ?, ?, ?) " +
                "ON CONFLICT(player_uuid) DO UPDATE SET birthday = excluded.birthday, is_wished = excluded.is_wished, " +
                "wished = excluded.wished, greeted_year = excluded.greeted_year";
        try (PreparedStatement st = database.connection().prepareStatement(sql)) {
            st.setString(1, data.getUniqueId().toString());
            st.setString(2, data.getBirthday() == null ? null : data.getBirthday().toString());
            st.setInt(3, data.getPresentYear());
            st.setString(4, data.getWishes());
            st.setInt(5, data.getGreetedYear());
            st.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot save birthday data of " + data.getUniqueId(), e);
        }
    }

    public synchronized Optional<PlayerData> loadPlayerData(UUID uuid) {
        try (PreparedStatement st = database.connection().prepareStatement("SELECT * FROM player_data WHERE player_uuid = ?")) {
            st.setString(1, uuid.toString());
            try (ResultSet rs = st.executeQuery()) {
                return rs.next() ? Optional.of(read(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot load birthday data of " + uuid, e);
        }
    }

    /** @return true, якщо запис існував */
    public synchronized boolean deletePlayerData(UUID uuid) {
        try (PreparedStatement st = database.connection().prepareStatement("DELETE FROM player_data WHERE player_uuid = ?")) {
            st.setString(1, uuid.toString());
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot delete birthday data of " + uuid, e);
        }
    }

    /** Усі гравці, які вказали дату, за порядком у календарі. */
    public synchronized List<PlayerData> loadAllBirthdays() {
        String sql = "SELECT * FROM player_data WHERE birthday IS NOT NULL AND birthday <> '' ORDER BY substr(birthday, 6)";
        try (PreparedStatement st = database.connection().prepareStatement(sql); ResultSet rs = st.executeQuery()) {
            List<PlayerData> result = new ArrayList<>();
            while (rs.next()) result.add(read(rs));
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot load the birthday list", e);
        }
    }

    private PlayerData read(ResultSet rs) throws SQLException {
        String birthday = rs.getString("birthday");
        String wishes = rs.getString("wished");
        return new PlayerData(
                UUID.fromString(rs.getString("player_uuid")),
                birthday == null || birthday.isEmpty() ? null : LocalDate.parse(birthday),
                rs.getInt("is_wished"),
                rs.getInt("greeted_year"),
                wishes == null ? "" : wishes);
    }
}
