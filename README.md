# DroidClean OSINT

Native Android application built with Kotlin, Jetpack Compose, Material 3, and Room (`storage_cleaner.db`).

## Ported Features

- **Native Mobile Cleaner**: Animated circular storage gauge, staged storage diagnostics, Deep Scan vs. Sandbox mode toggle, per-category inspection bottom sheet, single-file and bulk cleanup, and tactile audio feedback.
- **Bootstrap WebView / API Mode**: Mirrors the `Storage Cleaner (PHP+SQLite)` interface with live REST API request/response traffic tracing (`api.php?action=scan|clean|history`) and a SQLite cleanup history modal.
- **OSINT Threat Lab & Warning Guard**: VirusTotal-style MD5/SHA-1/SHA-256 hash auditor, 72-engine vendor telemetry breakdown, preset malware/clean APK samples, malicious binary confirmation dialog before deletion, and one-tap `clean_rules` rule creation.
- **SQLite & Rules Inspector**: Real Room-backed `storage_cleaner.db` managing `clean_rules` (including `is_active` and `is_malicious` toggles) and `cleanup_logs`, plus an interactive SQLite 3 SQL Console.
- **Source & APK Architecture Viewer**: Inspect, copy, and share reference `api.php`, `schema.sql`, `index.html`, `AndroidManifest.xml`, and `StorageBridge.java` files.
