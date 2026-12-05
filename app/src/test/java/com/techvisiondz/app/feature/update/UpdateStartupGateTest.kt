package com.techvisiondz.app.feature.update

import com.techvisiondz.app.core.update.UpdateError
import com.techvisiondz.app.core.update.UpdatePolicy
import com.techvisiondz.app.core.update.UpdateRelease
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateStartupGateTest {

    private fun release(versionCode: Int = 99) = UpdateRelease(
        versionCode = versionCode,
        versionName = "9.9",
        title = "t",
        releaseNotes = null,
        releaseDate = null,
        apkUrl = "https://github.com/TechVisionDZ/tech-vision-dz-android/releases/download/v9.9/app-release.apk",
        apkSha256 = "a".repeat(64),
        minimumVersionCode = 6,
        mandatory = false,
        releaseId = null,
        releaseTag = "v9.9",
        source = com.techvisiondz.app.core.update.UpdateSource.CACHE,
        fetchedAt = java.time.Instant.parse("2026-01-01T00:00:00Z"),
    )

    @Test
    fun unresolvedGateIsChecking() {
        val state = UpdateUiState(startupGateResolved = false)
        assertEquals(UpdateStartupGate.CHECKING, state.startupGate)
        assertFalse(state.isMandatory)
    }

    @Test
    fun resolvedUpToDateReleasesApp() {
        val state = UpdateUiState(
            stage = UpdateStage.UP_TO_DATE,
            startupGateResolved = true,
            mandatoryConfirmed = false,
            policy = null,
            release = null,
        )
        assertEquals(UpdateStartupGate.RELEASED, state.startupGate)
    }

    @Test
    fun resolvedMandatoryBlocksApp() {
        val rel = release().copy(mandatory = true)
        val state = UpdateUiState(
            stage = UpdateStage.AVAILABLE,
            startupGateResolved = true,
            release = rel,
            policy = UpdatePolicy.of(rel, installedVersionCode = 25),
            mandatoryConfirmed = true,
        )
        assertTrue(state.isMandatory)
        assertEquals(UpdateStartupGate.BLOCKING, state.startupGate)
    }

    @Test
    fun failedWithConfirmedMandatoryKeepsBlocking() {
        val rel = release().copy(mandatory = true)
        val state = UpdateUiState(
            stage = UpdateStage.FAILED,
            startupGateResolved = true,
            release = rel,
            policy = UpdatePolicy.of(rel, installedVersionCode = 25),
            mandatoryConfirmed = true,
            error = UpdateError.Network,
        )
        assertTrue(state.isMandatory)
        assertEquals(UpdateStartupGate.BLOCKING, state.startupGate)
    }

    @Test
    fun failedWithoutConfirmedMandatoryReleasesApp() {
        val state = UpdateUiState(
            stage = UpdateStage.FAILED,
            startupGateResolved = true,
            release = null,
            policy = null,
            mandatoryConfirmed = false,
            error = UpdateError.Network,
        )
        assertFalse(state.isMandatory)
        assertEquals(UpdateStartupGate.RELEASED, state.startupGate)
    }
}
