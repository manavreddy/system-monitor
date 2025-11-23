package com.example.monitor;

import java.io.*;
import java.nio.file.*;

public class LogWatcher extends Thread {
    private final String path;

    public LogWatcher(String path) {
        this.path = path;
    }

    public void run() {
        try {
            Path logPath = Paths.get(path);
            if (!Files.exists(logPath)) {
                Files.createDirectories(logPath.getParent());
                Files.createFile(logPath);
            }

            long lastSize = 0;

            while (running) {
                long newSize = Files.size(logPath);
                if (newSize > lastSize) {
                    try (RandomAccessFile raf = new RandomAccessFile(path, "r")) {
                        raf.seek(lastSize);
                        String line;
                        while ((line = raf.readLine()) != null) {
                            if (line.contains("ERROR") ||
                                line.contains("WARN") ||
                                line.contains("Exception")) {
                                System.out.println("[LOG ALERT] " + line);
                                // Persist alert
                                try { Database.get().insertAlert(line); } catch (Exception e) { System.out.println("LogWatcher DB error: " + e); }
                            }
                        }
                    }
                    lastSize = newSize;
                }

                Thread.sleep(Config.get().getLogInterval());
            }
        } catch (Exception e) {
            System.out.println("LogWatcher error: " + e);
        }
    }

    public volatile boolean running = true;

    public void stopRunning() {
        running = false;
    }
}
