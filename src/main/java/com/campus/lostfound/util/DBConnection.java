package com.campus.lostfound.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Provides JDBC connections using settings from db.properties on the classpath.
 */
public final class DBConnection {
    private static final String PROPS_FILE = "db.properties";
    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(PROPS_FILE)) {
            if (in == null) {
                throw new IllegalStateException("Missing " + PROPS_FILE + " on classpath.");
            }
            Properties props = new Properties();
            props.load(in);
            String driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            url = props.getProperty("db.url");
            username = props.getProperty("db.username");
            password = props.getProperty("db.password");
            Class.forName(driver);
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Failed to initialize DBConnection: " + e.getMessage());
        }
    }

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
