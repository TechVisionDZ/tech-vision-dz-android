package com.techvisiondz.app.core.data.repository

import com.techvisiondz.app.core.data.model.AccountDeletionStatus
import com.techvisiondz.app.core.data.model.UserProfile

/**
 * Read access to the authenticated user's own profile.
 *
 * Backed by the existing Supabase `public.profiles` table (migration 0004),
 * whose own-row RLS policies (`profiles_select_own`) mean a signed-in user can
 * only ever read their own row — no additional backend structure is required.
 *
 * Implementations must never expose credentials and must map transport/backend
 * failures for clean UI reporting.
 */
interface ProfileRepository {

    /**
     * Loads the signed-in user's profile row. Fails with
     * [com.techvisiondz.app.core.data.DataException] when there is no active
     * session or the backend cannot be reached.
     */
    suspend fun getOwnProfile(): UserProfile

    /**
     * Requests account deletion through the existing
     * `request_account_deletion()` RPC. The backend schedules permanent
     * deletion 15 days out, is idempotent for an already-pending account, and
     * rejects administrators. The Auth user is never deleted by the client.
     *
     * @throws com.techvisiondz.app.core.data.DataException on failure.
     */
    suspend fun requestAccountDeletion(): AccountDeletionStatus

    /**
     * Cancels a pending deletion through the existing
     * `cancel_account_deletion()` RPC and returns the resulting active status.
     */
    suspend fun cancelAccountDeletion(): AccountDeletionStatus

    /**
     * Whether the signed-in user is an administrator, using the existing
     * `is_admin()` RPC. Used only to hide account-deletion UI; the backend
     * enforces the same rule.
     */
    suspend fun isAdmin(): Boolean
}