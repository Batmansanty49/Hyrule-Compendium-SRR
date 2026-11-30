package com.example.hyrulecompendiumsrr.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hyrulecompendiumsrr.R
import com.example.hyrulecompendiumsrr.data.model.CompendiumEntry
import com.example.hyrulecompendiumsrr.data.remote.RetrofitClient
import com.example.hyrulecompendiumsrr.data.remote.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

data class QuizState(
    val targetEntry: CompendiumEntry,
    val options: List<CompendiumEntry>,
    val selectedOptionId: Int? = null,
    val streak: Int = 0
)

class CompendiumViewModel : ViewModel() {

    private val _allEntriesState = MutableStateFlow<UiState<List<CompendiumEntry>>>(UiState.Loading)
    val allEntriesState: StateFlow<UiState<List<CompendiumEntry>>> = _allEntriesState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _filteredEntries = MutableStateFlow<List<CompendiumEntry>>(emptyList())
    val filteredEntries: StateFlow<List<CompendiumEntry>> = _filteredEntries.asStateFlow()

    private val _randomCarousel = MutableStateFlow<List<CompendiumEntry>>(emptyList())
    val randomCarousel: StateFlow<List<CompendiumEntry>> = _randomCarousel.asStateFlow()

    private val _quizState = MutableStateFlow<QuizState?>(null)
    val quizState: StateFlow<QuizState?> = _quizState.asStateFlow()

    private val _selectedEntry = MutableStateFlow<CompendiumEntry?>(null)
    val selectedEntry: StateFlow<CompendiumEntry?> = _selectedEntry.asStateFlow()

    private var allEntries = listOf<CompendiumEntry>()

    init {
        loadAllCompendium()
    }

    fun loadAllCompendium() {
        viewModelScope.launch {
            _allEntriesState.value = UiState.Loading
            try {
                val response = RetrofitClient.api.getAllEntries()
                allEntries = response.data.sortedBy { it.name.lowercase() }
                _allEntriesState.value = UiState.Success(allEntries)
                updateFilteredEntries()
                shuffleCarousel()
                nextQuizRound()
            } catch (e: IOException) {
                _allEntriesState.value = UiState.Error(R.string.error_no_internet)
            } catch (e: Exception) {
                _allEntriesState.value = UiState.Error(R.string.error_generic)
            }
        }
    }

    fun selectEntry(entry: CompendiumEntry) {
        _selectedEntry.value = entry
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        updateFilteredEntries()
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        updateFilteredEntries()
    }

    fun onCategoryClick(category: String) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
        updateFilteredEntries()
    }

    fun shuffleCarousel() {
        if (allEntries.isNotEmpty()) {
            _randomCarousel.value = allEntries.shuffled().take(CAROUSEL_SIZE)
        }
    }

    fun submitQuizAnswer(optionId: Int) {
        val currentQuiz = _quizState.value ?: return
        if (currentQuiz.selectedOptionId != null) return

        val isCorrect = optionId == currentQuiz.targetEntry.id
        val newStreak = if (isCorrect) currentQuiz.streak + 1 else 0

        _quizState.value = currentQuiz.copy(
            selectedOptionId = optionId,
            streak = newStreak
        )
    }

    fun nextQuizRound() {
        if (allEntries.size < QUIZ_OPTIONS_COUNT) return
        val currentStreak = _quizState.value?.streak ?: 0
        val options = allEntries.shuffled().take(QUIZ_OPTIONS_COUNT)
        val target = options.random()

        _quizState.value = QuizState(
            targetEntry = target,
            options = options,
            selectedOptionId = null,
            streak = currentStreak
        )
    }

    private fun updateFilteredEntries() {
        val query = _searchQuery.value.lowercase()
        val category = _selectedCategory.value

        _filteredEntries.value = allEntries.filter { entry ->
            val matchesQuery = query.isBlank() || entry.name.lowercase().contains(query)
            val matchesCategory = category == null || entry.category.equals(category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
    }

    private companion object {
        const val CAROUSEL_SIZE = 5
        const val QUIZ_OPTIONS_COUNT = 4
    }
}