package com.example.autotrack.data.repository

import com.example.autotrack.data.database.dao.ReminderDao
import com.example.autotrack.data.entity.Reminder
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ReminderRepositoryTest {

    private val reminderDao: ReminderDao = mockk(relaxed = true)
    private lateinit var reminderRepository: ReminderRepository

    private val testReminder = Reminder(
        id = 1,
        carId = 1,
        title = "Annual Inspection",
        dueDate = 1710000000000L,
        dueMileage = 45000,
        isCompleted = false
    )

    @Before
    fun setUp() {
        reminderRepository = ReminderRepository(reminderDao)
    }

    @Test
    fun getRemindersForCar_delegatesToReminderDao() {
        runTest {
            every { reminderDao.getRemindersForCar(1) } returns flowOf(listOf(testReminder))

            val result = reminderRepository.getRemindersForCar(1).first()

            assertEquals(listOf(testReminder), result)
            verify { reminderDao.getRemindersForCar(1) }
        }
    }

    @Test
    fun getReminderById_delegatesToReminderDao() {
        runTest {
            coEvery { reminderDao.getReminderById(1) } returns testReminder

            val result = reminderRepository.getReminderById(1)

            assertEquals(testReminder, result)
            coVerify { reminderDao.getReminderById(1) }
        }
    }

    @Test
    fun getActiveReminders_delegatesToReminderDao() {
        runTest {
            every { reminderDao.getActiveReminders() } returns flowOf(listOf(testReminder))

            val result = reminderRepository.getActiveReminders().first()

            assertEquals(listOf(testReminder), result)
            verify { reminderDao.getActiveReminders() }
        }
    }

    @Test
    fun insertReminder_delegatesToReminderDao() {
        runTest {
            reminderRepository.insertReminder(testReminder)

            coVerify { reminderDao.insertReminder(testReminder) }
        }
    }

    @Test
    fun updateReminder_delegatesToReminderDao() {
        runTest {
            reminderRepository.updateReminder(testReminder)

            coVerify { reminderDao.updateReminder(testReminder) }
        }
    }

    @Test
    fun deleteReminder_delegatesToReminderDao() {
        runTest {
            reminderRepository.deleteReminder(testReminder)

            coVerify { reminderDao.deleteReminder(testReminder) }
        }
    }
}
