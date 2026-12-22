package org.referix.birthDayReload.database;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.referix.birthDayReload.playerdata.PlayerData;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseTest {

    @Test
    void databaseFromOldVersionIsUpgraded(@TempDir File folder) throws Exception {
        UUID uuid = UUID.randomUUID();
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + new File(folder, "birthdays.db"));
             Statement st = c.createStatement()) {
            st.execute("CREATE TABLE player_data (player_uuid TEXT PRIMARY KEY,birthday TEXT,is_wished INTEGER,wished TEXT)");
            st.execute("INSERT INTO player_data VALUES ('" + uuid + "', '2000-05-11', 1, 'a bike, a car')");
            st.execute("INSERT INTO player_data VALUES ('" + UUID.randomUUID() + "', NULL, 0, '')");
        }
        for (int i = 0; i < 2; i++) { // друге відкриття не повинно міняти схему знову
            try (Database database = new Database(folder)) {
                PlayerDataDAO dao = new PlayerDataDAO(database);
                PlayerData data = dao.loadPlayerData(uuid).orElseThrow();
                assertEquals(LocalDate.of(2000, 5, 11), data.getBirthday());
                assertEquals("a bike, a car", data.getWishes());
                assertEquals(0, data.getGreetedYear());
                assertEquals(1, dao.loadAllBirthdays().size());
            }
        }
    }
}
