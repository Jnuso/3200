package com.example.criminalintentpractice

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class CrimeDetailViewModel : ViewModel() {
    enum class DeleteState { IDLE, DELETING, DELETED, FAILED }

    private val repository = CrimeRepository.get()
    private val _crime = MutableStateFlow<Crime?>(null)
    val crime = _crime.asStateFlow()
    private val _deleteState = MutableStateFlow(DeleteState.IDLE)
    val deleteState = _deleteState.asStateFlow()

    fun load(id: UUID) {
        if (_crime.value != null) return
        viewModelScope.launch { _crime.value = repository.getCrime(id) }
    }

    fun update(transform: (Crime) -> Crime) {
        _crime.value = _crime.value?.let(transform)
    }

    fun deleteCrime() {
        if (_deleteState.value != DeleteState.IDLE) return
        val currentCrime = _crime.value ?: return
        _deleteState.value = DeleteState.DELETING

        viewModelScope.launch {
            try {
                repository.deleteCrime(currentCrime)
                _crime.value = null
                _deleteState.value = DeleteState.DELETED
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.e("CrimeDetailViewModel", "Could not delete crime", failure)
                _deleteState.value = DeleteState.FAILED
            }
        }
    }

    fun acknowledgeDeleteFailure() {
        if (_deleteState.value == DeleteState.FAILED) {
            _deleteState.value = DeleteState.IDLE
        }
    }

    override fun onCleared() {
        val current = _crime.value ?: return
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch { repository.updateCrime(current) }
    }
}
