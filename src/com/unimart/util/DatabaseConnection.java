
package com.unimart.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * UniMart MySQL Database Connection Manager.
 * Covers Lectures 34–37: JDBC, Drivers and Connection Management.
 */
public class DatabaseConnection {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 3306;
    private static final String DEFAULT_DATABASE = "unimart_db";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "12345";

    private static final String DEFAULT_PARAMS =
            "?useSSL=false&allowPublicKeyRetrieval=true"
            + "&serverTimezone=UTC&createDatabaseIfNotExist=true";

    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;

    static {
        String host = System.getProperty(
                "unimart.db.host",
                System.getenv().getOrDefault(
                        "UNIMART_DB_HOST", DEFAULT_HOST
                )
        );

        String port = System.getProperty(
                "unimart.db.port",
                System.getenv().getOrDefault(
                        "UNIMART_DB_PORT",
                        String.valueOf(DEFAULT_PORT)
                )
        );

        String database = System.getProperty(
                "unimart.db.name",
                System.getenv().getOrDefault(
                        "UNIMART_DB_NAME", DEFAULT_DATABASE
                )
        );

        dbUrl = "jdbc:mysql://" + host + ":"
                + port + "/" + database + DEFAULT_PARAMS;

        dbUser = System.getProperty(
                "unimart.db.user",
                System.getenv().getOrDefault(
                        "UNIMART_DB_USER", DEFAULT_USER
                )
        );

        dbPassword = System.getProperty(
                "unimart.db.password",
                System.getenv().getOrDefault(
                        "UNIMART_DB_PASS", DEFAULT_PASSWORD
                )
        );

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println(
                    "[ERROR] MySQL JDBC Driver not found: "
                    + e.getMessage()
            );
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                dbUrl, dbUser, dbPassword
        );
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println(
                    "[ERROR] Database connection failed: "
                    + e.getMessage()
            );
            return false;
        }
    }

    public static String getDbUrl() {
        return dbUrl;
    }

    public static void setDbCredentials(
            String url, String user, String password
    ) {
        dbUrl = url;
        dbUser = user;
        dbPassword = password;
    }

    public static void setDbPassword(String password) {
        dbPassword = password;
    }

    public static String getDbUser() {
        return dbUser;
    }
}
