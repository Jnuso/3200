package com.example.criminalintentpractice

import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.criminalintentpractice.databinding.ListItemCrimeBinding
import com.example.criminalintentpractice.databinding.ListItemCrimePoliceBinding

private const val NORMAL = 0
private const val REQUIRES_POLICE = 1

abstract class CrimeHolder(view: View) : RecyclerView.ViewHolder(view) {
    abstract fun bind(crime: Crime)
}

private class NormalCrimeHolder(private val binding: ListItemCrimeBinding, private val onClick: (Crime) -> Unit) : CrimeHolder(binding.root) {
    override fun bind(crime: Crime) {
        binding.crimeTitle.text = crime.title
        binding.crimeDate.text = DateFormat.getLongDateFormat(binding.root.context).format(crime.date)
        binding.crimeSolved.visibility = if (crime.isSolved) View.VISIBLE else View.GONE
        binding.root.setOnClickListener {
            onClick(crime)
        }
    }
}

private class PoliceCrimeHolder(private val binding: ListItemCrimePoliceBinding) : CrimeHolder(binding.root) {
    override fun bind(crime: Crime) {
        binding.crimeTitle.text = crime.title
        binding.contactPolice.setOnClickListener {
            Toast.makeText(binding.root.context, R.string.contact_police_message, Toast.LENGTH_SHORT).show()
        }
    }
}

class CrimeListAdapter(private val crimes: List<Crime>, private val onClick: (Crime) -> Unit) : RecyclerView.Adapter<CrimeHolder>() {
    // Chapter 10 optional police rows are disabled so every crime uses the standard row.
    // override fun getItemViewType(position: Int): Int =
    //     if (crimes[position].requiresPolice) REQUIRES_POLICE else NORMAL

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CrimeHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == REQUIRES_POLICE) {
            PoliceCrimeHolder(ListItemCrimePoliceBinding.inflate(inflater, parent, false))
        } else {
            NormalCrimeHolder(ListItemCrimeBinding.inflate(inflater, parent, false), onClick)
        }
    }

    override fun onBindViewHolder(holder: CrimeHolder, position: Int) = holder.bind(crimes[position])
    override fun getItemCount() = crimes.size
}
