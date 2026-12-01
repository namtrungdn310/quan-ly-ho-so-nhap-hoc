package model.dao;

import java.sql.*;
import java.util.Properties;
import java.io.InputStream;

public final class Database {
    private Database() { }
    public static Connection open() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = Database.class.getResourceAsStream("/db.properties")) {
            if (in == null) throw new IllegalStateException("Thiếu db.properties");
            p.load(in);
            // Optional per-machine overrides; this file is excluded from Git.
            try (InputStream local = Database.class.getResourceAsStream("/db.local.properties")) {
                if (local != null) p.load(local);
            }
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) { throw new SQLException("Không đọc được cấu hình kết nối.", e); }
        return DriverManager.getConnection(p.getProperty("url"), p.getProperty("username"), p.getProperty("password"));
    }
}
