package com.techvisiondz.app.core.update

import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Repository policy: authoritative GitHub reads, strict version comparison,
 * throttling, offline grace and "network failure is not mandatory".
 */
class UpdateRepositoryTest {

    private val apkUrl =
        "https://github.com/o/r/releases/download/v1.3.0/app-release.apk"
    private val manifestUrl =
        "https://github.com/o/r/releases/download/v1.3.0/update-manifest.json"
    private val sha = "0123456789abcdef".repeat(4)
    private var now: Instant = Instant.parse("2026-01-01T00:00:00Z")

    private class FakeSource : UpdateReleaseSource {
        var releases: List<GitHubRelease> = emptyList()
        val texts: MutableMap<String, String> = mutableMapOf()
        var failure: Exception? = null
        var listCalls = 0

        override suspend fun listReleases(): List<GitHubRelease> {
            listCalls++
            failure?.let { throw it }
            return releases
        }

        override suspend fun fetchText(url: String): HttpText {
            failure?.let { throw it }
            return HttpText(texts.getValue(url), etag = null)
        }
    }

    private class FakePreferences : UpdatePreferences {
        var cached: CachedUpdate? = null
        var lastCheck: Long? = null
        var rateLimitReset: Long? = null
        var notified: Int? = null
        var deferred: Int? = null
        var staged: Int? = null
        var installed: Int? = null

        override fun cachedUpdate(): CachedUpdate? = cached
        override fun saveCachedUpdate(update: CachedUpdate) {
            cached = update
        }

        override fun clearCachedUpdate() {
            cached = null
        }

        override fun lastCheckAtMillis(): Long? = lastCheck
        override fun markChecked(timestampMillis: Long) {
            lastCheck = timestampMillis
        }

        override fun rateLimitResetAtMillis(): Long? = rateLimitReset
        override fun markRateLimited(resetAtMillis: Long) {
            rateLimitReset = resetAtMillis
        }

        override fun clearRateLimit() {
            rateLimitReset = null
        }

        override fun notifiedVersionCode(): Int? = notified
        override fun markNotified(versionCode: Int) {
            notified = versionCode
        }

        override fun deferredVersionCode(): Int? = deferred
        override fun markDeferred(versionCode: Int) {
            deferred = versionCode
        }

        override fun stagedVersionCode(): Int? = staged
        override fun markStaged(versionCode: Int) {
            staged = versionCode
        }

        override fun clearStaged() {
            staged = null
        }

        override fun syncInstalledVersion(installedVersionCode: Int): Boolean {
            if (installed == installedVersionCode) return false
            installed = installedVersionCode
            notified = null
            deferred = null
            staged = null
            return true
        }
    }

    private fun manifest(
        versionCode: Int = 30,
        minimumVersionCode: Int = 6,
        mandatory: Boolean = false,
    ) = """
        {
          "schemaVersion": 1,
          "versionCode": $versionCode,
          "versionName": "1.3.0",
          "downloadUrl": "$apkUrl",
          "sha256": "$sha",
          "minimumVersionCode": $minimumVersionCode,
          "mandatory": $mandatory
        }
    """.trimIndent()

    private fun sourceWith(manifest: String = manifest()): FakeSource = FakeSource().apply {
        releases = listOf(
            GitHubRelease(
                id = 42L,
                tagName = "v1.3.0",
                publishedAt = "2026-01-01T00:00:00Z",
                assets = listOf(
                    GitHubAsset(name = "app-release.apk", browserDownloadUrl = apkUrl),
                    GitHubAsset(
                        name = "update-manifest.json",
                        browserDownloadUrl = manifestUrl,
                    ),
                ),
            ),
        )
        texts[manifestUrl] = manifest
    }

    private fun repository(
        source: FakeSource,
        preferences: FakePreferences = FakePreferences(),
        installedVersionCode: Int = 25,
    ) = UpdateRepository(
        currentVersionCode = installedVersionCode,
        preferences = preferences,
        api = source,
        now = { now },
    )

