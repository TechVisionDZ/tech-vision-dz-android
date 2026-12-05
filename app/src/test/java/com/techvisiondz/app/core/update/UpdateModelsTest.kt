package com.techvisiondz.app.core.update

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure policy, URL and hashing rules of the updater. */
class UpdateModelsTest {

    private fun release(
        versionCode: Int = 30,
        minimumVersionCode: Int = 0,
        mandatory: Boolean = false,
    ) = UpdateRelease(
        versionCode = versionCode,
        versionName = "1.3.0",
        title = "TECH VISION DZ 1.3.0",
        releaseNotes = null,
        releaseDate = null,
        apkUrl = "https://github.com/o/r/releases/download/v1.3.0/app-release.apk",
        apkSha256 = "a".repeat(64),
        minimumVersionCode = minimumVersionCode,
        mandatory = mandatory,
        releaseId = 1L,
        releaseTag = "v1.3.0",
        source = UpdateSource.GITHUB_API,
        fetchedAt = Instant.EPOCH,
    )

    @Test
    fun `optional release stays optional when installed version is supported`() {
        val policy = UpdatePolicy.of(release(), installedVersionCode = 25)
        assertFalse(policy.isMandatory)
        assertFalse(policy.mandatoryByRelease)
        assertFalse(policy.mandatoryByMinimum)
    }

    @Test
    fun `release flag makes the update mandatory`() {
        val policy = UpdatePolicy.of(release(mandatory = true), installedVersionCode = 25)
        assertTrue(policy.isMandatory)
        assertTrue(policy.mandatoryByRelease)
        assertFalse(policy.mandatoryByMinimum)
    }

    @Test
    fun `installed version below the minimum is mandatory`() {
        val policy = UpdatePolicy.of(
            release(minimumVersionCode = 26),
            installedVersionCode = 25,
        )
        assertTrue(policy.isMandatory)
        assertTrue(policy.mandatoryByMinimum)
        assertFalse(policy.mandatoryByRelease)
    }

    @Test
    fun `installed version equal to the minimum is still supported`() {
        val policy = UpdatePolicy.of(
            release(minimumVersionCode = 25),
            installedVersionCode = 25,
        )
        assertFalse(policy.isMandatory)
    }

    @Test
    fun `trusted hosts accept only exact github https hosts`() {
        assertTrue(
            UpdateHostPolicy.isTrustedUrl(
                "https://github.com/o/r/releases/download/v1/app-release.apk",
            ),
        )
        assertTrue(
            UpdateHostPolicy.isTrustedUrl(
                "https://release-assets.githubusercontent.com/file.apk",
            ),
        )
        assertTrue(
            UpdateHostPolicy.isTrustedApiUrl("https://api.github.com/repos/o/r/releases"),
        )
        assertFalse(
            UpdateHostPolicy.isTrustedUrl("http://github.com/o/r/releases/download/v1/a.apk"),
        )
        assertFalse(
            UpdateHostPolicy.isTrustedUrl("https://github.com.evil.example/a.apk"),
        )
        assertFalse(
            UpdateHostPolicy.isTrustedUrl("https://user:pass@github.com/a.apk"),
        )
        assertFalse(
            UpdateHostPolicy.isTrustedUrl("https://github.com:8443/a.apk"),
        )
        assertFalse(UpdateHostPolicy.isTrustedUrl(null))
        assertFalse(
            UpdateHostPolicy.isTrustedApiUrl("https://github.com/o/r/releases"),
        )
    }

    @Test
    fun `sha256 validation is strict and case insensitive`() {
        val hash = "AbCd".repeat(16)
        assertTrue(UpdateSha256.isValidHex(hash))
        assertTrue(UpdateSha256.matches(hash.lowercase(), hash))
        assertFalse(UpdateSha256.isValidHex("abc"))
        assertFalse(UpdateSha256.isValidHex("z".repeat(64)))
        assertFalse(UpdateSha256.matches(hash, null))
    }
}
