package com.example.model

enum class RiskLevel {
    SAFE,
    LOW,
    SUSPICIOUS,
    MALICIOUS
}

enum class HashType(val label: String) {
    MD5("MD5"),
    SHA1("SHA-1"),
    SHA256("SHA-256"),
    UNKNOWN("Custom String")
}

enum class VendorResultStatus {
    CLEAN,
    MALICIOUS,
    SUSPICIOUS,
    UNDETECTED
}

enum class PermissionDangerLevel {
    NORMAL,
    DANGEROUS,
    SIGNATURE_OR_SYSTEM
}

enum class ScanStatus {
    IDLE,
    SCANNING,
    SUCCESS,
    ERROR
}

data class JunkFile(
    val id: String,
    val name: String,
    val path: String,
    val category: String,
    val sizeBytes: Long,
    val ext: String,
    val hashMd5: String,
    val hashSha256: String,
    val riskLevel: RiskLevel,
    val threatDetails: String? = null,
    val permissions: List<String> = emptyList(),
    val packageName: String? = null,
    val timestamp: String
)

data class CategorySummary(
    val name: String,
    val count: Int,
    val sizeBytes: Long,
    val description: String,
    val iconKey: String,
    val files: List<JunkFile>,
    val isCleaned: Boolean = false
)

data class ScanResult(
    val status: ScanStatus,
    val totalFiles: Int,
    val totalBytes: Long,
    val categories: Map<String, CategorySummary>,
    val scanTimestamp: Long
)

data class VendorDetection(
    val vendor: String,
    val result: VendorResultStatus,
    val signature: String
)

data class OsintThreatCheckResponse(
    val isMalicious: Boolean,
    val requiresConfirmation: Boolean,
    val threatName: String,
    val detectionRatio: String,
    val positives: Int,
    val totalEngines: Int,
    val hash: String,
    val hashType: HashType,
    val fileName: String,
    val category: String,
    val details: String,
    val signatures: List<String> = emptyList(),
    val threatScore: Int = 0,
    val communityReputation: Int = 0,
    val tags: List<String> = emptyList(),
    val suggestedRulePattern: String? = null,
    val vendors: List<VendorDetection> = emptyList()
)

data class ApkPermissionInfo(
    val name: String,
    val dangerLevel: PermissionDangerLevel,
    val description: String
)

data class OsintReport(
    val id: String,
    val fileName: String,
    val filePath: String,
    val fileSizeBytes: Long,
    val md5: String,
    val sha256: String,
    val packageName: String,
    val targetSdk: Int,
    val minSdk: Int,
    val riskLevel: RiskLevel,
    val detectionRatio: String,
    val threatVerdict: String,
    val detectedSignatures: List<String>,
    val permissions: List<ApkPermissionInfo>,
    val entropy: Double,
    val isAdwareOrSpyware: Boolean,
    val recommendation: String
)

sealed class CleanCategoryResult {
    data class Success(
        val category: String,
        val bytesFreed: Long,
        val filesRemoved: Int,
        val message: String
    ) : CleanCategoryResult()

    data class ThreatWarning(
        val category: String,
        val threatInfo: OsintThreatCheckResponse,
        val message: String,
        val fileId: String? = null
    ) : CleanCategoryResult()
}

data class SqlExecutionResult(
    val success: Boolean,
    val columns: List<String> = emptyList(),
    val rows: List<Map<String, String>> = emptyList(),
    val message: String? = null,
    val rowCount: Int = 0
)

data class ApiCallTrace(
    val method: String,
    val endpoint: String,
    val payload: String? = null,
    val response: String
)
