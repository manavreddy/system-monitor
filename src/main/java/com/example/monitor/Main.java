package com.example.monitor;

public class Main {
    public static void main(String[] args) {
    System.out.println(Ansi.info("System Monitor starting..."));

    MetricsCollector mc = new MetricsCollector();
    LogWatcher lw = new LogWatcher(Config.get().getLogFile());
        ReportGenerator rg = new ReportGenerator();
        CLI cli = new CLI();

        // Start threads
        mc.start();
        lw.start();
        rg.start();
        cli.start();

        // Ensure clean shutdown: stop threads and close DB
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down, stopping threads and closing DB...");
            try { mc.stopRunning(); } catch (Exception ignored) {}
            try { lw.stopRunning(); } catch (Exception ignored) {}
            try { rg.stopRunning(); } catch (Exception ignored) {}
            try { cli.stopRunning(); } catch (Exception ignored) {}
            try { Database.get().close(); } catch (Exception ignored) {}
        }));
    }
}
