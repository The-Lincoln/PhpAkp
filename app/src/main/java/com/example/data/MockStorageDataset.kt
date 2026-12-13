package com.example.data

import com.example.data.local.CleanRuleEntity
import com.example.data.local.CleanupLogEntity
import com.example.model.JunkFile
import com.example.model.RiskLevel

object MockStorageDataset {

    const val MB = 1024L * 1024L

    val defaultRules: List<CleanRuleEntity> = listOf(
        CleanRuleEntity(
            ruleName = "Temporary Files",
            targetPattern = "*.tmp",
            isActive = 1,
            isMalicious = 0,
            description = "Intermediate application state and cache artifacts"
        ),
        CleanRuleEntity(
            ruleName = "Log Files",
            targetPattern = "*.log",
            isActive = 1,
            isMalicious = 0,
            description = "Crash dumps, debugging logs and telemetry caches"
        ),
        CleanRuleEntity(
            ruleName = "Cache Directory",
            targetPattern = "cache/*",
            isActive = 1,
            isMalicious = 0,
            description = "Webview disk cache, image Glide/Picasso buffers"
        ),
        CleanRuleEntity(
            ruleName = "Orphaned Downloads",
            targetPattern = "downloads/*.part",
            isActive = 1,
            isMalicious = 0,
            description = "Interrupted HTTP downloads and incomplete buffers"
        ),
        CleanRuleEntity(
            ruleName = "Thumbnail Cache",
            targetPattern = ".thumbnails/*",
            isActive = 1,
            isMalicious = 0,
            description = "MediaStore generated preview thumbnails"
        ),
        CleanRuleEntity(
            ruleName = "Orphaned APKs & Sideloads",
            targetPattern = "downloads/*.apk",
            isActive = 1,
            isMalicious = 1,
            description = "Installer packages scanned with VirusTotal OSINT intelligence"
        ),
        CleanRuleEntity(
            ruleName = "Hidden Dropper Payloads",
            targetPattern = "*.dex.enc",
            isActive = 1,
            isMalicious = 1,
            description = "Obfuscated secondary payloads flagged as malicious"
        ),
        CleanRuleEntity(
            ruleName = "SQLite Journals",
            targetPattern = "*-journal",
            isActive = 1,
            isMalicious = 0,
            description = "Rollback journals from closed database transactions"
        )
    )

    val initialLogs: List<CleanupLogEntity> = listOf(
        CleanupLogEntity(
            category = "App Cache",
            filesRemoved = 42,
            bytesFreed = 245L * MB,
            cleanedAt = "2026-09-24 16:42:10"
        ),
        CleanupLogEntity(
            category = "Thumbnail Cache",
            filesRemoved = 184,
            bytesFreed = 382L * MB,
            cleanedAt = "2026-09-24 16:42:15"
        ),
        CleanupLogEntity(
            category = "System Temp Files",
            filesRemoved = 68,
            bytesFreed = 112L * MB,
            cleanedAt = "2026-09-23 09:15:32"
        )
    )

    data class CategoryMeta(
        val description: String,
        val iconKey: String
    )

    val categoryMetadata: Map<String, CategoryMeta> = mapOf(
        "App Cache" to CategoryMeta("Temporary webview, image and data buffers from installed apps", "layers"),
        "System Temp Files" to CategoryMeta("OS crash logs, tombstone dumps, dalvik profiling caches", "cpu"),
        "Orphaned APKs" to CategoryMeta("Stale installer packages with OSINT security audit", "package"),
        "Thumbnail Cache" to CategoryMeta("High-res image gallery and video preview cache files", "image"),
        "Orphaned Downloads" to CategoryMeta("Unfinished file transfers, .part and .crdownload chunks", "download")
    )

