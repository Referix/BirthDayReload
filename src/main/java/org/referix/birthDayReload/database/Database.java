package org.referix.birthDayReload.database;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

/**
 * З'єднання з birthdays.db. Драйвер SQLite вже входить до складу Paper.
 */
public class Database implements AutoCloseable {

    private final Connection connection;

    public Database(File dataFolder) throws SQLException, IOException {
        if (!dataFolder.isDirectory() && !dataFolder.mkdirs()) {
            throw new IOException("Cannot create data folder: " + dataFolder);
        }
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite driver not found, Paper is required", e);
        }
        connection = DriverManager.getConnection("jdbc:sqlite:" + new File(dataFolder, "birthdays.db").getAbsolutePath());
        setup();
    }

    /**
     * is_wished: рік останнього подарунка (0 — ще не було, 1 — запис зі старих версій).
     * greeted_year: рік останнього привітання.
     */
    private void setup() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS player_data (" +
                    "player_uuid TEXT PRIMARY KEY, birthday TEXT, is_wished INTEGER, wished TEXT)");

            Set<String> columns = new HashSet<>();
            try (ResultSet rs = st.executeQuery("PRAGMA table_info(player_data)")) {
                while (rs.next()) columns.add(rs.getString("name"));
            }
            if (!columns.contains("greeted_year")) {
                st.execute("ALTER TABLE player_data ADD COLUMN greeted_year INTEGER NOT NULL DEFAULT 0");
            }
        }
    }

    Connection connection() {
        return connection;
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
