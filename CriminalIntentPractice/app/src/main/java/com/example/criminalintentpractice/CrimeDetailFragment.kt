package com.example.criminalintentpractice

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.fragment.app.setFragmentResultListener
import androidx.navigation.fragment.findNavController
import androidx.core.os.bundleOf
import java.util.Date
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.criminalintentpractice.CrimeDetailViewModel.DeleteState
import com.example.criminalintentpractice.databinding.FragmentCrimeDetailBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.UUID

class CrimeDetailFragment : Fragment() {
    private var _binding: FragmentCrimeDetailBinding? = null
    private val binding get() = checkNotNull(_binding)
    private val viewModel: CrimeDetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.load(UUID.fromString(requireArguments().getString("crimeId")))
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCrimeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.crimeTitle.doOnTextChanged { text, _, _, _ -> viewModel.update { it.copy(title = text.toString()) } }
        binding.crimeSolved.setOnCheckedChangeListener { _, checked -> viewModel.update { it.copy(isSolved = checked) } }
        binding.crimeDate.setOnClickListener {
            viewModel.crime.value?.let { crime ->
                findNavController().navigate(R.id.selectDate, bundleOf("crimeDate" to crime.date.time))
            }
        }
        setFragmentResultListener(DatePickerFragment.REQUEST_KEY) { _, result ->
            viewModel.update { it.copy(date = Date(result.getLong(DatePickerFragment.DATE_KEY))) }
        }
        binding.deleteCrime.isEnabled = false
        binding.deleteCrime.setOnClickListener { viewModel.deleteCrime() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.crime.collect { crime ->
                    if (crime != null) {
                        if (binding.crimeTitle.text.toString() != crime.title) binding.crimeTitle.setText(crime.title)
                        binding.crimeDate.text = crime.date.toString()
                        binding.crimeSolved.isChecked = crime.isSolved
                    }
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                combine(viewModel.crime, viewModel.deleteState, ::Pair).collect { (crime, deleteState) ->
                    binding.deleteCrime.isEnabled = crime != null && deleteState == DeleteState.IDLE
                    binding.crimeDate.isEnabled = deleteState == DeleteState.IDLE
                    when (deleteState) {
                        DeleteState.DELETED -> findNavController().navigateUp()
                        DeleteState.FAILED -> {
                            Snackbar.make(binding.root, R.string.delete_crime_error, Snackbar.LENGTH_LONG).show()
                            viewModel.acknowledgeDeleteFailure()
                        }
                        DeleteState.IDLE, DeleteState.DELETING -> Unit
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
