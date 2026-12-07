package com.techvisiondz.app.feature.account

import com.techvisiondz.app.core.data.AuthException
import com.techvisiondz.app.core.data.AuthenticatedUserInfo
import com.techvisiondz.app.core.data.DataException
import com.techvisiondz.app.core.data.repository.FakeAuthRepository
import com.techvisiondz.app.core.data.repository.FakeProfileRepository
import com.techvisiondz.app.core.data.repository.sampleUserProfile
import com.techvisiondz.app.feature.auth.AuthError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun authenticatedAuthRepository() = FakeAuthRepository().apply {
        setSession(AuthenticatedUserInfo(id = "user-1", email = "reader@example.com", displayName = "Sarah"))
    }

    @Test
    fun `profile loads and is exposed through the state`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository(
            profile = sampleUserProfile(
                id = "user-1",
                email = "reader@example.com",
                displayName = "Sarah",
            ),
        )
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)

        assertTrue(viewModel.uiState.value.isLoading)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals("Sarah", state.profile?.displayName)
        assertEquals("reader@example.com", state.profile?.email)
        assertEquals(1, profileRepository.loadCalls)
    }

    @Test
    fun `load stays loading until the query returns`() = runTest(dispatcher) {
        val viewModel = AccountViewModel(authenticatedAuthRepository(), FakeProfileRepository())

        runCurrent()

        assertTrue(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.profile)

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `profile load failure falls back to the auth identity`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository(
            error = DataException.Network(),
        )
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        // The screen still has something to render: the authenticated identity.
        assertEquals("user-1", state.profile?.id)
        assertEquals("Sarah", state.profile?.displayName)
        assertNull(state.profile?.avatarUrl)
    }

    @Test
    fun `successful sign out clears loading but keeps the profile`() = runTest(dispatcher) {
        val authRepository = authenticatedAuthRepository()
        val viewModel = AccountViewModel(authRepository, FakeProfileRepository())

        advanceUntilIdle()

        viewModel.signOut()
        runCurrent()
        assertTrue(viewModel.uiState.value.isLoggingOut)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoggingOut)
        assertNull(state.error)
        assertEquals(1, authRepository.signOutCalls)
    }

    @Test
    fun `failed sign out surfaces the mapped auth error`() = runTest(dispatcher) {
        val authRepository = authenticatedAuthRepository().apply {
            signOutError = AuthException.Network()
        }
        val viewModel = AccountViewModel(authRepository, FakeProfileRepository())

        advanceUntilIdle()

        viewModel.signOut()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoggingOut)
        assertEquals(AuthError.Network, state.error)
    }

    @Test
    fun `a second sign-out while one is in flight is ignored`() = runTest(dispatcher) {
        val authRepository = authenticatedAuthRepository()
        val viewModel = AccountViewModel(authRepository, FakeProfileRepository())

        advanceUntilIdle()

        viewModel.signOut()
        runCurrent()
        viewModel.signOut()
        advanceUntilIdle()

        assertEquals(1, authRepository.signOutCalls)
    }

    @Test
    fun `clearError removes the surfaced error`() = runTest(dispatcher) {
        val authRepository = authenticatedAuthRepository().apply {
            signOutError = AuthException.Server()
        }
        val viewModel = AccountViewModel(authRepository, FakeProfileRepository())

        advanceUntilIdle()
        viewModel.signOut()
        advanceUntilIdle()
        assertEquals(AuthError.Server, viewModel.uiState.value.error)

        viewModel.clearError()

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `retry after a load failure reloads the profile`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository(
            error = DataException.Network(),
        )
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)

        advanceUntilIdle()
        assertEquals(1, profileRepository.loadCalls)

        profileRepository.error = null
        profileRepository.profile = sampleUserProfile(
            id = "user-1",
            email = "reader@example.com",
            displayName = "Sarah",
            avatarUrl = "https://example.com/avatar.png",
        )
        viewModel.loadProfile()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("https://example.com/avatar.png", state.profile?.avatarUrl)
        assertEquals(2, profileRepository.loadCalls)
    }

    @Test
    fun `profile fallback keeps the identities a user sees before sign in resolves`() = runTest(dispatcher) {
        // The screen is reached only when authenticated, but the identity can
        // momentarily be absent while the supabase SDK settles; the UI must not
        // crash on a null profile and should render an empty, retryable state.
        val viewModel = AccountViewModel(
            FakeAuthRepository(),
            FakeProfileRepository(error = DataException.Unknown()),
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.profile)
        assertNull(state.error)
    }

    @Test
    fun `administrator flag is loaded and hides the deletion section`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository().apply { admin = true }
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isAdmin)
        assertEquals(1, profileRepository.adminCalls)
    }

    @Test
    fun `failed admin check leaves the deletion section available`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository().apply {
            adminError = DataException.Network()
        }
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isAdmin)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `requesting deletion opens the confirmation without calling the server`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository()
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)
        advanceUntilIdle()

        viewModel.requestDeletionConfirmation()

        assertTrue(viewModel.uiState.value.showDeletionConfirmation)
        assertEquals(0, profileRepository.requestDeletionCalls)
    }

    @Test
    fun `administrators cannot open the deletion confirmation`() = runTest(dispatcher) {
        val viewModel = AccountViewModel(
            authenticatedAuthRepository(),
            FakeProfileRepository().apply { admin = true },
        )
        advanceUntilIdle()

        viewModel.requestDeletionConfirmation()

        assertFalse(viewModel.uiState.value.showDeletionConfirmation)
    }

    @Test
    fun `confirming deletion schedules it and shows the new status`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository()
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)
        advanceUntilIdle()

        viewModel.requestDeletionConfirmation()
        viewModel.confirmDeletionRequest()
        runCurrent()
        assertTrue(viewModel.uiState.value.isDeletionBusy)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isDeletionBusy)
        assertFalse(state.showDeletionConfirmation)
        assertTrue(state.isPendingDeletion)
        assertEquals(
            "2026-12-22T10:00:00Z",
            state.deletionScheduledFor,
        )
        assertEquals(AccountDeletionNotice.Scheduled, state.deletionNotice)
        assertEquals(1, profileRepository.requestDeletionCalls)
    }

    @Test
    fun `deletion request failure surfaces an error and does not mark pending`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository().apply {
            deletionError = DataException.Network()
        }
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)
        advanceUntilIdle()

        viewModel.confirmDeletionRequest()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isDeletionBusy)
        assertFalse(state.isPendingDeletion)
        assertEquals(AccountActionError.Network, state.deletionError)
        assertNull(state.deletionNotice)
    }

    @Test
    fun `server rejection of an administrator maps to not allowed`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository().apply {
            deletionError = DataException.Authorization()
        }
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)
        advanceUntilIdle()

        viewModel.confirmDeletionRequest()
        advanceUntilIdle()

        assertEquals(AccountActionError.NotAllowed, viewModel.uiState.value.deletionError)
    }

    @Test
    fun `pending profile exposes the scheduled deletion date`() = runTest(dispatcher) {
        val viewModel = AccountViewModel(
            authenticatedAuthRepository(),
            FakeProfileRepository(
                profile = sampleUserProfile(
                    id = "user-1",
                    accountStatus = "pending_deletion",
                    deletionScheduledFor = "2026-12-22T10:00:00Z",
                ),
            ),
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isPendingDeletion)
        assertEquals("2026-12-22T10:00:00Z", state.deletionScheduledFor)
    }

    @Test
    fun `cancelling a deletion returns the account to active`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository(
            profile = sampleUserProfile(
                id = "user-1",
                accountStatus = "pending_deletion",
                deletionScheduledFor = "2026-12-22T10:00:00Z",
            ),
        )
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isPendingDeletion)

        viewModel.cancelDeletionRequest()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isDeletionBusy)
        assertFalse(state.isPendingDeletion)
        assertNull(state.deletionScheduledFor)
        assertEquals(AccountDeletionNotice.Cancelled, state.deletionNotice)
        assertEquals(1, profileRepository.cancelDeletionCalls)
    }

    @Test
    fun `deletion cancellation failure surfaces an error and keeps pending state`() = runTest(dispatcher) {
        val profileRepository = FakeProfileRepository(
            profile = sampleUserProfile(
                id = "user-1",
                accountStatus = "pending_deletion",
                deletionScheduledFor = "2026-12-22T10:00:00Z",
            ),
        ).apply {
            cancelDeletionError = DataException.Network()
        }
        val viewModel = AccountViewModel(authenticatedAuthRepository(), profileRepository)
        advanceUntilIdle()

        viewModel.cancelDeletionRequest()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isPendingDeletion)
        assertEquals(AccountActionError.Network, state.deletionError)
    }

    @Test
    fun `clear deletion feedback removes the notice and error`() = runTest(dispatcher) {
        val viewModel = AccountViewModel(
            authenticatedAuthRepository(),
            FakeProfileRepository().apply { deletionError = DataException.Network() },
        )
        advanceUntilIdle()
        viewModel.confirmDeletionRequest()
        advanceUntilIdle()
        assertEquals(AccountActionError.Network, viewModel.uiState.value.deletionError)

        viewModel.clearDeletionFeedback()

        assertNull(viewModel.uiState.value.deletionError)
        assertNull(viewModel.uiState.value.deletionNotice)
    }

    @Test
    fun `requesting password reset triggers reset email and surfaces notice`() = runTest(dispatcher) {
        val authRepository = authenticatedAuthRepository()
        val viewModel = AccountViewModel(authRepository, FakeProfileRepository())

        advanceUntilIdle()

        viewModel.requestPasswordReset()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(AccountDeletionNotice.PasswordResetSent, state.deletionNotice)
        assertEquals(1, authRepository.resetPasswordCalls)
        assertEquals("reader@example.com", authRepository.lastResetEmail)
    }
}