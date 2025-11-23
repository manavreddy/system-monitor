package com.example.monitor;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class CLI extends Thread {
    public volatile boolean running = true;

    public void stopRunning() { running = false; }

    public void run() {
        Scanner sc = new Scanner(System.in);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

        while (running) {
            System.out.println();
            System.out.println(Ansi.info("Menu:"));
            System.out.println(Ansi.info("1. View live metrics (read last metric row)"));
            System.out.println(Ansi.info("2. View last 10 alerts"));
            System.out.println(Ansi.info("3. Generate report now"));
            System.out.println(Ansi.info("4. Exit"));
            System.out.print(Ansi.success("Choose: "));
            String line = sc.nextLine().trim();
            try {
                int choice = Integer.parseInt(line);
                switch (choice) {
                    case 1:
                        Database.Metric m = Database.get().getLastMetric();
                        if (m == null) System.out.println("No metrics yet.");
                        else {
                            System.out.println("Timestamp: " + fmt.format(Instant.ofEpochSecond(m.timestamp)));
                            System.out.println(String.format("CPU: %.2f%% | Memory: %.2f MB", m.cpu, m.memory));
                        }
                        break;
                    case 2:
                        List<Database.Alert> alerts = Database.get().lastAlerts(10);
                        if (alerts.isEmpty()) System.out.println("No alerts.");
                        else {
                            for (Database.Alert a : alerts) {
                                System.out.println(fmt.format(Instant.ofEpochSecond(a.timestamp)) + " - " + a.message);
                            }
                        }
                        break;
                    case 3:
                        int window = Config.get().getReportWindowSeconds();
                        double[] avg = Database.get().averageMetrics(window);
                        int cnt = Database.get().countAlerts(window);
                        System.out.println(Ansi.info("--- Report ---"));
                        System.out.println(Ansi.info(String.format("Avg CPU: %.2f%%", avg[0])));
                        System.out.println(Ansi.info(String.format("Avg Memory: %.2f MB", avg[1])));
                        System.out.println(Ansi.warn("Alerts in last " + window + "s: " + cnt));
                        System.out.println(Ansi.info("----------------"));
                        break;
                    case 4:
                        System.out.println("Exiting...");
                        // trigger JVM shutdown to allow main's shutdown hook to run
                        sc.close();
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Unknown choice");
                }
            } catch (NumberFormatException nfe) {
                System.out.println("Please enter a number 1-4");
            } catch (Exception e) {
                System.out.println("CLI error: " + e);
            }
        }
    }
}