    fun createDefaultJunkFiles(): MutableMap<String, MutableList<JunkFile>> = linkedMapOf(
        "App Cache" to mutableListOf(
            JunkFile(
                id = "ac-1",
                name = "f_001928.tmp",
                path = "/data/user/0/com.android.chrome/cache/f_001928.tmp",
                category = "App Cache",
                sizeBytes = 48L * MB,
                ext = "tmp",
                hashMd5 = "c4ca4238a0b923820dcc509a6f75849b",
                hashSha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-25 08:14"
            ),
            JunkFile(
                id = "ac-2",
                name = "glide_cache_7b319.data",
                path = "/data/user/0/com.instagram.android/cache/image_manager_disk_cache/glide_cache_7b319.data",
                category = "App Cache",
                sizeBytes = 92L * MB,
                ext = "data",
                hashMd5 = "9b73463316694829352e800d9f4e4e9a",
                hashSha256 = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-25 09:30"
            ),
            JunkFile(
                id = "ac-3",
                name = "track_stream_chunk_088.tmp",
                path = "/data/user/0/com.spotify.music/cache/storage/track_stream_chunk_088.tmp",
                category = "App Cache",
                sizeBytes = 64L * MB,
                ext = "tmp",
                hashMd5 = "d41d8cd98f00b204e9800998ecf8427e",
                hashSha256 = "60303ae22b998861bce3b28f33eec1be758a213c86c93c076dbe9f508c36e82c",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-25 07:11"
            ),
            JunkFile(
                id = "ac-4",
                name = "webview_gpu_cache.bin",
                path = "/data/user/0/com.google.android.youtube/cache/webview_gpu_cache.bin",
                category = "App Cache",
                sizeBytes = 35L * MB,
                ext = "bin",
                hashMd5 = "68b329da9893e34099c7d8ad5cb9c940",
                hashSha256 = "fd5cb0d7208ff5793081e77cb7b74ba7cb9ba6f1b3c99e90098df24b17df8020",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-24 22:50"
            )
        ),
        "System Temp Files" to mutableListOf(
            JunkFile(
                id = "st-1",
                name = "tombstone_04.log",
                path = "/data/tombstones/tombstone_04.log",
                category = "System Temp Files",
                sizeBytes = 18L * MB,
                ext = "log",
                hashMd5 = "fcea920f7412b5da7be0cf42b8c93759",
                hashSha256 = "2c26b46b68ffc68ff99b453c1d30413413422d706483bfa0f98a5e886266e7ae",
                riskLevel = RiskLevel.LOW,
                threatDetails = "Kernel crash stack trace artifact",
                timestamp = "2026-09-24 14:02"
            ),
            JunkFile(
                id = "st-2",
                name = "dexopt_profiling.dump",
                path = "/data/dalvik-cache/profiles/dexopt_profiling.dump",
                category = "System Temp Files",
                sizeBytes = 44L * MB,
                ext = "dump",
                hashMd5 = "70a01235123951abcca6284618210abc",
                hashSha256 = "fcde2b2edba56bf408601fb721fe9b5c338d10ee429ea04fae5511b68fbf8fb9",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-25 04:19"
            ),
            JunkFile(
                id = "st-3",
                name = "battery_stats_history.bin",
                path = "/data/system/batterystats-checkin.bin.tmp",
                category = "System Temp Files",
                sizeBytes = 26L * MB,
                ext = "tmp",
                hashMd5 = "8b1a9953c4611296a827abf8c47804d7",
                hashSha256 = "4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-25 01:05"
            ),
            JunkFile(
                id = "st-4",
                name = "dropbox_telemetry_20260925.log",
                path = "/data/system/dropbox/event_log_entry.log",
                category = "System Temp Files",
                sizeBytes = 32L * MB,
                ext = "log",
                hashMd5 = "c9f0f895fb98ab9159f51fd0297e236d",
                hashSha256 = "ef2d127de37b942baad06145e54b0c619a1f22327b2ebbcfbec78f5564afe39d",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-25 05:40"
            )
        ),
        "Orphaned APKs" to mutableListOf(
            JunkFile(
                id = "apk-1",
                name = "mod_game_unlimited_v4.2.apk",
                path = "/sdcard/Download/mod_game_unlimited_v4.2.apk",
                category = "Orphaned APKs",
                sizeBytes = 78L * MB,
                ext = "apk",
                packageName = "com.modded.clash.gems",
                hashMd5 = "d7a8fbb307d7809469ca9ab5d0fed30e",
                hashSha256 = "3a52e07198e3b26c2e3612502efae8eb3595cfad7e1f4094a9a957d1976a26df",
                riskLevel = RiskLevel.MALICIOUS,
                threatDetails = "OSINT Threat Intel: Detected by 34/72 anti-virus scanners (Adware/Dropper.Android)",
                permissions = listOf(
                    "android.permission.MANAGE_EXTERNAL_STORAGE",
                    "android.permission.SYSTEM_ALERT_WINDOW",
                    "android.permission.RECEIVE_BOOT_COMPLETED"
                ),
                timestamp = "2026-09-22 18:30"
            ),
            JunkFile(
                id = "apk-2",
                name = "vlc_android_beta_build_1402.apk",
                path = "/sdcard/Download/vlc_android_beta_build_1402.apk",
                category = "Orphaned APKs",
                sizeBytes = 38L * MB,
                ext = "apk",
                packageName = "org.videolan.vlc",
                hashMd5 = "1a79a4d60de6718e8e5b326e338ae533",
                hashSha256 = "6b86b273ff34fce19d6b804eff5a3f5747ada4eaa22f1d49c01e52ddb7875b4b",
                riskLevel = RiskLevel.SAFE,
                threatDetails = "Clean signature verified by VideoLAN Org (0/72 Detections)",
                permissions = listOf(
                    "android.permission.READ_EXTERNAL_STORAGE",
                    "android.permission.FOREGROUND_SERVICE"
                ),
                timestamp = "2026-09-20 11:15"
            ),
            JunkFile(
                id = "apk-3",
                name = "cleaner_booster_speed_ultra.apk",
                path = "/sdcard/Download/cleaner_booster_speed_ultra.apk",
                category = "Orphaned APKs",
                sizeBytes = 19L * MB,
                ext = "apk",
                packageName = "com.turbo.boost.cleaner.fake",
                hashMd5 = "4f8a1098bc61498b50284e1b85438814",
                hashSha256 = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918",
                riskLevel = RiskLevel.SUSPICIOUS,
                threatDetails = "OSINT Flag: Aggressive full-screen adware payload and unwanted data collection",
                permissions = listOf(
                    "android.permission.INTERNET",
                    "android.permission.ACCESS_FINE_LOCATION",
                    "android.permission.QUERY_ALL_PACKAGES"
                ),
                timestamp = "2026-09-23 20:04"
            )
        ),
        "Thumbnail Cache" to mutableListOf(
            JunkFile(
                id = "tc-1",
                name = ".thumbdata4--1967290299",
                path = "/sdcard/DCIM/.thumbnails/.thumbdata4--1967290299",
                category = "Thumbnail Cache",
                sizeBytes = 210L * MB,
                ext = "thumbdata4",
                hashMd5 = "9e3669d19b675bd57058fd4664205d2a",
                hashSha256 = "11a681329606d96700f1469e3e782d275218d61741ca6c93be7839ad7de056fe",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-25 10:00"
            ),
            JunkFile(
                id = "tc-2",
                name = "gallery_preview_cache.blob",
                path = "/sdcard/Android/data/com.sec.android.gallery3d/cache/gallery_preview_cache.blob",
                category = "Thumbnail Cache",
                sizeBytes = 135L * MB,
                ext = "blob",
                hashMd5 = "52c7104b46294e77741ef0ab062e7f8e",
                hashSha256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-24 19:12"
            ),
            JunkFile(
                id = "tc-3",
                name = "video_keyframes.index",
                path = "/sdcard/DCIM/.thumbnails/video_keyframes.index",
                category = "Thumbnail Cache",
                sizeBytes = 55L * MB,
                ext = "index",
                hashMd5 = "099ebea48ea9666a7da21770b83d9251",
                hashSha256 = "b45cffe084dd3d20d928bee85e7b0f21422736b4e7492c696e95c1c05d7f1d43",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-25 02:44"
            )
        ),
        "Orphaned Downloads" to mutableListOf(
            JunkFile(
                id = "od-1",
                name = "ubuntu_touch_port.iso.part",
                path = "/sdcard/Download/ubuntu_touch_port.iso.part",
                category = "Orphaned Downloads",
                sizeBytes = 145L * MB,
                ext = "part",
                hashMd5 = "3593b4ffae2066fa286bb9f0d0e65306",
                hashSha256 = "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-21 15:20"
            ),
            JunkFile(
                id = "od-2",
                name = "podcast_episode_412.mp3.crdownload",
                path = "/sdcard/Download/podcast_episode_412.mp3.crdownload",
                category = "Orphaned Downloads",
                sizeBytes = 42L * MB,
                ext = "crdownload",
                hashMd5 = "e1671797c52e15f763380b45e841ec32",
                hashSha256 = "4f53cda18c2baa0c0354bb5f9a3ecbe5ed12ab4d8e11ba873c2f11161202b945",
                riskLevel = RiskLevel.SAFE,
                timestamp = "2026-09-23 12:00"
            )
        )
    )
}
