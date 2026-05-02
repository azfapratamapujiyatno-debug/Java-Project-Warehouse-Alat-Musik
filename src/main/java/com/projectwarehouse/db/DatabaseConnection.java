package com.projectwarehouse.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Simple JDBC connection utility.
 *
 * Behavior / contract:
 * - Reads DB connection information from environment variables DB_URL, DB_USER, DB_PASSWORD if present.
 * - Otherwise falls back to loading src/main/resources/db.properties from the classpath/project root.
 * - Returns a java.sql.Connection or throws SQLException on failure.
 *
 * Usage: call DatabaseConnection.getConnection() and remember to close the Connection.
 */
public class DatabaseConnection {

    private static final String DEFAULT_PROPERTIES_PATH = "src/main/resources/db.properties";

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (url != null && user != null) {
            // env vars provided
            return DriverManager.getConnection(url, user, password);
        }

        // fallback to properties file
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(DEFAULT_PROPERTIES_PATH)) {
            props.load(fis);
        } catch (IOException e) {
            throw new SQLException("Unable to load DB properties from " + DEFAULT_PROPERTIES_PATH + " and no environment variables set.", e);
        }

        String propUrl = props.getProperty("db.url");
        String propUser = props.getProperty("db.user");
        String propPassword = props.getProperty("db.password");

        if (propUrl == null || propUser == null) {
            throw new SQLException("db.url and db.user must be set in properties file or via environment variables");
        }

        return DriverManager.getConnection(propUrl, propUser, propPassword);
    }

    /**
     * Small test helper to verify a connection can be made.
     * Run: mvn exec:java or package and run the class on the classpath.
     */
    public static void main(String[] args) {
        System.out.println("Attempting DB connection...");
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Connection successful: " + conn.getMetaData().getURL());
            } else {
                System.out.println("Connection returned null or closed");
            }
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
