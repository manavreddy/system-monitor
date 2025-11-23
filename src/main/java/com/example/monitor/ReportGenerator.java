package com.example.monitor;

public class ReportGenerator extends Thread {
    public volatile boolean running = true;

    public void stopRunning() { running = false; }

    public void run() {
        while (running) {
            try {
                int window = Config.get().getReportWindowSeconds();
                double[] avg = Database.get().averageMetrics(window);
                int alerts = Database.get().countAlerts(window);

                System.out.println(Ansi.info("--- Report ---"));
                System.out.println(Ansi.info(String.format("Avg CPU: %.2f%%", avg[0])));
                System.out.println(Ansi.info(String.format("Avg Memory: %.2f MB", avg[1])));
                System.out.println(Ansi.warn("Alerts in last " + window + "s: " + alerts));
                System.out.println(Ansi.info("----------------"));

                Thread.sleep(Config.get().getReportInterval());
            } catch (InterruptedException e) {
                // exit loop
                running = false;
            } catch (Exception e) {
                System.out.println("ReportGenerator error: " + e);
            }
        }
    }
}
