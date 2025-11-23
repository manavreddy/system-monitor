package com.example.monitor;

import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static Config INSTANCE;
    private final Properties props = new Properties();

    private Config() {
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in != null) props.load(in);
        } catch (Exception ignored) {}
    }

    public static synchronized Config get() {
        if (INSTANCE == null) INSTANCE = new Config();
        return INSTANCE;
    }

    private int getInt(String key, int def) {
        try { return Integer.parseInt(props.getProperty(key)); } catch (Exception e) { return def; }
    }

    private String getString(String key, String def) {
        String v = props.getProperty(key);
        return v == null ? def : v;
    }

    public int getMetricInterval() { return getInt("metric.interval", 2000); }
    public int getLogInterval() { return getInt("log.interval", 2000); }
    public int getReportInterval() { return getInt("report.interval", 10000); }
    public int getReportWindowSeconds() { return getInt("report.window", 60); }
    public String getLogFile() { return getString("log.file", "logs/app.log"); }
    public String getDbFile() { return getString("db.file", "system.db"); }
}
