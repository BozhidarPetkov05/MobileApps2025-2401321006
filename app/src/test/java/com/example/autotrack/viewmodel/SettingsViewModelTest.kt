package com.example.autotrack.viewmodel

import android.app.Application
import com.example.autotrack.data.repository.AuthRepository
import com.example.autotrack.datastore.PreferencesManager
import com.example.autotrack.util.MainDispatcherRule
import com.google.firebase.auth.FirebaseUser
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = mockk(relaxed = true)
    private val authRepository: AuthRepository = mockk(relaxed = true)
    private val preferencesManager: PreferencesManager = mockk(relaxed = true)

    private val themeModeFlow = MutableStateFlow("SYSTEM")
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        every { preferencesManager.themeMode } returns themeModeFlow

        viewModel = SettingsViewModel(
            application = application,
            authRepository = authRepository,
            preferencesManager = preferencesManager,
        )
    }

    @Test
    fun currentUser_returnsUserFromAuthRepository() {
        val mockUser: FirebaseUser = mockk()
        every { authRepository.getCurrentUser() } returns mockUser

        assertEquals(mockUser, viewModel.currentUser)
    }

    @Test
    fun themeMode_emitsFromPreferencesManager() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.themeMode.collect {} }
            themeModeFlow.value = "DARK"

            assertEquals("DARK", viewModel.themeMode.value)
        }
    }

    @Test
    fun setThemeMode_savesModeInPreferencesManager() {
        runTest {
            viewModel.setThemeMode("LIGHT")

            coVerify { preferencesManager.saveThemeMode("LIGHT") }
        }
    }

    @Test
    fun logout_callsAuthRepositoryLogoutAndTriggersCallback() {
        var callbackCalled = false
        viewModel.logout {
            callbackCalled = true
        }

        assertTrue(callbackCalled)
        verify { authRepository.logout() }
    }
}
