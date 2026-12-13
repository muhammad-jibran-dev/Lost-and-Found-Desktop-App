package com.example.finialprojectcode;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

public class DatabaseManager {
    private static Connection sharedConnection;
    private static long lastUsed = 0;
    private static String DB_URL;
    private static String DB_USER;
    private static String DB_PASSWORD;

    // Reads db.properties from inside the packaged JAR/EXE
    private static void loadSettings() throws DatabaseException {
        if (DB_URL != null) {
            return;
        }

        Properties settings = new Properties();
        try (InputStream in = DatabaseManager.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new DatabaseException("Cannot find db.properties inside resources folder.");
            }
            settings.load(in);
        } catch (IOException e) {
            throw new DatabaseException("Cannot read the file db.properties: " + e.getMessage());
        }

        String host = read(settings, "db.host");
        String port = read(settings, "db.port");
        String name = read(settings, "db.name");
        String user = read(settings, "db.user");
        String password = read(settings, "db.password");

        if (host == null || name == null || user == null || password == null) {
            throw new DatabaseException("db.properties is not complete. "
                    + "db.host, db.name, db.user and db.password are required.");
        }
        if (port == null) {
            port = "4000";
        }

        DB_USER = user;
        DB_PASSWORD = password;
        DB_URL = "jdbc:mysql://" + host + ":" + port + "/" + name
                + "?sslMode=VERIFY_IDENTITY";
    }

    private static String read(Properties settings, String key) {
        String value = settings.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    public static synchronized Connection getConnection() throws DatabaseException {
        loadSettings();
        try {
            long now = System.currentTimeMillis();
            boolean idleTooLong = now - lastUsed > 60_000;

            if (sharedConnection == null
                    || sharedConnection.isClosed()
                    || (idleTooLong && !sharedConnection.isValid(3))) {
                sharedConnection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
            lastUsed = now;
        } catch (SQLException e) {
            throw new DatabaseException("Cannot connect to the database. "
                    + "Check your internet and db.properties. (" + e.getMessage() + ")");
        }

        final Connection real = sharedConnection;
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("close")) {
                        return null;
                    }
                    try {
                        return method.invoke(real, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    public static void initialize() throws DatabaseException {
        createTables();
        createDefaultAdmin();
    }

    private static void createTables() throws DatabaseException {
        String users = "CREATE TABLE IF NOT EXISTS users ("
                + "reg_no VARCHAR(20) PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "password VARCHAR(100) NOT NULL, "
                + "phone VARCHAR(20), "
                + "is_admin TINYINT(1) NOT NULL DEFAULT 0)";
        String images = "CREATE TABLE IF NOT EXISTS item_images ("
                + "item_id INT PRIMARY KEY, "
                + "image MEDIUMBLOB NOT NULL)";

        String items = "CREATE TABLE IF NOT EXISTS items ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "type VARCHAR(10) NOT NULL, "
                + "name VARCHAR(100) NOT NULL, "
                + "category VARCHAR(30) NOT NULL, "
                + "description TEXT, "
                + "location VARCHAR(100) NOT NULL, "
                + "item_date DATE NOT NULL, "
                + "status VARCHAR(20) NOT NULL, "
                + "posted_by VARCHAR(20) NOT NULL, "
                + "contact VARCHAR(20), "
                + "kept_at VARCHAR(100), "
                + "question1 VARCHAR(200), question2 VARCHAR(200), question3 VARCHAR(200), "
                + "answer1 VARCHAR(100), answer2 VARCHAR(100), answer3 VARCHAR(100))";

        String claims = "CREATE TABLE IF NOT EXISTS claims ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "item_id INT NOT NULL, "
                + "claimer_reg_no VARCHAR(20) NOT NULL, "
                + "answer1_given VARCHAR(200), "
                + "answer2_given VARCHAR(200), "
                + "answer3_given VARCHAR(200), "
                + "status VARCHAR(10) NOT NULL, "
                + "claim_date DATE NOT NULL)";

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute(users);
            st.execute(items);
            st.execute(claims);
            st.execute(images);
        } catch (SQLException e) {
            throw new DatabaseException("Cannot create the tables: " + e.getMessage());
        }
    }

    private static void createDefaultAdmin() throws DatabaseException {
        String sql = "INSERT IGNORE INTO users (reg_no, name, password, phone, is_admin) "
                + "VALUES ('ADMIN', 'Security Admin', 'admin123', '', 1)";

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        } catch (SQLException e) {
            throw new DatabaseException("Cannot create the default admin: " + e.getMessage());
        }
    }
}
