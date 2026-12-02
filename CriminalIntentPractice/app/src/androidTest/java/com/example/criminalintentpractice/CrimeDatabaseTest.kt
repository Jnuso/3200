package com.example.criminalintentpractice

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.criminalintentpractice.database.CrimeDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class CrimeDatabaseTest {
    @Test fun emptyDatabaseCanAddFindAndDeleteCrimes() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CrimeDatabase::class.java
        ).build()
        try {
            val dao = database.crimeDao()
            val crime = Crime(UUID.randomUUID(), "", Date(), isSolved = false)
            val otherCrime = Crime(UUID.randomUUID(), "Missing lunch", Date(), isSolved = false)
            assertTrue(dao.getCrimes().first().isEmpty())

            dao.addCrime(crime)

            assertEquals(crime, dao.getCrime(crime.id))
            assertEquals(listOf(crime), dao.getCrimes().first())

            dao.addCrime(otherCrime)
            dao.deleteCrime(crime.copy(title = "Unsaved edit"))

            assertNull(dao.getCrime(crime.id))
            assertEquals(listOf(otherCrime), dao.getCrimes().first())
        } finally {
            database.close()
        }
    }
}
