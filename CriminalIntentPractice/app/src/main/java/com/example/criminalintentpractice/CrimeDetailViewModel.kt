package com.example.criminalintentpractice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class CrimeDetailViewModel : ViewModel() {
    private val repository = CrimeRepository.get()
    private val _crime = MutableStateFlow<Crime?>(null)
    val crime = _crime.asStateFlow()

    fun load(id: UUID) {
        if (_crime.value != null) return
        viewModelScope.launch { _crime.value = repository.getCrime(id) }
    }

    fun update(transform: (Crime) -> Crime) {
        _crime.value = _crime.value?.let(transform)
    }

    override fun onCleared() {
        val current = _crime.value ?: return
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch { repository.updateCrime(current) }
    }
}