    @Test
    fun `newer release is offered with validated metadata`() = runBlocking {
        val source = sourceWith()
        val result = repository(source).checkForUpdate(force = true)
        assertTrue(result is UpdateCheckResult.Available)
        val available = result as UpdateCheckResult.Available
        assertEquals(30, available.release.versionCode)
        assertEquals(apkUrl, available.release.apkUrl)
        assertFalse(available.policy.isMandatory)
        assertFalse(available.degraded)
    }

    @Test
    fun `same or older release is up to date`() = runBlocking {
        val source = sourceWith(manifest(versionCode = 24))
        val result = repository(source).checkForUpdate(force = true)
        assertTrue(result is UpdateCheckResult.UpToDate)
    }

    @Test
    fun `release below the supported floor is mandatory`() = runBlocking {
        val source = sourceWith(manifest(minimumVersionCode = 30))
        val result = repository(source).checkForUpdate(force = true)
        val available = result as UpdateCheckResult.Available
        assertTrue(available.policy.isMandatory)
        assertTrue(available.policy.mandatoryByMinimum)
    }

    @Test
    fun `per-release mandatory flag is honoured`() = runBlocking {
        val source = sourceWith(manifest(mandatory = true))
        val result = repository(source).checkForUpdate(force = true)
        val available = result as UpdateCheckResult.Available
        assertTrue(available.policy.isMandatory)
        assertTrue(available.policy.mandatoryByRelease)
    }

    @Test
    fun `malformed metadata is refused`() = runBlocking {
        val source = sourceWith("{not json")
        val result = repository(source).checkForUpdate(force = true)
        assertTrue(result is UpdateCheckResult.Failed)
        assertEquals(
            UpdateError.MalformedMetadata,
            (result as UpdateCheckResult.Failed).error,
        )
    }

    @Test
    fun `automatic checks are throttled but manual checks force a refresh`() = runBlocking {
        val source = sourceWith()
        val repo = repository(source)

        repo.checkForUpdate(force = false)
        repo.checkForUpdate(force = false)
        assertEquals(1, source.listCalls)

        repo.checkForUpdate(force = true)
        assertEquals(2, source.listCalls)
    }

    @Test
    fun `network failure inside the grace window serves verified cache as degraded`() =
        runBlocking {
            val source = sourceWith()
            val prefs = FakePreferences()
            val repo = repository(source, prefs)

            repo.checkForUpdate(force = true)
            now = now.plus(Duration.ofHours(2))
            source.failure = UpdateTransportException("offline")

            val result = repo.checkForUpdate(force = true)
            assertTrue(result is UpdateCheckResult.Available)
            val available = result as UpdateCheckResult.Available
            assertTrue(available.degraded)
            assertFalse(available.policy.isMandatory)
        }

    @Test
    fun `network failure outside the grace window cannot enforce a policy`() = runBlocking {
        val source = sourceWith(manifest(mandatory = true))
        val prefs = FakePreferences()
        val repo = repository(source, prefs)

        repo.checkForUpdate(force = true)
        now = now.plus(UpdateRepository.OFFLINE_GRACE_MILLIS + 1, java.time.temporal.ChronoUnit.MILLIS)
        source.failure = UpdateTransportException("offline")

        val result = repo.checkForUpdate(force = true)
        assertTrue(result is UpdateCheckResult.Failed)
        val failed = result as UpdateCheckResult.Failed
        assertEquals(UpdateError.Network, failed.error)
        assertTrue(failed.cachedRelease != null)
    }

    @Test
    fun `rate limit is persisted with a backoff`() = runBlocking {
        val source = sourceWith()
        val prefs = FakePreferences()
        val repo = repository(source, prefs)

        source.failure = RateLimitUpdateException(retryAfterSeconds = 600)
        repo.checkForUpdate(force = true)

        assertTrue((prefs.rateLimitReset ?: 0L) > now.toEpochMilli())
        prefs.cached = CachedUpdate(
            rawManifest = manifest(),
            fetchedAtMillis = now.toEpochMilli(),
        )
        val result = repo.checkForUpdate(force = false)
        assertTrue(result is UpdateCheckResult.Available)
        assertTrue((result as UpdateCheckResult.Available).degraded)
    }
}
