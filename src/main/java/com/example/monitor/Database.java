package com.example.monitor;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static Database INSTANCE;

    private final String url;     // jdbc:sqlite:...
    private Connection conn;      // actual connection object

    // ------------------------------------------------------------
    // 1. Primary constructor (used by singleton)
    // ------------------------------------------------------------
    private Database() {
        this.url = "jdbc:sqlite:" + Config.get().getDbFile();
        connect();
        createTables();
    }

    // ------------------------------------------------------------
    // 2. Test-friendly constructor (in-memory DB)
    // ------------------------------------------------------------
    public Database(String url) {
        this.url = url;
        connect();
        createTables();
    }

    // ------------------------------------------------------------
    // Singleton accessor
    // ------------------------------------------------------------
    public static synchronized Database get() {
        if (INSTANCE == null) {
            INSTANCE = new Database();
        }
        return INSTANCE;
    }

    // ------------------------------------------------------------
    // In-memory DB factory for testing
    // ------------------------------------------------------------
    public static Database inMemory() {
        return new Database("jdbc:sqlite::memory:");
    }

    // ------------------------------------------------------------
    // Connect + create tables
    // ------------------------------------------------------------
    private void connect() {
        try {
            conn = DriverManager.getConnection(url);
        } catch (SQLException e) {
            throw new RuntimeException("Database connection failed: " + url, e);
        }
    }

    private void createTables() {
        try (Statement s = conn.createStatement()) {
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS metrics(\n" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                "  timestamp TEXT,\n" +
                "  cpu REAL,\n" +
                "  memory REAL\n" +
                ");");

            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS alerts(\n" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                "  timestamp TEXT,\n" +
                "  message TEXT\n" +
                ");");

        } catch (SQLException e) {
            throw new RuntimeException("Failed creating tables", e);
        }
    }


    // ------------------------------------------------------------
    // Insert operations
    // ------------------------------------------------------------
    public synchronized void insertMetric(double cpu, double memory) {
        String sql = "INSERT INTO metrics(timestamp,cpu,memory) VALUES(?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(Instant.now().getEpochSecond()));
            ps.setDouble(2, cpu);
            ps.setDouble(3, memory);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("insertMetric error: " + e);
        }
    }

    public synchronized void insertAlert(String message) {
        String sql = "INSERT INTO alerts(timestamp,message) VALUES(?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(Instant.now().getEpochSecond()));
            ps.setString(2, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("insertAlert error: " + e);
        }
    }

    // ------------------------------------------------------------
    // Data model classes
    // ------------------------------------------------------------
    public static class Alert {
        public final long timestamp;
        public final String message;
        public Alert(long ts, String msg) {
            timestamp = ts;
            message = msg;
        }
    }

    public static class Metric {
        public final long timestamp;
        public final double cpu;
        public final double memory;
        public Metric(long ts, double cpu, double mem) {
            this.timestamp = ts;
            this.cpu = cpu;
            this.memory = mem;
        }
    }

    // ------------------------------------------------------------
    // Select operations
    // ------------------------------------------------------------
    public synchronized List<Alert> lastAlerts(int limit) {
        List<Alert> out = new ArrayList<>();
        String sql = "SELECT timestamp,message FROM alerts ORDER BY id DESC LIMIT ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long ts = Long.parseLong(rs.getString("timestamp"));
                    String msg = rs.getString("message");
                    out.add(new Alert(ts, msg));
                }
            }
        } catch (SQLException e) {
            System.out.println("lastAlerts error: " + e);
        }
        return out;
    }

    public synchronized Metric getLastMetric() {
        String sql = "SELECT timestamp,cpu,memory FROM metrics ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                long ts = Long.parseLong(rs.getString("timestamp"));
                double cpu = rs.getDouble("cpu");
                double mem = rs.getDouble("memory");
                return new Metric(ts, cpu, mem);
            }
        } catch (SQLException e) {
            System.out.println("getLastMetric error: " + e);
        }
        return null;
    }

    public synchronized double[] averageMetrics(int lastSeconds) {
        double[] res = {0.0, 0.0};
        String sql =
            "SELECT AVG(cpu) AS ac, AVG(memory) AS am " +
            "FROM metrics WHERE CAST(timestamp AS INTEGER) >= (strftime('%s','now') - ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lastSeconds);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    res[0] = rs.getDouble("ac");
                    res[1] = rs.getDouble("am");
                }
            }
        } catch (SQLException e) {
            System.out.println("averageMetrics error: " + e);
        }
        return res;
    }

    public synchronized int countAlerts(int lastSeconds) {
        String sql =
            "SELECT COUNT(*) AS c FROM alerts " +
            "WHERE CAST(timestamp AS INTEGER) >= (strftime('%s','now') - ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lastSeconds);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.getInt("c");
            }
        } catch (SQLException e) {
            System.out.println("countAlerts error: " + e);
        }
        return 0;
    }

    // ------------------------------------------------------------
    // Close
    // ------------------------------------------------------------
    public synchronized void close() {
        try {
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.out.println("Database close error: " + e);
        }
    }
}
