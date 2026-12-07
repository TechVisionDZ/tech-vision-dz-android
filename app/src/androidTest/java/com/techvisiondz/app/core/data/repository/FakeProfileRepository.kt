package com.techvisiondz.app.core.data.repository

import com.techvisiondz.app.core.data.model.AccountDeletionStatus
import com.techvisiondz.app.core.data.model.UserProfile

/**
 * Deterministic [ProfileRepository] for androidTest navigation tests.
 * No network is involved; tests configure the returned profile via [profile].
 */
class FakeProfileRepository(
    var profile: UserProfile = sampleUserProfile(),
    var error: Exception? = null,
) : ProfileRepository {

    /** Number of times [getOwnProfile] was called. */
    var loadCalls: Int = 0
        private set

    var admin: Boolean = false
    var deletionStatus: AccountDeletionStatus = AccountDeletionStatus(
        accountStatus = AccountDeletionStatus.PENDING_DELETION,
        deletionRequestedAt = "2026-12-07T10:00:00Z",
        deletionScheduledFor = "2026-12-22T10:00:00Z",
    )

    override suspend fun getOwnProfile(): UserProfile {
        loadCalls++
        error?.let { throw it }
        return profile
    }

    override suspend fun requestAccountDeletion(): AccountDeletionStatus = deletionStatus

    override suspend fun cancelAccountDeletion(): AccountDeletionStatus =
        AccountDeletionStatus(accountStatus = AccountDeletionStatus.ACTIVE)

    override suspend fun isAdmin(): Boolean = admin
}

fun sampleUserProfile(
    id: String = "test-user",
    email: String = "test@example.com",
    displayName: String? = "Sarah",
    avatarUrl: String? = null,
    createdAt: String? = null,
    accountStatus: String? = null,
    deletionRequestedAt: String? = null,
    deletionScheduledFor: String? = null,
): UserProfile = UserProfile(
    id = id,
    email = email,
    displayName = displayName,
    avatarUrl = avatarUrl,
    createdAt = createdAt,
    accountStatus = accountStatus,
    deletionRequestedAt = deletionRequestedAt,
    deletionScheduledFor = deletionScheduledFor,
)
