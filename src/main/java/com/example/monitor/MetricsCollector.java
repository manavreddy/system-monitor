package com.example.monitor;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;

public class MetricsCollector extends Thread {
    private final SystemInfo systemInfo = new SystemInfo();
    private final CentralProcessor cpu = systemInfo.getHardware().getProcessor();
    private final GlobalMemory memory = systemInfo.getHardware().getMemory();

    public volatile boolean running = true;

    public void stopRunning() {
        running = false;
    }

    public void run() {
        // Use tick snapshots for OSHI API
        long[] prevTicks = cpu.getSystemCpuLoadTicks();
        while (running) {
            double cpuLoad = cpu.getSystemCpuLoadBetweenTicks(prevTicks) * 100;
            prevTicks = cpu.getSystemCpuLoadTicks();
            long usedMemory = memory.getTotal() - memory.getAvailable();
            long totalMemory = memory.getTotal();

            double usedMemoryMb = usedMemory / 1_000_000.0;

            System.out.println("CPU: " + String.format("%.2f", cpuLoad) +
                               "% | Memory: " + String.format("%.0f", usedMemoryMb) +
                               "MB / " + (totalMemory / 1_000_000) + "MB");

            // Persist metrics to DB
            try {
                Database.get().insertMetric(cpuLoad, usedMemoryMb);
            } catch (Exception e) {
                System.out.println("MetricsCollector DB error: " + e);
            }

            try { Thread.sleep(Config.get().getMetricInterval()); } catch (Exception ignored) {}
        }
    }
}
