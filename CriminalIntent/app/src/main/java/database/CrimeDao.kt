package database

import androidx.room.Query
import com.example.criminalintent.Crime

interface CrimeDao {

    @Query("SELECT * FROM crime")
    suspend fun getCrimes(): List<Crime>

    @Query("SELECT * FROM crime where id")
}