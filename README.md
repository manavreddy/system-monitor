# system-monitor

Project Overview
----------------

A small Java system monitoring tool that samples CPU and memory, watches a log file for alerts, stores metrics and alerts in SQLite, and produces periodic reports.

Features
--------
- Metrics collection (CPU, memory)
- Log watcher for ERROR/WARN/Exception
- SQLite persistence for metrics and alerts
- Periodic reports and interactive CLI
- Packaged as a standalone fat JAR

Architecture (ASCII)
--------------------

  [MetricsCollector] ---> writes ---> [SQLite system.db] <--- LogWatcher writes --- [logs/app.log]
           |                                               |
           v                                               v
      [ReportGenerator]  <----------------------------  [CLI/Interactive]

How to run
----------

Build and package:

```bash
mvn -DskipTests package
```

Run the standalone JAR:

```bash
java -jar system-monitor-standalone.jar
```

Sample terminal output (colors removed)
------------------------------------

System Monitor starting...
CPU: 12.34% | Memory: 1024MB / 8192MB
[LOG ALERT] ERROR Something went wrong
--- Report ---
Avg CPU: 10.12%
Avg Memory: 980.00 MB
Alerts in last 60s: 1
----------------

SQLite schema overview
-----------------------

metrics(id INTEGER PRIMARY KEY, timestamp TEXT, cpu REAL, memory REAL)
alerts(id INTEGER PRIMARY KEY, timestamp TEXT, message TEXT)

Thread architecture
-------------------

- MetricsCollector: samples system and writes metrics
- LogWatcher: tails a log file and writes alerts
- ReportGenerator: computes summaries periodically
- CLI: interactive menu for live inspection

License
-------

MIT
