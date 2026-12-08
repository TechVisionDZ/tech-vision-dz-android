package com.techvisiondz.app.core.data.repository

import com.techvisiondz.app.core.data.DataException
import com.techvisiondz.app.core.data.model.AccountDeletionStatus
import com.techvisiondz.app.core.data.model.UserProfile
import com.techvisiondz.app.core.data.toDataException
import com.techvisiondz.app.core.network.SupabaseClientProvider
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.CancellationException

/**
 * Supabase-backed [ProfileRepository] using the existing `public.profiles`
 * table (migration 0004) and its own-row RLS policy (`profiles_select_own`).
 *
 * The query is scoped to the active session's auth user id, so the result is
 * always the caller's own row. Account deletion goes exclusively through the
 * existing server-side RPCs (migration 0081): the client never deletes the
 * Auth user, never shortens the 15-day grace period and never bypasses the
 * administrator exclusion.
 *
 * Failures are converted to [com.techvisiondz.app.core.data.DataException] for
 * clean UI reporting.
 */
class SupabaseProfileRepository(
    private val postgrest: Postgrest = SupabaseClientProvider.postgrest,
    private val auth: Auth = SupabaseClientProvider.auth,
) : ProfileRepository {

    override suspend fun getOwnProfile(): UserProfile = runProfileQuery {
        val userId = currentUserId()
        postgrest.from("profiles")
            .select(Columns.list(*PROFILE_COLUMNS)) {
                filter { eq("id", userId) }
                limit(1)
            }
            .decodeSingle<UserProfile>()
    }

    override suspend fun requestAccountDeletion(): AccountDeletionStatus = runProfileQuery {
        // `request_account_deletion()` is idempotent for an already-pending
        // account and raises 42501 for administrators / anonymous callers.
        postgrest.rpc("request_account_deletion")
            .decodeList<AccountDeletionStatus>()
            .firstOrNull()
            ?: throw DataException.Schema("Empty account deletion status")
    }

    override suspend fun cancelAccountDeletion(): AccountDeletionStatus = runProfileQuery {
        postgrest.rpc("cancel_account_deletion")
            .decodeList<AccountDeletionStatus>()
            .firstOrNull()
            ?: throw DataException.Schema("Empty account deletion status")
    }

    override suspend fun isAdmin(): Boolean = runProfileQuery {
        postgrest.rpc("is_admin").decodeAs<Boolean>()
    }

    private fun currentUserId(): String =
        auth.currentUserOrNull()?.id
            ?: throw DataException.Authentication("Not signed in")

    private suspend fun <T> runProfileQuery(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw e.toDataException()
    }

    private companion object {
        // Mirrors the website's account page select
        // (src/pages/account/AccountOverviewPage.tsx) minus email_confirmed_at
        // and the registration-completion fields the app does not display yet.
        val PROFILE_COLUMNS = arrayOf(
            "id",
            "email",
            "display_name",
            "gender",
            "country",
            "avatar_url",
            "date_of_birth",
            "created_at",
            "account_status",
            "deletion_requested_at",
            "deletion_scheduled_for",
        )
    }
}
