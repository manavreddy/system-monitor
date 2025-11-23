package com.example.monitor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DatabaseTest {

    @Test
    void testInsertAndQuery() {
        // Use in-memory DB (no real files touched)
        Database db = Database.inMemory();

        // Insert test values
        db.insertMetric(50.0, 1024.0);
        db.insertAlert("Test alert");

        // Get last metric
        Database.Metric m = db.getLastMetric();
        assertNotNull(m, "Metric should not be null");
        assertEquals(50.0, m.cpu, 0.001, "CPU value mismatch");
        assertEquals(1024.0, m.memory, 0.001, "Memory value mismatch");

        // Get alerts
        var alerts = db.lastAlerts(1);
        assertFalse(alerts.isEmpty(), "Alerts should not be empty");
        assertEquals("Test alert", alerts.get(0).message);

        // Close
        db.close();
    }
}
