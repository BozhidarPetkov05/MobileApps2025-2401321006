package com.example.autotrack.viewmodel

import com.example.autotrack.data.repository.AuthRepository
import com.example.autotrack.util.MainDispatcherRule
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseUser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository: AuthRepository = mockk(relaxed = true)
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        viewModel = AuthViewModel(authRepository)
    }

    @Test
    fun currentUser_returnsUserFromRepository() {
        val mockUser: FirebaseUser = mockk()
        every { authRepository.getCurrentUser() } returns mockUser

        assertEquals(mockUser, viewModel.currentUser)
    }

    @Test
    fun login_success_updatesLoadingStateAndTriggersOnSuccess() {
        val mockAuthResult: AuthResult = mockk()
        coEvery { authRepository.login("test@example.com", "password123") } returns mockAuthResult

        var successCalled = false
        viewModel.login("test@example.com", "password123") {
            successCalled = true
        }

        assertTrue(successCalled)
        assertNull(viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
        coVerify { authRepository.login("test@example.com", "password123") }
    }

    @Test
    fun login_invalidCredentials_setsErrorMessage() {
        coEvery { authRepository.login(any(), any()) } throws Exception("invalid-credential")

        var successCalled = false
        viewModel.login("test@example.com", "wrongpass") {
            successCalled = true
        }

        assertFalse(successCalled)
        assertEquals("Invalid email or password.", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun login_invalidEmailFormat_setsErrorMessage() {
        coEvery { authRepository.login(any(), any()) } throws Exception("invalid-email format")

        var successCalled = false
        viewModel.login("invalid-email", "password123") {
            successCalled = true
        }

        assertFalse(successCalled)
        assertEquals("Please enter a valid email address.", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun login_genericError_setsDefaultErrorMessage() {
        coEvery { authRepository.login(any(), any()) } throws Exception("Some internal error")

        var successCalled = false
        viewModel.login("test@example.com", "password123") {
            successCalled = true
        }

        assertFalse(successCalled)
        assertEquals("Login failed. Please check your details.", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun register_success_updatesLoadingStateAndTriggersOnSuccess() {
        val mockAuthResult: AuthResult = mockk()
        coEvery { authRepository.register("new@example.com", "password123") } returns mockAuthResult

        var successCalled = false
        viewModel.register("new@example.com", "password123") {
            successCalled = true
        }

        assertTrue(successCalled)
        assertNull(viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
        coVerify { authRepository.register("new@example.com", "password123") }
    }

    @Test
    fun register_weakPassword_setsErrorMessage() {
        coEvery { authRepository.register(any(), any()) } throws Exception("weak-password error")

        var successCalled = false
        viewModel.register("new@example.com", "123") {
            successCalled = true
        }

        assertFalse(successCalled)
        assertEquals("Password should be at least 6 characters.", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun register_emailAlreadyInUse_setsErrorMessage() {
        coEvery { authRepository.register(any(), any()) } throws Exception("email-already-in-use")

        var successCalled = false
        viewModel.register("existing@example.com", "password123") {
            successCalled = true
        }

        assertFalse(successCalled)
        assertEquals("Email is already registered.", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun register_invalidEmailFormat_setsErrorMessage() {
        coEvery { authRepository.register(any(), any()) } throws Exception("invalid-email format")

        var successCalled = false
        viewModel.register("bad-email", "password123") {
            successCalled = true
        }

        assertFalse(successCalled)
        assertEquals("Please enter a valid email address.", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun register_genericError_setsDefaultErrorMessage() {
        coEvery { authRepository.register(any(), any()) } throws Exception("Random error")

        var successCalled = false
        viewModel.register("new@example.com", "password123") {
            successCalled = true
        }

        assertFalse(successCalled)
        assertEquals("Registration failed. Please try again.", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun logout_callsRepositoryLogoutAndTriggersOnSuccess() {
        var successCalled = false
        viewModel.logout {
            successCalled = true
        }

        assertTrue(successCalled)
        verify { authRepository.logout() }
    }
}
