package com.techvisiondz.app.core.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Server-reported account-deletion state, mirroring the website's
 * `AccountDeletionStatus` (`src/lib/user-auth.ts`).
 *
 * Produced by the existing `request_account_deletion()` /
 * `cancel_account_deletion()` RPCs and stored on `public.profiles`. The 15-day
 * grace period and the permanent deletion itself are enforced server-side
 * (migration 0081); the app only reads and displays this state.
 */
@Serializable
data class AccountDeletionStatus(
    @SerialName("account_status") val accountStatus: String? = null,
    @SerialName("deletion_requested_at") val deletionRequestedAt: String? = null,
    @SerialName("deletion_scheduled_for") val deletionScheduledFor: String? = null,
) {
    /** True when the server has the account scheduled for permanent deletion. */
    val isPendingDeletion: Boolean get() = accountStatus == PENDING_DELETION

    companion object {
        const val ACTIVE = "active"
        const val PENDING_DELETION = "pending_deletion"
    }
}
