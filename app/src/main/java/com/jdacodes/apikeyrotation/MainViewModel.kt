package com.jdacodes.apikeyrotation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(private val repository: MainRepository): ViewModel() {
    private val _plainKey = MutableStateFlow<String?>(null)
    val plainKey: StateFlow<String?> = _plainKey

    private val _decryptedKey = MutableStateFlow<String?>(null)
    val decryptedKey: StateFlow<String?> = _decryptedKey

    fun fetchNewApiKey() {
        viewModelScope.launch {
            val key = repository.fetchAndStoreApiKey()
            _plainKey.value = key
            _decryptedKey.value = repository.getStoredApiKey()
        }
    }

    fun loadStoredKey() {
        viewModelScope.launch {
            _decryptedKey.value = repository.getStoredApiKey()
        }
    }
}

class MainViewModelFactory(private val repository: MainRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(repository) as T
    }
}