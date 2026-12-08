package com.techvisiondz.app.core.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The user's application-facing profile from the Supabase `profiles` table
 * (migration 0004) — the account layer, distinct from content authors (0008).
 *
 * Only data that is safe to display is exposed here: identity fields mirrored
 * from Supabase Auth (via the `profiles` row) and, when present, the avatar
 * from the public `avatars` storage bucket (migration 0043). No tokens or
 * session data are ever placed on this model.
 */
@Serializable
data class UserProfile(
    val id: String,
    val email: String? = null,
    @SerialName("display_name") val displayName: String? = null,
    val gender: String? = null,
    val country: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("date_of_birth") val dateOfBirth: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("account_status") val accountStatus: String? = null,
    @SerialName("deletion_requested_at") val deletionRequestedAt: String? = null,
    @SerialName("deletion_scheduled_for") val deletionScheduledFor: String? = null,
) {
    /** True when the server has the account scheduled for permanent deletion. */
    val isPendingDeletion: Boolean
        get() = accountStatus == AccountDeletionStatus.PENDING_DELETION
}