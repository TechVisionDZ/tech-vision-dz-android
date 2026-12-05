package com.techvisiondz.app.core.update

import java.security.MessageDigest
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure decision rules extracted from the Android-specific APK verifier. These
 * run on the JVM and cover the metadata/signature gates that must reject an APK
 * before the system installer is ever involved.
 */
class UpdateApkVerifierRulesTest {

    private fun release(
        versionCode: Int = 30,
        versionName: String = "1.3.0",
    ) = UpdateRelease(
        versionCode = versionCode,
        versionName = versionName,
        title = "TECH VISION DZ $versionName",
        releaseNotes = null,
        releaseDate = null,
        apkUrl = "https://github.com/o/r/releases/download/v1.3.0/app-release.apk",
        apkSha256 = "a".repeat(64),
        minimumVersionCode = 6,
        mandatory = false,
        releaseId = 1L,
        releaseTag = "v1.3.0",
        source = UpdateSource.GITHUB_API,
        fetchedAt = Instant.EPOCH,
    )

    @Test
    fun `matching package code and name is accepted`() {
        assertEquals(
            MetadataStatus.Ok,
            evaluateMetadata(
                apkPackageName = EXPECTED_UPDATE_PACKAGE_ID,
                apkVersionCode = 30,
                apkVersionName = "1.3.0",
                expected = release(),
                installedVersionCode = 25,
            ),
        )
    }

    @Test
    fun `missing metadata is rejected`() {
        assertEquals(
            MetadataStatus.Missing,
            evaluateMetadata(null, 30, "1.3.0", release(), 25),
        )
        assertEquals(
            MetadataStatus.Missing,
            evaluateMetadata(EXPECTED_UPDATE_PACKAGE_ID, null, "1.3.0", release(), 25),
        )
    }

    @Test
    fun `wrong package is rejected`() {
        assertEquals(
            MetadataStatus.WrongPackage,
            evaluateMetadata("com.example.evil", 30, "1.3.0", release(), 25),
        )
    }

    @Test
    fun `version must equal the manifest and be strictly newer than installed`() {
        assertEquals(
            MetadataStatus.WrongVersion,
            evaluateMetadata(EXPECTED_UPDATE_PACKAGE_ID, 31, "1.3.0", release(), 25),
        )
        assertEquals(
            MetadataStatus.NotNewer,
            evaluateMetadata(EXPECTED_UPDATE_PACKAGE_ID, 30, "1.3.0", release(), 30),
        )
    }

    @Test
    fun `non-blank version name must match the manifest`() {
        assertEquals(
            MetadataStatus.VersionNameMismatch,
            evaluateMetadata(EXPECTED_UPDATE_PACKAGE_ID, 30, "1.3.1", release(), 25),
        )
        assertEquals(
            MetadataStatus.Ok,
            evaluateMetadata(EXPECTED_UPDATE_PACKAGE_ID, 30, null, release(), 25),
        )
    }

    @Test
    fun `signature comparison requires a shared signer certificate`() {
        val first = byteArrayOf(1, 2, 3)
        val second = byteArrayOf(4, 5, 6)
        assertEquals(
            SignatureCompare.Match,
            compareSignatures(listOf(first), listOf(second, first)),
        )
        assertEquals(
            SignatureCompare.Mismatch,
            compareSignatures(listOf(first), listOf(second)),
        )
        assertEquals(
            SignatureCompare.Unverifiable,
            compareSignatures(emptyList(), listOf(first)),
        )
        assertEquals(
            SignatureCompare.Unverifiable,
            compareSignatures(listOf(first), emptyList()),
        )
    }

    @Test
    fun `pinned certificate digest is matched against the DER bytes`() {
        val certificate = byteArrayOf(0x30, 0x82.toByte(), 0x01, 0x02, 0x7f)
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(certificate)
            .joinToString("") { "%02x".format(it) }

        assertTrue(containsCertificate(listOf(certificate), digest))
        assertTrue(containsCertificate(listOf(certificate), digest.uppercase()))
        assertFalse(containsCertificate(listOf(certificate), "b".repeat(64)))
        assertFalse(containsCertificate(listOf(certificate), ""))
        assertFalse(containsCertificate(emptyList(), digest))
    }
}
