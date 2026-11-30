package com.example.criminalintentpractice

import androidx.core.os.bundleOf
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.lifecycle.ViewModelProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class CrimeDetailFragmentTest {
    @Test fun editingTitleAndSolvedUpdatesCrime() {
        val crime = Crime(UUID.randomUUID(), "", Date(), isSolved = false)
        runBlocking { CrimeRepository.get().addCrime(crime) }

        launchFragmentInContainer<CrimeDetailFragment>(
            fragmentArgs = bundleOf("crimeId" to crime.id.toString()),
            themeResId = R.style.Theme_CriminalIntentPractice
        ).use { scenario ->
            lateinit var viewModel: CrimeDetailViewModel
            scenario.onFragment { fragment ->
                viewModel = ViewModelProvider(fragment)[CrimeDetailViewModel::class.java]
            }
            runBlocking { withTimeout(5_000) { viewModel.crime.filterNotNull().first() } }

            onView(withId(R.id.crime_title)).perform(replaceText("Missing lunch"))
            onView(withId(R.id.crime_solved)).perform(click())

            val updatedCrime = checkNotNull(viewModel.crime.value)
            assertEquals("Missing lunch", updatedCrime.title)
            assertTrue(updatedCrime.isSolved)
        }
    }
}
