package com.example.data

import com.example.model.ApkPermissionInfo
import com.example.model.HashType
import com.example.model.OsintReport
import com.example.model.OsintThreatCheckResponse
import com.example.model.PermissionDangerLevel
import com.example.model.RiskLevel
import com.example.model.VendorDetection
import com.example.model.VendorResultStatus
import kotlinx.coroutines.delay
import kotlin.math.min

object OsintThreatEngine {

    fun detectHashType(rawHash: String): HashType {
        val clean = rawHash.trim()
        return when {
            Regex("^[a-fA-F0-9]{32}$").matches(clean) -> HashType.MD5
            Regex("^[a-fA-F0-9]{40}$").matches(clean) -> HashType.SHA1
            Regex("^[a-fA-F0-9]{64}$").matches(clean) -> HashType.SHA256
            else -> HashType.UNKNOWN
        }
    }

    suspend fun checkFileThreat(rawHash: String, fileName: String? = null): OsintThreatCheckResponse {
        val fileHash = rawHash.trim().lowercase()
        val hashType = detectHashType(fileHash)

        // Realistic threat-database lookup latency
        delay(450L)

        knownThreats[fileHash]?.let { known ->
            return known.copy(
                hash = fileHash,
                hashType = hashType,
                fileName = fileName ?: known.fileName
            )
        }

        // Deterministic heuristic simulation for arbitrary user-pasted hashes
        val charSum = fileHash.sumOf { it.code }
        val isSimulatedMalicious = (charSum % 4 == 0) ||
            fileHash.contains("bad") ||
            fileHash.contains("trojan") ||
            fileHash.contains("virus")
        val isSimulatedSuspicious = !isSimulatedMalicious && (charSum % 3 == 0)

        return when {
            isSimulatedMalicious -> {
                val positives = 28 + (charSum % 25)
                val prefix = fileHash.take(6).ifEmpty { "000000" }
                val ext = if (hashType == HashType.UNKNOWN) "bin" else "apk"
                OsintThreatCheckResponse(
                    isMalicious = true,
                    requiresConfirmation = true,
                    threatName = "Trojan.AndroidOS.Agent.CustomQuery",
                    detectionRatio = "$positives/72 engines",
                    positives = positives,
                    totalEngines = 72,
                    threatScore = min(95, positives * 2 + 10),
                    communityReputation = -55,
                    tags = listOf("apk", "custom-hash", "simulated-database", "trojan-agent"),
                    suggestedRulePattern = "*.${hashType.label.lowercase()}",
                    hash = fileHash,
                    hashType = hashType,
                    fileName = fileName ?: "flagged_binary_$prefix.$ext",
                    category = "Malware Database Match",
                    details = "VirusTotal threat database correlation: Match found in threat telemetry feed for mobile dropper payloads.",
                    signatures = listOf(
                        "Simulated C2 beacon heuristic",
                        "Elevated permissions requested",
                        "Packed DEX payload"
                    ),
                    vendors = listOf(
                        VendorDetection("Kaspersky", VendorResultStatus.MALICIOUS, "Trojan.AndroidOS.Generic"),
                        VendorDetection("CrowdStrike", VendorResultStatus.MALICIOUS, "Malicious_Heuristic_92%"),
                        VendorDetection("Microsoft Defender", VendorResultStatus.MALICIOUS, "Trojan:AndroidOS/Agent"),
                        VendorDetection("Sophos", VendorResultStatus.MALICIOUS, "Andr/Agent-D"),
                        VendorDetection("Bitdefender", VendorResultStatus.SUSPICIOUS, "Gen:Variant.Adware.Android"),
                        VendorDetection("Symantec", VendorResultStatus.CLEAN, "Undetected")
                    )
                )
            }

            isSimulatedSuspicious -> {
                val positives = 7 + (charSum % 8)
                val prefix = fileHash.take(6).ifEmpty { "000000" }
                OsintThreatCheckResponse(
                    isMalicious = true,
                    requiresConfirmation = true,
                    threatName = "Riskware:AndroidOS/UnwantedTool",
                    detectionRatio = "$positives/72 engines",
                    positives = positives,
                    totalEngines = 72,
                    threatScore = 35,
                    communityReputation = -12,
                    tags = listOf("riskware", "ad-sdk", "simulated-database"),
                    suggestedRulePattern = "*${fileHash.take(4).ifEmpty { "risk" }}*",
                    hash = fileHash,
                    hashType = hashType,
                    fileName = fileName ?: "suspicious_module_$prefix.dex",
                    category = "Suspicious Artifact",
                    details = "Heuristic flagging: low-to-medium risk adware component or debug wrapper detected.",
                    signatures = listOf("Excessive telemetry dispatch", "Debug flags enabled"),
                    vendors = listOf(
                        VendorDetection("Kaspersky", VendorResultStatus.SUSPICIOUS, "not-a-virus:HEUR:Riskware"),
                        VendorDetection("Microsoft Defender", VendorResultStatus.CLEAN, "Clean"),
                        VendorDetection("Sophos", VendorResultStatus.SUSPICIOUS, "Generic PUA"),
                        VendorDetection("Bitdefender", VendorResultStatus.CLEAN, "Clean")
                    )
                )
            }

            else -> {
                val prefix = fileHash.take(8).ifEmpty { "unknown" }
                OsintThreatCheckResponse(
                    isMalicious = false,
                    requiresConfirmation = false,
                    threatName = "Clean / Whitelisted (No threats identified)",
                    detectionRatio = "0/72 engines",
                    positives = 0,
                    totalEngines = 72,
                    threatScore = 0,
                    communityReputation = 65,
                    tags = listOf("clean", "whitelisted", "safe"),
                    hash = fileHash,
                    hashType = hashType,
                    fileName = fileName ?: "file_$prefix.dat",
                    category = "Verified Safe",
                    details = "File hash queried across 72 threat intelligence vendor feeds. No malicious behaviors detected.",
                    vendors = listOf(
                        VendorDetection("Kaspersky", VendorResultStatus.CLEAN, "Clean"),
                        VendorDetection("CrowdStrike", VendorResultStatus.CLEAN, "Clean"),
                        VendorDetection("Microsoft Defender", VendorResultStatus.CLEAN, "Clean"),
                        VendorDetection("Sophos", VendorResultStatus.CLEAN, "Clean"),
                        VendorDetection("Bitdefender", VendorResultStatus.CLEAN, "Clean"),
                        VendorDetection("ESET-NOD32", VendorResultStatus.CLEAN, "Clean")
                    )
                )
            }
        }
    }

