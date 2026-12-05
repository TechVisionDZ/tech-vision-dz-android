package com.techvisiondz.app.core.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import com.android.apksig.ApkVerifier
import com.techvisiondz.app.BuildConfig
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Result of verifying a staged APK. Every non-[Success] outcome aborts the
 * update — the updater never hands a suspect APK to the system installer.
 */
sealed interface ApkVerificationResult {
    data object Success : ApkVerificationResult
    data object InvalidApk : ApkVerificationResult
    data object HashMismatch : ApkVerificationResult
    data object WrongPackage : ApkVerificationResult
    data object WrongVersion : ApkVerificationResult
    data object VersionNameMismatch : ApkVerificationResult
    data object NotNewer : ApkVerificationResult
    data object SignatureMismatch : ApkVerificationResult
    data object SignatureUnverifiable : ApkVerificationResult

    /** The APK is not signed by the pinned production release certificate. */
    data object UntrustedSigner : ApkVerificationResult
}

interface UpdateApkVerifier {
    /** Verifies [apk] against [expected]. */
    suspend fun verify(apk: File, expected: UpdateRelease): ApkVerificationResult
}

/**
 * Verifies a staged APK:
 *  1. SHA-256 equals the manifest hash;
 *  2. package id is the app's, versionCode equals the manifest and is
 *     strictly newer than the installed version (downgrade prevention);
 *  3. the APK signing block cryptographically verifies via `apksig`;
 *  4. signers match the installed app's signers, and (in release builds) the
 *     pinned production certificate digest.
 *
 * `PackageManager.getPackageArchiveInfo` is deliberately not used for signers:
 * on some API levels/ROMs it reports no signers for a valid v2/v3-only APK.
 * The private signing key is never accessible through any of these APIs.
 */
class AndroidUpdateApkVerifier(
    context: Context,
    private val installedVersionCode: Int = BuildConfig.VERSION_CODE,
    private val expectedSignerSha256: String? =
        if (BuildConfig.DEBUG) null else BuildConfig.RELEASE_CERT_SHA256,
) : UpdateApkVerifier {

    private val packageManager: PackageManager = context.packageManager
    private val expectedPackageId: String = context.packageName

    override suspend fun verify(apk: File, expected: UpdateRelease): ApkVerificationResult =
        withContext(Dispatchers.IO) {
            val actualSha = runCatching { UpdateSha256.of(apk) }.getOrNull()
                ?: return@withContext ApkVerificationResult.InvalidApk
            if (!UpdateSha256.matches(actualSha, expected.apkSha256)) {
                return@withContext ApkVerificationResult.HashMismatch
            }

            val archive = readArchiveMetadata(apk)
                ?: return@withContext ApkVerificationResult.InvalidApk

            when (evaluateMetadata(
                apkPackageName = archive.packageName,
                apkVersionCode = archive.versionCode,
                apkVersionName = archive.versionName,
                expected = expected,
                installedVersionCode = installedVersionCode,
            )) {
                MetadataStatus.Ok -> Unit
                MetadataStatus.Missing -> return@withContext ApkVerificationResult.InvalidApk
                MetadataStatus.WrongPackage -> return@withContext ApkVerificationResult.WrongPackage
                MetadataStatus.WrongVersion -> return@withContext ApkVerificationResult.WrongVersion
                MetadataStatus.VersionNameMismatch ->
                    return@withContext ApkVerificationResult.VersionNameMismatch
                MetadataStatus.NotNewer -> return@withContext ApkVerificationResult.NotNewer
            }

            when (val apkSigners = apkSigningBlockCertificates(apk)) {
                is ApkSigners.Verified -> {
                    if (expectedSignerSha256 != null &&
                        !containsCertificate(apkSigners.certificates, expectedSignerSha256)
                    ) {
                        return@withContext ApkVerificationResult.UntrustedSigner
                    }
                    when (compareSignatures(readInstalledSigners(), apkSigners.certificates)) {
                        SignatureCompare.Match -> ApkVerificationResult.Success
                        SignatureCompare.Mismatch -> ApkVerificationResult.SignatureMismatch
                        SignatureCompare.Unverifiable ->
                            ApkVerificationResult.SignatureUnverifiable
                    }
                }
                ApkSigners.Unverifiable -> ApkVerificationResult.SignatureUnverifiable
            }
        }

    private data class ArchiveMetadata(
        val packageName: String?,
        val versionCode: Int?,
        val versionName: String?,
    )

    private fun readArchiveMetadata(apk: File): ArchiveMetadata? {
        val info: PackageInfo? = packageManager.getPackageArchiveInfo(apk.absolutePath, 0)
        return info?.let {
            ArchiveMetadata(
                packageName = it.packageName,
                versionCode = it.versionCode(),
                versionName = it.versionName,
            )
        }
    }

    private fun readInstalledSigners(): List<ByteArray> {
        val info: PackageInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageManager.getPackageInfo(expectedPackageId, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(expectedPackageId, PackageManager.GET_SIGNATURES)
        }
        return info?.let { signersOf(it) }.orEmpty()
    }

    @Suppress("DEPRECATION")
    private fun PackageInfo.versionCode(): Int? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) longVersionCode.toInt() else versionCode

    @Suppress("DEPRECATION")
    private fun signersOf(info: PackageInfo): List<ByteArray> {
        val signers: Array<Signature>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners
        } else {
            info.signatures
        }
        return signers.orEmpty().map { it.toByteArray() }
    }
}

