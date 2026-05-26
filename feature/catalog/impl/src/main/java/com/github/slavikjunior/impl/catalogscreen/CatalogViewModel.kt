package com.github.slavikjunior.impl.catalogscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.slavikjunior.api.domain.usecase.LoadCoursesFromServerUseCase
import com.github.slavikjunior.api.domain.usecase.ToggleFavoriteCourseUseCase
import com.github.slavikjunior.common.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

internal class CatalogViewModel
@Inject constructor(
    private val loadCoursesFromServerUseCase: LoadCoursesFromServerUseCase,
    private val toggleFavoriteCourseUseCase: ToggleFavoriteCourseUseCase,
) : ViewModel() {

    private var loadJob: Job? = null
    private var allCourses: List<CatalogUiStateCourseItem> = emptyList()
    private var searchQuery: String = ""

    private val _uiState = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadCourses()
    }

    fun reduce(event: CatalogUIStateEvent) {
        when (event) {
            is CatalogUIStateEvent.GetCourseDetail -> {}
            is CatalogUIStateEvent.SearchCourses -> onSearch(event)
            is CatalogUIStateEvent.ToggleFavoriteCourse -> onToggleFavorite(event)
            CatalogUIStateEvent.SortCourses -> {}
        }
    }

    private fun loadCourses() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = CatalogUiState.Loading
            loadCoursesFromServerUseCase()
                .collect { result ->
                    when (result) {
                        is Result.Success -> {
                            allCourses = result.data.map { it.toCatalogUiStateCourseItem() }
                            _uiState.value = CatalogUiState.Success(filteredCourses())
                        }
                        is Result.Error -> {
                            _uiState.value = CatalogUiState.Error(
                                result.exception.message ?: MSG_UNKNOWN_ERROR
                            )
                        }
                        Result.Loading -> {}
                    }
                }
        }
    }

    private fun onSearch(event: CatalogUIStateEvent.SearchCourses) {
        searchQuery = event.query
        _uiState.update { state ->
            if (state is CatalogUiState.Success) state.copy(items = filteredCourses())
            else state
        }
    }

    private fun onToggleFavorite(event: CatalogUIStateEvent.ToggleFavoriteCourse) {
        val courseId = event.courseID.value
        toggleCourseInMemory(courseId)

        viewModelScope.launch {
            val result = toggleFavoriteCourseUseCase(event.courseID)
            if (result is Result.Error) {
                toggleCourseInMemory(courseId)
            }
        }
    }

    private fun toggleCourseInMemory(courseId: String) {
        allCourses = allCourses.map { item ->
            if (item.id == courseId) item.copy(hasLike = !item.hasLike) else item
        }
        _uiState.update { state ->
            if (state is CatalogUiState.Success) state.copy(items = filteredCourses())
            else state
        }
    }

    private fun filteredCourses(): List<CatalogUiStateCourseItem> {
        return if (searchQuery.isBlank()) allCourses
        else allCourses.filter { course ->
            course.title.contains(searchQuery, ignoreCase = true) ||
                course.text.contains(searchQuery, ignoreCase = true)
        }
    }

    override fun onCleared() {
        loadJob?.cancel(CancellationException("$TAG onCleared"))
        super.onCleared()
    }

    private companion object {
        const val TAG = "CatalogViewModel"
        const val MSG_UNKNOWN_ERROR = "Неизвестная ошибка"
    }
}