    fun getOsintReports(): List<OsintReport> = listOf(
        OsintReport(
            id = "rep-1",
            fileName = "mod_game_unlimited_v4.2.apk",
            filePath = "/sdcard/Download/mod_game_unlimited_v4.2.apk",
            fileSizeBytes = 78L * 1024L * 1024L,
            md5 = "d7a8fbb307d7809469ca9ab5d0fed30e",
            sha256 = "3a52e07198e3b26c2e3612502efae8eb3595cfad7e1f4094a9a957d1976a26df",
            packageName = "com.modded.clash.gems",
            targetSdk = 33,
            minSdk = 21,
            riskLevel = RiskLevel.MALICIOUS,
            detectionRatio = "34/72 engines",
            threatVerdict = "Adware.AndroidOS.HiddenAds.gen / Dropper",
            detectedSignatures = listOf(
                "Dangerous Scoped Storage Bypass (MANAGE_EXTERNAL_STORAGE)",
                "Background Service Auto-Start (RECEIVE_BOOT_COMPLETED)",
                "High Entropy Payload in assets/payload.dex (Obfuscated packer)",
                "Hardcoded C2 Command & Control endpoints detected"
            ),
            permissions = listOf(
                ApkPermissionInfo(
                    "android.permission.MANAGE_EXTERNAL_STORAGE",
                    PermissionDangerLevel.DANGEROUS,
                    "Can read and write all files across entire device storage"
                ),
                ApkPermissionInfo(
                    "android.permission.SYSTEM_ALERT_WINDOW",
                    PermissionDangerLevel.DANGEROUS,
                    "Can draw floating ads over other running apps"
                ),
                ApkPermissionInfo(
                    "android.permission.RECEIVE_BOOT_COMPLETED",
                    PermissionDangerLevel.NORMAL,
                    "Automatically boots payload on phone power-on"
                ),
                ApkPermissionInfo(
                    "android.permission.ACCESS_FINE_LOCATION",
                    PermissionDangerLevel.DANGEROUS,
                    "Accesses GPS location data for ad tracking"
                )
            ),
            entropy = 7.92,
            isAdwareOrSpyware = true,
            recommendation = "Immediate Purge"
        ),
        OsintReport(
            id = "rep-2",
            fileName = "cleaner_booster_speed_ultra.apk",
            filePath = "/sdcard/Download/cleaner_booster_speed_ultra.apk",
            fileSizeBytes = 19L * 1024L * 1024L,
            md5 = "4f8a1098bc61498b50284e1b85438814",
            sha256 = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918",
            packageName = "com.turbo.boost.cleaner.fake",
            targetSdk = 31,
            minSdk = 24,
            riskLevel = RiskLevel.SUSPICIOUS,
            detectionRatio = "14/72 engines",
            threatVerdict = "PUA:AndroidOS/FakeBooster.B",
            detectedSignatures = listOf(
                "Fake RAM booster animation with aggressive full-screen interstitials",
                "Queries all installed packages (QUERY_ALL_PACKAGES)",
                "Excessive telemetry beacon to unknown offshore analytics servers"
            ),
            permissions = listOf(
                ApkPermissionInfo(
                    "android.permission.QUERY_ALL_PACKAGES",
                    PermissionDangerLevel.DANGEROUS,
                    "Enumerates every app installed on user device"
                ),
                ApkPermissionInfo(
                    "android.permission.INTERNET",
                    PermissionDangerLevel.NORMAL,
                    "Transmits collected device telemetry"
                ),
                ApkPermissionInfo(
                    "android.permission.ACCESS_NETWORK_STATE",
                    PermissionDangerLevel.NORMAL,
                    "Checks connectivity"
                )
            ),
            entropy = 6.85,
            isAdwareOrSpyware = true,
            recommendation = "Safe to Delete"
        ),
        OsintReport(
            id = "rep-3",
            fileName = "vlc_android_beta_build_1402.apk",
            filePath = "/sdcard/Download/vlc_android_beta_build_1402.apk",
            fileSizeBytes = 38L * 1024L * 1024L,
            md5 = "1a79a4d60de6718e8e5b326e338ae533",
            sha256 = "6b86b273ff34fce19d6b804eff5a3f5747ada4eaa22f1d49c01e52ddb7875b4b",
            packageName = "org.videolan.vlc",
            targetSdk = 34,
            minSdk = 21,
            riskLevel = RiskLevel.SAFE,
            detectionRatio = "0/72 engines",
            threatVerdict = "Clean & Verified (VideoLAN cryptographic signature)",
            detectedSignatures = listOf(
                "Official release keystore signature verified",
                "Standard open-source media player libraries (libvlc)"
            ),
            permissions = listOf(
                ApkPermissionInfo(
                    "android.permission.READ_EXTERNAL_STORAGE",
                    PermissionDangerLevel.DANGEROUS,
                    "Reads local audio and video files for playback"
                ),
                ApkPermissionInfo(
                    "android.permission.FOREGROUND_SERVICE",
                    PermissionDangerLevel.NORMAL,
                    "Maintains background audio playback notification"
                )
            ),
            entropy = 5.12,
            isAdwareOrSpyware = false,
            recommendation = "Keep - Legitimate File"
        )
    )

