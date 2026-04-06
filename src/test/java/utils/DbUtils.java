package utils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DbUtils {
    private String url;
    private String user;
    private String password;

    public DbUtils(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        // Try to load common drivers for better portability
        try {
            if (url != null && url.startsWith("jdbc:mysql")) {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } else if (url != null && url.startsWith("jdbc:h2")) {
                Class.forName("org.h2.Driver");
            }
        } catch (ClassNotFoundException ignored) {
            // Driver may be available via ServiceLoader; ignore if not found
        }
        return DriverManager.getConnection(url, user, password);
    }

    public void execute(String sql) throws SQLException {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.execute(sql);
        }
    }

    public void executeUpdate(String sql, Object... params) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
        }
    }

    public List<String[]> query(String sql) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        try (Connection c = getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            while (rs.next()) {
                String[] row = new String[cols];
                for (int i = 0; i < cols; i++) row[i] = rs.getString(i + 1);
                rows.add(row);
            }
        }
        return rows;
    }
}