/** Outcome of extracting the staged APK's signing certificates via `apksig`. */
internal sealed interface ApkSigners {
    data class Verified(val certificates: List<ByteArray>) : ApkSigners
    data object Unverifiable : ApkSigners
}

/**
 * Cryptographically verifies the APK's Signature Scheme (v1/v2/v3) with
 * `apksig` — the same verification `apksigner verify` performs and the system
 * installer will perform again — and returns the DER-encoded signer
 * certificates on success.
 */
internal fun apkSigningBlockCertificates(apk: File): ApkSigners {
    val result = try {
        ApkVerifier.Builder(apk).build().verify()
    } catch (e: Exception) {
        return ApkSigners.Unverifiable
    }
    if (!result.isVerified) return ApkSigners.Unverifiable

    val certificates = ArrayList<ByteArray>(result.signerCertificates.size)
    for (certificate in result.signerCertificates) {
        val encoded = runCatching { certificate.encoded }.getOrNull()
            ?: return ApkSigners.Unverifiable
        certificates.add(encoded)
    }
    if (certificates.isEmpty()) return ApkSigners.Unverifiable
    return ApkSigners.Verified(certificates)
}

/** Decision rules for manifest-vs-APK metadata. */
internal enum class MetadataStatus {
    Ok,
    Missing,
    WrongPackage,
    WrongVersion,
    VersionNameMismatch,
    NotNewer,
}

/** The application id must never change; this is enforced, not assumed. */
internal const val EXPECTED_UPDATE_PACKAGE_ID = "com.techvisiondz.app"

internal fun evaluateMetadata(
    apkPackageName: String?,
    apkVersionCode: Int?,
    apkVersionName: String?,
    expected: UpdateRelease,
    installedVersionCode: Int,
): MetadataStatus {
    if (apkPackageName == null || apkVersionCode == null) return MetadataStatus.Missing
    if (apkPackageName != EXPECTED_UPDATE_PACKAGE_ID) return MetadataStatus.WrongPackage
    if (apkVersionCode != expected.versionCode) return MetadataStatus.WrongVersion
    if (apkVersionCode <= installedVersionCode) return MetadataStatus.NotNewer
    if (!apkVersionName.isNullOrBlank() && expected.versionName.isNotBlank() &&
        apkVersionName != expected.versionName
    ) {
        return MetadataStatus.VersionNameMismatch
    }
    return MetadataStatus.Ok
}

/** Public certificate-identity comparison result. */
internal enum class SignatureCompare { Match, Mismatch, Unverifiable }

/**
 * Compares public signing-certificate byte arrays. Match means any installed
 * signer equals any APK signer; empty sets are unverifiable, never a match.
 */
internal fun compareSignatures(installed: List<ByteArray>, apk: List<ByteArray>): SignatureCompare {
    if (installed.isEmpty() || apk.isEmpty()) return SignatureCompare.Unverifiable
    val apkKeys = apk.map { it.toList() }.toSet()
    return if (installed.any { it.toList() in apkKeys }) {
        SignatureCompare.Match
    } else {
        SignatureCompare.Mismatch
    }
}

/** True when any certificate's SHA-256 digest equals [expectedSha256]. */
internal fun containsCertificate(
    certificates: List<ByteArray>,
    expectedSha256: String,
): Boolean {
    if (expectedSha256.isBlank()) return false
    val digest = MessageDigest.getInstance("SHA-256")
    return certificates.any { certificate ->
        val hex = digest.digest(certificate).joinToString("") { "%02x".format(it) }
        digest.reset()
        hex.equals(expectedSha256, ignoreCase = true)
    }
}
