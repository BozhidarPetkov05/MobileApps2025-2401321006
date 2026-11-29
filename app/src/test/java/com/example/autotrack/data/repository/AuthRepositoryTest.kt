package com.example.autotrack.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {

    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)
    private lateinit var authRepository: AuthRepository

    @Before
    fun setUp() {
        authRepository = AuthRepository(firebaseAuth)
    }

    @Test
    fun getCurrentUser_returnsCurrentUserFromFirebaseAuth() {
        val mockUser: FirebaseUser = mockk()
        every { firebaseAuth.currentUser } returns mockUser

        val user = authRepository.getCurrentUser()

        assertEquals(mockUser, user)
        verify { firebaseAuth.currentUser }
    }

    @Test
    fun logout_callsSignOutOnFirebaseAuth() {
        authRepository.logout()

        verify { firebaseAuth.signOut() }
    }

    @Test
    fun login_callsSignInWithEmailAndPasswordAndReturnsResult() {
        runTest {
            val mockTask: Task<AuthResult> = mockk()
            val mockAuthResult: AuthResult = mockk()

            every { firebaseAuth.signInWithEmailAndPassword("test@example.com", "password") } returns mockTask
            every { mockTask.isComplete } returns true
            every { mockTask.isCanceled } returns false
            every { mockTask.getException() } returns null
            every { mockTask.getResult() } returns mockAuthResult

            val result = authRepository.login("test@example.com", "password")

            assertEquals(mockAuthResult, result)
            verify { firebaseAuth.signInWithEmailAndPassword("test@example.com", "password") }
        }
    }

    @Test
    fun register_callsCreateUserWithEmailAndPasswordAndReturnsResult() {
        runTest {
            val mockTask: Task<AuthResult> = mockk()
            val mockAuthResult: AuthResult = mockk()

            every { firebaseAuth.createUserWithEmailAndPassword("test@example.com", "password") } returns mockTask
            every { mockTask.isComplete } returns true
            every { mockTask.isCanceled } returns false
            every { mockTask.getException() } returns null
            every { mockTask.getResult() } returns mockAuthResult

            val result = authRepository.register("test@example.com", "password")

            assertEquals(mockAuthResult, result)
            verify { firebaseAuth.createUserWithEmailAndPassword("test@example.com", "password") }
        }
    }
}
