package com.resumescreener.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseUtil {
    private static final Properties props = new Properties();

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            DriverManager.setLoginTimeout(3);
            try (InputStream input = DatabaseUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (input == null) {
                    throw new RuntimeException("db.properties not found in classpath");
                }
                props.load(input);
            }
            ensureDatabaseAndSchema();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize DB config", e);
        }
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.username"),
                props.getProperty("db.password")
        );
    }

    private static void ensureDatabaseAndSchema() throws Exception {
        String dbUrl = props.getProperty("db.url");
        String user = props.getProperty("db.username");
        String pass = props.getProperty("db.password");

        String adminUrl = dbUrl.replaceFirst("/resume_screening(\\?.*)?$", "/?useSSL=false&serverTimezone=UTC&connectTimeout=3000&socketTimeout=5000&allowPublicKeyRetrieval=true");

        try (Connection adminConn = DriverManager.getConnection(adminUrl, user, pass);
             Statement adminStmt = adminConn.createStatement()) {
            adminStmt.executeUpdate("CREATE DATABASE IF NOT EXISTS resume_screening");
        }

        String createTableSql = "CREATE TABLE IF NOT EXISTS analysis_results ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "score INT NOT NULL,"
                + "keyword_coverage INT NOT NULL,"
                + "fit_level VARCHAR(20) NOT NULL,"
                + "missing_skills TEXT,"
                + "matched_skills TEXT,"
                + "recommendations TEXT,"
                + "summary TEXT,"
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        try (Connection appConn = DriverManager.getConnection(dbUrl, user, pass);
             Statement appStmt = appConn.createStatement()) {
            appStmt.executeUpdate(createTableSql);
        }
    }
}
