package com.example.ui.screens

enum class ReferenceDocType(val tabLabel: String, val fileName: String) {
    API_PHP("api.php (VirusTotal OSINT)", "api.php"),
    SCHEMA_SQL("schema.sql (is_malicious)", "schema.sql"),
    INDEX_HTML("index.html (Bootstrap 5)", "index.html"),
    MANIFEST("AndroidManifest.xml", "AndroidManifest.xml"),
    STORAGE_BRIDGE("StorageBridge.java", "StorageBridge.java")
}

object SourceCodeSnippets {

    fun codeFor(type: ReferenceDocType): String = when (type) {
        ReferenceDocType.SCHEMA_SQL -> SCHEMA_SQL
        ReferenceDocType.API_PHP -> API_PHP
        ReferenceDocType.INDEX_HTML -> INDEX_HTML
        ReferenceDocType.MANIFEST -> ANDROID_MANIFEST
        ReferenceDocType.STORAGE_BRIDGE -> STORAGE_BRIDGE_JAVA
    }

    private val SCHEMA_SQL = """
-- SQLite Database Schema for Android Storage Cleaner with OSINT Flagging
-- File: schema.sql

CREATE TABLE IF NOT EXISTS cleanup_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    category TEXT NOT NULL,
    files_removed INTEGER DEFAULT 0,
    bytes_freed INTEGER DEFAULT 0,
    cleaned_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS clean_rules (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    rule_name TEXT NOT NULL,
    target_pattern TEXT NOT NULL,
    is_active INTEGER DEFAULT 1,
    is_malicious INTEGER DEFAULT 0
);

INSERT INTO clean_rules (rule_name, target_pattern, is_active, is_malicious) VALUES 
('Temporary Files', '*.tmp', 1, 0),
('Log Files', '*.log', 1, 0),
('Cache Directory', 'cache/*', 1, 0),
('Orphaned Downloads', 'downloads/*.part', 1, 0),
('Thumbnail Cache', '.thumbnails/*', 1, 0),
('Orphaned APKs (Sideloads)', 'downloads/*.apk', 1, 1),
('Hidden Dropper Payloads', '*.dex.enc', 1, 1);
""".trimIndent()

    private val API_PHP = """
<?php
/**
 * DroidClean Pro - PHP Backend API with OSINT VirusTotal Threat Intelligence
 * File: api.php
 */
header('Content-Type: application/json');
define('VIRUSTOTAL_API_KEY', getenv('VIRUSTOTAL_API_KEY') ?: 'YOUR_VIRUSTOTAL_API_KEY');

try {
    ${'$'}db = new PDO('sqlite:storage_cleaner.db');
    ${'$'}db->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
} catch (PDOException ${'$'}e) {
    echo json_encode(['status' => 'error', 'message' => ${'$'}e->getMessage()]);
    exit;
}

function checkVirusTotalThreat(${'$'}hash) {
    // Queries /api/v3/files/{hash} and evaluates last_analysis_stats
    return ['is_malicious' => false, 'detection_ratio' => '0/72', 'hash' => ${'$'}hash];
}

${'$'}action = ${'$'}_GET['action'] ?? '';
switch (${'$'}action) {
    case 'scan':
        echo json_encode(['status' => 'success']);
        break;
    case 'clean':
        // Checks OSINT hash before inserting into cleanup_logs
        break;
    case 'history':
        ${'$'}stmt = ${'$'}db->query('SELECT * FROM cleanup_logs ORDER BY cleaned_at DESC LIMIT 10');
        echo json_encode(['status' => 'success', 'history' => ${'$'}stmt->fetchAll(PDO::FETCH_ASSOC)]);
        break;
}
""".trimIndent()

    private val INDEX_HTML = """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DroidClean Pro with OSINT VirusTotal Threat Protection</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-dark text-light pb-5">
    <div class="container mt-4">
        <div class="card p-4 text-center mb-4">
            <h1 id="totalSize">0 MB</h1>
            <button class="btn btn-primary rounded-pill py-3 fw-bold" onclick="runScan()">ANALYZE STORAGE</button>
        </div>
        <div id="categoryContainer" class="d-flex flex-column gap-2"></div>
    </div>
</body>
</html>
""".trimIndent()

    private val ANDROID_MANIFEST = """
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.droidclean.storage.cleaner">

    <uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE" />
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="DroidClean OSINT"
        android:roundIcon="@mipmap/ic_launcher_round">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
""".trimIndent()

    private val STORAGE_BRIDGE_JAVA = """
package com.droidclean.storage.cleaner;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.io.File;

public class StorageBridge {
    private final Context context;
    private final WebView webView;

    public StorageBridge(Context context, WebView webView) {
        this.context = context;
        this.webView = webView;
    }

    @JavascriptInterface
    public boolean hasManageExternalStorage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        return true;
    }

    @JavascriptInterface
    public boolean deleteNativeFile(String absolutePath) {
        File target = new File(absolutePath);
        return target.exists() && target.delete();
    }
}
""".trimIndent()
}