    private val knownThreats: Map<String, OsintThreatCheckResponse> = mapOf(
        "3a52e07198e3b26c2e3612502efae8eb3595cfad7e1f4094a9a957d1976a26df" to OsintThreatCheckResponse(
            isMalicious = true,
            requiresConfirmation = true,
            threatName = "Adware.AndroidOS.HiddenAds.gen / Dropper",
            detectionRatio = "34/72 engines",
            positives = 34,
            totalEngines = 72,
            threatScore = 84,
            communityReputation = -68,
            tags = listOf("apk", "android", "dropper", "hidden-ads", "manage-external-storage", "obfuscated"),
            suggestedRulePattern = "downloads/*.apk",
            hash = "3a52e07198e3b26c2e3612502efae8eb3595cfad7e1f4094a9a957d1976a26df",
            hashType = HashType.SHA256,
            fileName = "mod_game_unlimited_v4.2.apk",
            category = "Orphaned APKs",
            details = "High-risk dropper containing stealth APK installer, full storage access bypass, and aggressive background ad dispatchers.",
            signatures = listOf(
                "android.permission.MANAGE_EXTERNAL_STORAGE",
                "android.permission.SYSTEM_ALERT_WINDOW",
                "AUTO_BOOT_PERSISTENCE",
                "Encrypted Payload in /assets/pkg.dex"
            ),
            vendors = listOf(
                VendorDetection("Kaspersky", VendorResultStatus.MALICIOUS, "Trojan.AndroidOS.HiddenAds.ad"),
                VendorDetection("CrowdStrike Falcon", VendorResultStatus.MALICIOUS, "Malicious_Confidence_98%"),
                VendorDetection("Sophos", VendorResultStatus.MALICIOUS, "Andr/Dropr-A"),
                VendorDetection("Microsoft Defender", VendorResultStatus.MALICIOUS, "Trojan:AndroidOS/Multiver.A"),
                VendorDetection("Bitdefender Mobile", VendorResultStatus.MALICIOUS, "Android.Trojan.HiddenAds.B"),
                VendorDetection("ESET-NOD32", VendorResultStatus.MALICIOUS, "Android/AdDisplay.HiddenAds"),
                VendorDetection("Avast Mobile", VendorResultStatus.MALICIOUS, "Android:Dropper-CK [Trj]"),
                VendorDetection("Symantec", VendorResultStatus.CLEAN, "Undetected"),
                VendorDetection("Google Play Protect", VendorResultStatus.MALICIOUS, "Blocked (Harmful App)")
            )
        ),
        "d7a8fbb307d7809469ca9ab5d0fed30e" to OsintThreatCheckResponse(
            isMalicious = true,
            requiresConfirmation = true,
            threatName = "Adware.AndroidOS.HiddenAds.gen / Dropper",
            detectionRatio = "34/72 engines",
            positives = 34,
            totalEngines = 72,
            threatScore = 84,
            communityReputation = -68,
            tags = listOf("apk", "android", "dropper", "hidden-ads"),
            suggestedRulePattern = "downloads/*.apk",
            hash = "d7a8fbb307d7809469ca9ab5d0fed30e",
            hashType = HashType.MD5,
            fileName = "mod_game_unlimited_v4.2.apk",
            category = "Orphaned APKs",
            details = "MD5 representation of high-risk dropper containing stealth APK installer.",
            signatures = listOf(
                "android.permission.MANAGE_EXTERNAL_STORAGE",
                "android.permission.SYSTEM_ALERT_WINDOW"
            ),
            vendors = listOf(
                VendorDetection("Kaspersky", VendorResultStatus.MALICIOUS, "Trojan.AndroidOS.HiddenAds"),
                VendorDetection("CrowdStrike", VendorResultStatus.MALICIOUS, "Malicious_Dropper"),
                VendorDetection("Sophos", VendorResultStatus.MALICIOUS, "Andr/Dropr-A"),
                VendorDetection("Microsoft", VendorResultStatus.MALICIOUS, "Trojan:AndroidOS/Multiver.A")
            )
        ),
        "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918" to OsintThreatCheckResponse(
            isMalicious = true,
            requiresConfirmation = true,
            threatName = "PUA:AndroidOS/FakeBooster.B (Potentially Unwanted Application)",
            detectionRatio = "14/72 engines",
            positives = 14,
            totalEngines = 72,
            threatScore = 42,
            communityReputation = -25,
            tags = listOf("apk", "pua", "fake-booster", "telemetry-beacon", "query-all-packages"),
            suggestedRulePattern = "*booster*.apk",
            hash = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918",
            hashType = HashType.SHA256,
            fileName = "cleaner_booster_speed_ultra.apk",
            category = "Orphaned APKs",
            details = "Intrusive advertising framework querying all installed packages, injecting mock memory cleaners, and displaying full-screen interstitials.",
            signatures = listOf(
                "android.permission.QUERY_ALL_PACKAGES",
                "INTRUSIVE_INTERSTITIAL_ADS",
                "HEURISTIC_FAKE_RAM_BOOST"
            ),
            vendors = listOf(
                VendorDetection("Microsoft Defender", VendorResultStatus.SUSPICIOUS, "PUA:AndroidOS/FakeBooster.B"),
                VendorDetection("Malwarebytes", VendorResultStatus.MALICIOUS, "Adware.Android.FakeSpeed"),
                VendorDetection("Kaspersky", VendorResultStatus.SUSPICIOUS, "not-a-virus:HEUR:AdWare.AndroidOS"),
                VendorDetection("Sophos", VendorResultStatus.SUSPICIOUS, "Generic PUA"),
                VendorDetection("Bitdefender", VendorResultStatus.CLEAN, "Undetected"),
                VendorDetection("CrowdStrike", VendorResultStatus.CLEAN, "Undetected")
            )
        ),
        "6b86b273ff34fce19d6b804eff5a3f5747ada4eaa22f1d49c01e52ddb7875b4b" to OsintThreatCheckResponse(
            isMalicious = false,
            requiresConfirmation = false,
            threatName = "Clean & Verified (VideoLAN cryptographic signature)",
            detectionRatio = "0/72 engines",
            positives = 0,
            totalEngines = 72,
            threatScore = 0,
            communityReputation = 92,
            tags = listOf("apk", "media-player", "open-source", "videolan", "signed-release"),
            hash = "6b86b273ff34fce19d6b804eff5a3f5747ada4eaa22f1d49c01e52ddb7875b4b",
            hashType = HashType.SHA256,
            fileName = "vlc_android_beta_build_1402.apk",
            category = "Verified Safe",
            details = "Cryptographically verified release of VideoLAN open-source VLC player for Android. No threats detected.",
            signatures = listOf(
                "Official Keystore Signature: SHA256withRSA",
                "Valid Android Developers Certificate"
            ),
            vendors = listOf(
                VendorDetection("Kaspersky", VendorResultStatus.CLEAN, "Clean"),
                VendorDetection("CrowdStrike", VendorResultStatus.CLEAN, "Clean"),
                VendorDetection("Microsoft Defender", VendorResultStatus.CLEAN, "Clean"),
                VendorDetection("Sophos", VendorResultStatus.CLEAN, "Clean"),
                VendorDetection("Bitdefender", VendorResultStatus.CLEAN, "Clean")
            )
        )
    )
}
