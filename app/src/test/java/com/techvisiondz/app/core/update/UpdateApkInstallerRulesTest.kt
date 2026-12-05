package com.techvisiondz.app.core.update

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pure permission/installer decisions, without touching the Android installer. */
class UpdateApkInstallerRulesTest {

    @Test
    fun `permission probe maps allowed denied and undeclared`() {
        assertEquals(InstallPermissionState.Allowed, permissionOutcome { true })
        assertEquals(InstallPermissionState.Denied, permissionOutcome { false })
        assertEquals(
            InstallPermissionState.NotDeclared,
            permissionOutcome { throw SecurityException("not declared") },
        )
    }

    @Test
    fun `denied or undeclared permission blocks the installer`() {
        assertEquals(
            InstallerResolution.PermissionRequired,
            installerResolutionFor(
                permission = InstallPermissionState.Denied,
                activityResolvable = true,
                launchIntent = null,
            ),
        )
        assertEquals(
            InstallerResolution.PermissionNotDeclared,
            installerResolutionFor(
                permission = InstallPermissionState.NotDeclared,
                activityResolvable = true,
                launchIntent = null,
            ),
        )
    }

    @Test
    fun `allowed permission still needs a resolvable installer activity`() {
        assertEquals(
            InstallerResolution.InstallerUnavailable,
            installerResolutionFor(
                permission = InstallPermissionState.Allowed,
                activityResolvable = false,
                launchIntent = null,
            ),
        )
        assertEquals(
            InstallerResolution.InstallerUnavailable,
            installerResolutionFor(
                permission = InstallPermissionState.Allowed,
                activityResolvable = true,
                launchIntent = null,
            ),
        )
    }

    @Test
    fun `launch failures are classified without leaking exceptions`() {
        assertEquals(
            InstallLaunchResult.Launched,
            installLaunchOutcome { },
        )
        assertEquals(
            InstallLaunchResult.LaunchFailed,
            installLaunchOutcome { throw IllegalStateException("boom") },
        )
    }
}
