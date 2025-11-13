package com.example.benjamin_co_op_demo_2.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.benjamin_co_op_demo_2.data.ParkAsset
import com.example.benjamin_co_op_demo_2.data.ParksRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// ParksViewModel holds the UI state for the search screen and talks to the repository.
class ParksViewModel(private val repo: ParksRepository = ParksRepository()) : ViewModel() {
    // uiState is observed by Compose; when we change it, the UI updates automatically.
    var uiState by mutableStateOf(UiState())
        private set

    // All the data the screen needs in one place.
    data class UiState(
        val query: String = "",
        val loading: Boolean = false,
        val error: String? = null,
        val results: List<ParkAsset> = emptyList()
    )

    private var searchJob: Job? = null


    fun onQueryChange(newValue: String) {
        uiState = uiState.copy(query = newValue, error = null)
    }

    // Starts a search.
    fun search() {
        val q = uiState.query.trim()
        if (q.isEmpty()) {
            // If there is no text, clear the results and do nothing.
            uiState = uiState.copy(results = emptyList(), error = null)
            return
        }
        // Cancel any previous search to avoid overlapping work.
        searchJob?.cancel()
        uiState = uiState.copy(loading = true, error = null)
        searchJob = viewModelScope.launch {
            val res = repo.searchByName(q)
            uiState = if (res.isSuccess) {
                uiState.copy(loading = false, results = res.getOrDefault(emptyList()))
            } else {
                uiState.copy(loading = false, error = res.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }
}
