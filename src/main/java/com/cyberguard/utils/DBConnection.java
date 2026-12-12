package com.cyberguard.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Ouvre les connexions JDBC. Les propriétés système remplacent db.properties. */
public final class DBConnection {
    private DBConnection() { }

    public static Connection ouvrir() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
            if (in != null) p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new SQLException("Impossible de lire db.properties", e);
        }
        return DriverManager.getConnection(
                System.getProperty("db.url", p.getProperty("db.url")),
                System.getProperty("db.user", p.getProperty("db.user")),
                System.getProperty("db.password", p.getProperty("db.password")));
    }
}
