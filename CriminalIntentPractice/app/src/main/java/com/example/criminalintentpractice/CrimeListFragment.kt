package com.example.criminalintentpractice

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import com.example.criminalintentpractice.databinding.FragmentCrimeListBinding
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID

class CrimeListFragment : Fragment() {
    private var _binding: FragmentCrimeListBinding? = null
    private val binding get() = checkNotNull(_binding)
    private val crimeListViewModel: CrimeListViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCrimeListBinding.inflate(inflater, container, false)
        binding.crimeRecyclerView.layoutManager = LinearLayoutManager(context)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.fragment_crime_list, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                if (menuItem.itemId != R.id.new_crime) return false

                showNewCrime(menuItem)
                return true
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                crimeListViewModel.crimes.collect { crimes ->
                    binding.crimeRecyclerView.adapter = CrimeListAdapter(crimes) { crime ->
                        showCrimeDetail(crime.id)
                    }
                }
            }
        }
    }

    private fun showNewCrime(menuItem: MenuItem) {
        menuItem.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val crime = Crime(UUID.randomUUID(), "", Date(), isSolved = false)
                crimeListViewModel.addCrime(crime)
                if (findNavController().currentDestination?.id == R.id.crimeListFragment) {
                    showCrimeDetail(crime.id)
                }
            } finally {
                menuItem.isEnabled = true
            }
        }
    }

    private fun showCrimeDetail(crimeId: UUID) {
        findNavController().navigate(R.id.showCrimeDetail, bundleOf("crimeId" to crimeId.toString()))
    }

    override fun onDestroyView() {
        binding.crimeRecyclerView.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
