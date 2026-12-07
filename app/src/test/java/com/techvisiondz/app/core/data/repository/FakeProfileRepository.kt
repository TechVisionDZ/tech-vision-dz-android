package com.techvisiondz.app.core.data.repository

import com.techvisiondz.app.core.data.model.AccountDeletionStatus
import com.techvisiondz.app.core.data.model.UserProfile
import kotlinx.coroutines.delay

/**
 * Deterministic [ProfileRepository] for unit tests. No network is involved.
 * Tests configure the returned profile via [profile] and can force a failure
 * via [error]. The [delay] mirrors the auth fakes so loading states are
 * observable under `runCurrent()`.
 *
 * Account deletion RPCs are recorded and can fail independently via
 * [deletionError] / [cancelDeletionError]; [admin] drives the administrator
 * check and [adminError] simulates a failed `is_admin()` call.
 */
class FakeProfileRepository(
    var profile: UserProfile = sampleUserProfile(),
    var error: Exception? = null,
) : ProfileRepository {

    /** Number of times [getOwnProfile] was called. */
    var loadCalls: Int = 0
        private set

    /** Status returned by [requestAccountDeletion]. */
    var deletionStatus: AccountDeletionStatus = AccountDeletionStatus(
        accountStatus = AccountDeletionStatus.PENDING_DELETION,
        deletionRequestedAt = "2026-12-07T10:00:00Z",
        deletionScheduledFor = "2026-12-22T10:00:00Z",
    )

    /** Status returned by [cancelAccountDeletion]. */
    var cancelDeletionStatus: AccountDeletionStatus = AccountDeletionStatus(
        accountStatus = AccountDeletionStatus.ACTIVE,
    )

    var deletionError: Exception? = null
    var cancelDeletionError: Exception? = null
    var admin: Boolean = false
    var adminError: Exception? = null

    var requestDeletionCalls: Int = 0
        private set
    var cancelDeletionCalls: Int = 0
        private set
    var adminCalls: Int = 0
        private set

    override suspend fun getOwnProfile(): UserProfile {
        delay(1)
        loadCalls++
        error?.let { throw it }
        return profile
    }

    override suspend fun requestAccountDeletion(): AccountDeletionStatus {
        delay(1)
        requestDeletionCalls++
        deletionError?.let { throw it }
        return deletionStatus
    }

    override suspend fun cancelAccountDeletion(): AccountDeletionStatus {
        delay(1)
        cancelDeletionCalls++
        cancelDeletionError?.let { throw it }
        return cancelDeletionStatus
    }

    override suspend fun isAdmin(): Boolean {
        delay(1)
        adminCalls++
        adminError?.let { throw it }
        return admin
    }
}

fun sampleUserProfile(
    id: String = "user-1",
    email: String = "reader@example.com",
    displayName: String? = "Sarah",
    avatarUrl: String? = null,
    createdAt: String? = null,
    accountStatus: String? = null,
    deletionRequestedAt: String? = null,
    deletionScheduledFor: String? = null,
) = UserProfile(
    id = id,
    email = email,
    displayName = displayName,
    avatarUrl = avatarUrl,
    createdAt = createdAt,
    accountStatus = accountStatus,
    deletionRequestedAt = deletionRequestedAt,
    deletionScheduledFor = deletionScheduledFor,
)
