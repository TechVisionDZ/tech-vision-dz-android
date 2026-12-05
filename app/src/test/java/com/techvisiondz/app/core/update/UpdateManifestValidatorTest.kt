package com.techvisiondz.app.core.update

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Security-relevant validation of `update-manifest.json`. */
class UpdateManifestValidatorTest {

    private val apkUrl =
        "https://github.com/o/r/releases/download/v1.3.0/app-release.apk"
    private val manifestUrl =
        "https://github.com/o/r/releases/download/v1.3.0/update-manifest.json"
    private val sha = "0123456789abcdef".repeat(4)

    private fun manifest(
        versionCode: Int = 30,
        versionName: String = "1.3.0",
        downloadUrl: String? = apkUrl,
        hash: String = sha,
        minimumVersionCode: Int = 6,
        mandatory: Boolean = false,
    ): String = """
        {
          "schemaVersion": 1,
          "versionCode": $versionCode,
          "versionName": "$versionName",
          "title": "TECH VISION DZ $versionName",
          "downloadUrl": "$downloadUrl",
          "sha256": "$hash",
          "minimumVersionCode": $minimumVersionCode,
          "mandatory": $mandatory
        }
    """.trimIndent()

    private fun githubRelease(
        tag: String = "v1.3.0",
        apkDownloadUrl: String = apkUrl,
    ) = GitHubRelease(
        id = 42L,
        tagName = tag,
        name = null,
        body = "Highlights",
        publishedAt = "2026-01-02T03:04:05Z",
        assets = listOf(
            GitHubAsset(name = "app-release.apk", browserDownloadUrl = apkDownloadUrl),
            GitHubAsset(name = "update-manifest.json", browserDownloadUrl = manifestUrl),
        ),
    )

    @Test
    fun `valid manifest parses`() {
        val validation = UpdateManifestValidator.parse(manifest())
        assertTrue(validation is UpdateManifestValidator.Validation.Valid)
    }

    @Test
    fun `malformed json is rejected`() {
        assertTrue(
            UpdateManifestValidator.parse("{not json") is
                UpdateManifestValidator.Validation.Malformed,
        )
    }

    @Test
    fun `missing or short hash is rejected`() {
        assertTrue(
            UpdateManifestValidator.parse(manifest(hash = "abc")) is
                UpdateManifestValidator.Validation.InvalidHash,
        )
    }

    @Test
    fun `untrusted download url is rejected`() {
        assertTrue(
            UpdateManifestValidator.parse(manifest(downloadUrl = "https://evil.example/a.apk")) is
                UpdateManifestValidator.Validation.UntrustedUrl,
        )
    }

    @Test
    fun `minimum above version code is rejected`() {
        assertTrue(
            UpdateManifestValidator.parse(manifest(versionCode = 10, minimumVersionCode = 11)) is
                UpdateManifestValidator.Validation.Malformed,
        )
    }

    @Test
    fun `release build matches the manifest to its own release asset`() {
        val parsed = UpdateManifestValidator.parse(manifest()) as
            UpdateManifestValidator.Validation.Valid
        val built = UpdateManifestValidator.buildRelease(
            manifest = parsed.manifest,
            githubRelease = githubRelease(),
            source = UpdateSource.GITHUB_API,
            fetchedAt = Instant.EPOCH,
        )
        assertTrue(built is UpdateManifestValidator.ReleaseBuild.Built)
        val release = (built as UpdateManifestValidator.ReleaseBuild.Built).release
        assertEquals(30, release.versionCode)
        assertEquals(apkUrl, release.apkUrl)
        assertEquals(sha, release.apkSha256)
        assertEquals("Highlights", release.releaseNotes)
    }

    @Test
    fun `manifest cannot point at another release asset`() {
        val parsed = UpdateManifestValidator.parse(manifest()) as
            UpdateManifestValidator.Validation.Valid
        val built = UpdateManifestValidator.buildRelease(
            manifest = parsed.manifest,
            githubRelease = githubRelease(
                apkDownloadUrl = "https://github.com/o/r/releases/download/v9.9.9/app-release.apk",
            ),
            source = UpdateSource.GITHUB_API,
            fetchedAt = Instant.EPOCH,
        )
        assertTrue(built is UpdateManifestValidator.ReleaseBuild.UntrustedUrl)
    }

    @Test
    fun `manifest version must match the release tag`() {
        val parsed = UpdateManifestValidator.parse(manifest()) as
            UpdateManifestValidator.Validation.Valid
        val built = UpdateManifestValidator.buildRelease(
            manifest = parsed.manifest,
            githubRelease = githubRelease(tag = "v9.9.9"),
            source = UpdateSource.GITHUB_API,
            fetchedAt = Instant.EPOCH,
        )
        assertTrue(built is UpdateManifestValidator.ReleaseBuild.VersionMismatch)
    }
}
