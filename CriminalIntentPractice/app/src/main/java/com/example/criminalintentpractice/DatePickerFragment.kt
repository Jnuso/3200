package com.example.criminalintentpractice

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import java.util.Calendar

class DatePickerFragment : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val calendar = Calendar.getInstance().apply { timeInMillis = requireArguments().getLong("crimeDate") }
        return DatePickerDialog(requireContext(), { _, year, month, day ->
            calendar.set(year, month, day)
            setFragmentResult(REQUEST_KEY, bundleOf(DATE_KEY to calendar.timeInMillis))
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
    }
    companion object {
        const val REQUEST_KEY = "date_request"
        const val DATE_KEY = "date_result"
    }
}
