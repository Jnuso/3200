package com.example.criminalintentpractice

import android.content.Context
import androidx.room.Room
import com.example.criminalintentpractice.database.CrimeDatabase
import java.util.UUID
import kotlinx.coroutines.flow.Flow

private const val DATABASE_NAME = "crime-database"

class CrimeRepository private constructor(context: Context) {
    private val database = Room.databaseBuilder(
        context.applicationContext, CrimeDatabase::class.java, DATABASE_NAME
    ).build()

    fun getCrimes(): Flow<List<Crime>> = database.crimeDao().getCrimes()
    suspend fun getCrime(id: UUID): Crime? = database.crimeDao().getCrime(id)

    suspend fun updateCrime(crime: Crime) = database.crimeDao().updateCrime(crime)
    suspend fun addCrime(crime: Crime) = database.crimeDao().addCrime(crime)
    suspend fun deleteCrime(crime: Crime) = database.crimeDao().deleteCrime(crime)

    companion object {
        private var instance: CrimeRepository? = null

        fun initialize(context: Context) {
            if (instance == null) instance = CrimeRepository(context)
        }

        fun get(): CrimeRepository = checkNotNull(instance) {
            "CrimeRepository must be initialized"
        }
    }
}
