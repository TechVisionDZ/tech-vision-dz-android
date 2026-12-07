package com.techvisiondz.app.feature.auth

import com.techvisiondz.app.core.data.AuthException
import com.techvisiondz.app.core.auth.GoogleSignInException
import com.techvisiondz.app.core.auth.GoogleSignInProvider
import com.techvisiondz.app.core.data.repository.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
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
class SignInViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `blank fields are flagged without calling the repository`() = runTest(dispatcher) {
        val repository = FakeAuthRepository()
        val viewModel = SignInViewModel(repository)

        viewModel.signIn()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(FieldError.Required, state.emailError)
        assertEquals(FieldError.Required, state.passwordError)
        assertEquals(0, repository.signInCalls)
        assertFalse(state.isLoading)
    }

    @Test
    fun `malformed email is flagged without calling the repository`() = runTest(dispatcher) {
        val repository = FakeAuthRepository()
        val viewModel = SignInViewModel(repository)
        viewModel.onEmailChange("reader@")
        viewModel.onPasswordChange("password123")

        viewModel.signIn()
        advanceUntilIdle()

        assertEquals(FieldError.InvalidEmail, viewModel.uiState.value.emailError)
        assertEquals(0, repository.signInCalls)
    }

    @Test
    fun `successful sign in signs the session in`() = runTest(dispatcher) {
        val repository = FakeAuthRepository()
        val viewModel = SignInViewModel(repository)
        viewModel.onEmailChange("reader@example.com")
        viewModel.onPasswordChange("password123")

        viewModel.signIn()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.signedIn)
        assertFalse(state.isLoading)
        assertNull(state.authError)
        assertEquals(1, repository.signInCalls)
        assertEquals("reader@example.com", repository.lastSignInEmail)
        assertEquals("password123", repository.lastSignInPassword)
    }

    @Test
    fun `failure surfaces the mapped auth error`() = runTest(dispatcher) {
        val repository = FakeAuthRepository().apply {
            signInError = AuthException.InvalidCredentials()
        }
        val viewModel = SignInViewModel(repository)
        viewModel.onEmailChange("reader@example.com")
        viewModel.onPasswordChange("password123")

        viewModel.signIn()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.signedIn)
        assertFalse(state.isLoading)
        assertEquals(AuthError.InvalidCredentials, state.authError)
    }

    @Test
    fun `network failure maps to the network error`() = runTest(dispatcher) {
        val repository = FakeAuthRepository().apply {
            signInError = AuthException.Network()
        }
        val viewModel = SignInViewModel(repository)
        viewModel.onEmailChange("reader@example.com")
        viewModel.onPasswordChange("password123")

        viewModel.signIn()
        advanceUntilIdle()

        assertEquals(AuthError.Network, viewModel.uiState.value.authError)
    }

    @Test
    fun `unconfirmed email maps to the confirmation error`() = runTest(dispatcher) {
        val repository = FakeAuthRepository().apply {
            signInError = AuthException.EmailNotConfirmed()
        }
        val viewModel = SignInViewModel(repository)
        viewModel.onEmailChange("reader@example.com")
        viewModel.onPasswordChange("password123")

        viewModel.signIn()
        advanceUntilIdle()

        assertEquals(AuthError.EmailNotConfirmed, viewModel.uiState.value.authError)
    }

    @Test
    fun `loading is reported while the request is in flight`() = runTest(dispatcher) {
        val repository = FakeAuthRepository()
        val viewModel = SignInViewModel(repository)
        viewModel.onEmailChange("reader@example.com")
        viewModel.onPasswordChange("password123")

        viewModel.signIn()
        runCurrent()

        assertTrue(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.signedIn)

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.signedIn)
    }

    @Test
    fun `a second submit while loading is ignored`() = runTest(dispatcher) {
        val repository = FakeAuthRepository()
        val viewModel = SignInViewModel(repository)
        viewModel.onEmailChange("reader@example.com")
        viewModel.onPasswordChange("password123")

        viewModel.signIn()
        runCurrent()
        viewModel.signIn()
        advanceUntilIdle()

        assertEquals(1, repository.signInCalls)
    }

    @Test
    fun `editing a field clears the auth error`() = runTest(dispatcher) {
        val repository = FakeAuthRepository().apply {
            signInError = AuthException.InvalidCredentials()
        }
        val viewModel = SignInViewModel(repository)
        viewModel.onEmailChange("reader@example.com")
        viewModel.onPasswordChange("password123")

        viewModel.signIn()
        advanceUntilIdle()
        assertEquals(AuthError.InvalidCredentials, viewModel.uiState.value.authError)

        viewModel.onEmailChange("reader@example.org")

        assertNull(viewModel.uiState.value.authError)
        assertNull(viewModel.uiState.value.emailError)
    }

    @Test
    fun `google button is available only when a provider is configured`() {
        assertFalse(SignInViewModel(FakeAuthRepository()).uiState.value.googleSignInAvailable)
        assertTrue(
            SignInViewModel(FakeAuthRepository(), FakeGoogleSignInProvider())
                .uiState.value.googleSignInAvailable,
        )
    }

    @Test
    fun `google sign in forwards the id token to the repository`() = runTest(dispatcher) {
        val repository = FakeAuthRepository()
        val provider = FakeGoogleSignInProvider(token = "id-token-123")
        val viewModel = SignInViewModel(repository, provider)

        viewModel.signInWithGoogle()
        runCurrent()
        assertTrue(viewModel.uiState.value.isGoogleSigningIn)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.signedIn)
        assertFalse(state.isGoogleSigningIn)
        assertNull(state.authError)
        assertEquals(1, provider.calls)
        assertEquals("id-token-123", repository.lastGoogleIdToken)
        assertEquals(1, repository.googleSignInCalls)
    }

    @Test
    fun `google cancellation is silent`() = runTest(dispatcher) {
        val repository = FakeAuthRepository()
        val provider = FakeGoogleSignInProvider(error = GoogleSignInException.Cancelled)
        val viewModel = SignInViewModel(repository, provider)

        viewModel.signInWithGoogle()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.signedIn)
        assertFalse(state.isGoogleSigningIn)
        assertNull(state.authError)
        assertEquals(0, repository.googleSignInCalls)
    }

    @Test
    fun `google without an account maps to the no-account error`() = runTest(dispatcher) {
        val viewModel = SignInViewModel(
            FakeAuthRepository(),
            FakeGoogleSignInProvider(error = GoogleSignInException.NoCredential),
        )

        viewModel.signInWithGoogle()
        advanceUntilIdle()

        assertEquals(AuthError.GoogleNoAccount, viewModel.uiState.value.authError)
    }

    @Test
    fun `google unavailable maps to the unavailable error`() = runTest(dispatcher) {
        val viewModel = SignInViewModel(
            FakeAuthRepository(),
            FakeGoogleSignInProvider(error = GoogleSignInException.Unavailable),
        )

        viewModel.signInWithGoogle()
        advanceUntilIdle()

        assertEquals(AuthError.GoogleUnavailable, viewModel.uiState.value.authError)
    }

    @Test
    fun `google backend failure maps through the auth error`() = runTest(dispatcher) {
        val repository = FakeAuthRepository().apply {
            googleSignInError = AuthException.Network()
        }
        val viewModel = SignInViewModel(repository, FakeGoogleSignInProvider())

        viewModel.signInWithGoogle()
        advanceUntilIdle()

        assertEquals(AuthError.Network, viewModel.uiState.value.authError)
    }

    @Test
    fun `passkey button is available only when a provider is configured`() {
        assertFalse(SignInViewModel(FakeAuthRepository()).uiState.value.passkeySignInAvailable)
        assertTrue(
            SignInViewModel(FakeAuthRepository(), passkeySignInProvider = FakePasskeySignInProvider())
                .uiState.value.passkeySignInAvailable,
        )
    }

    @Test
    fun `passkey sign in forwards response to repository`() = runTest(dispatcher) {
        val repository = FakeAuthRepository()
        val provider = FakePasskeySignInProvider(response = "response-json-123")
        val viewModel = SignInViewModel(repository, passkeySignInProvider = provider)

        viewModel.signInWithPasskey()
        runCurrent()
        assertTrue(viewModel.uiState.value.isPasskeySigningIn)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.signedIn)
        assertFalse(state.isPasskeySigningIn)
        assertNull(state.authError)
        assertEquals(1, provider.calls)
        assertEquals("response-json-123", repository.lastPasskeyResponse)
        assertEquals(1, repository.passkeySignInCalls)
    }

    @Test
    fun `passkey sign in preserves challenge id and passes response to repository`() = runTest(dispatcher) {
        val repository = FakeAuthRepository().apply {
            passkeyChallengeId = "custom-challenge-uuid-999"
        }
        val provider = FakePasskeySignInProvider(response = "assertion-response-json")
        val viewModel = SignInViewModel(repository, passkeySignInProvider = provider)

        viewModel.signInWithPasskey()
        advanceUntilIdle()

        assertEquals("custom-challenge-uuid-999", repository.lastChallengeIdObserved)
        assertEquals("assertion-response-json", repository.lastPasskeyResponse)
    }

    @Test
    fun `passkey cancellation is silent`() = runTest(dispatcher) {
        val repository = FakeAuthRepository()
        val provider = FakePasskeySignInProvider(error = com.techvisiondz.app.core.auth.PasskeySignInException.Cancelled)
        val viewModel = SignInViewModel(repository, passkeySignInProvider = provider)

        viewModel.signInWithPasskey()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.signedIn)
        assertFalse(state.isPasskeySigningIn)
        assertNull(state.authError)
        assertEquals(0, repository.passkeySignInCalls)
    }

    @Test
    fun `passkey without an account maps to passkey no-account error`() = runTest(dispatcher) {
        val viewModel = SignInViewModel(
            FakeAuthRepository(),
            passkeySignInProvider = FakePasskeySignInProvider(error = com.techvisiondz.app.core.auth.PasskeySignInException.NoCredential),
        )

        viewModel.signInWithPasskey()
        advanceUntilIdle()

        assertEquals(AuthError.PasskeyNoAccount, viewModel.uiState.value.authError)
    }

    @Test
    fun `passkey unavailable maps to passkey unavailable error`() = runTest(dispatcher) {
        val viewModel = SignInViewModel(
            FakeAuthRepository(),
            passkeySignInProvider = FakePasskeySignInProvider(error = com.techvisiondz.app.core.auth.PasskeySignInException.Unavailable),
        )

        viewModel.signInWithPasskey()
        advanceUntilIdle()

        assertEquals(AuthError.PasskeyUnavailable, viewModel.uiState.value.authError)
    }
}

private class FakeGoogleSignInProvider(
    private val token: String = "google-id-token",
    private val error: Exception? = null,
) : GoogleSignInProvider {

    var calls: Int = 0
        private set

    override suspend fun getIdToken(): String {
        delay(1)
        calls++
        error?.let { throw it }
        return token
    }
}

private class FakePasskeySignInProvider(
    private val response: String = "passkey-response-json",
    private val error: Exception? = null,
) : com.techvisiondz.app.core.auth.PasskeySignInProvider {

    var calls: Int = 0
        private set
    var lastRequestJson: String? = null
        private set

    override suspend fun getPasskeyResponse(requestJson: String): String {
        delay(1)
        calls++
        lastRequestJson = requestJson
        error?.let { throw it }
        return response
    }
}