package com.github.slavikjunior.impl.catalogscreen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arttttt.nav3router.Router
import com.github.slavikjunior.api.domain.usecase.LoadCoursesFromServerUseCase
import com.github.slavikjunior.api.domain.usecase.ToggleFavoriteCourseUseCase
import com.github.slavikjunior.api.route.AccountRoute
import com.github.slavikjunior.api.route.FavoritesRoute
import com.github.slavikjunior.common.Result
import com.github.slavikjunior.navigation.Route
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

internal class CatalogViewModel
@Inject constructor(
    private val loadCoursesFromServerUseCase: LoadCoursesFromServerUseCase,
    private val toggleFavoriteCourseUseCase: ToggleFavoriteCourseUseCase,
    private val router: Router<Route>,
) : ViewModel() {

    private var loadJob: Job? = null
    private var allCourses: List<CatalogUiStateCourseItem> = emptyList()
    private var searchQuery: String = ""
    private var isSortedByDate: Boolean = false

    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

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
            CatalogUIStateEvent.SortCourses -> onSortCourses()
            CatalogUIStateEvent.NavigateToFavorites -> router.replaceCurrent(FavoritesRoute)
            CatalogUIStateEvent.NavigateToAccount -> router.replaceCurrent(AccountRoute)
        }
    }

    private fun onSortCourses() {
        isSortedByDate = !isSortedByDate
        _uiState.update { state ->
            if (state is CatalogUiState.Success) state.copy(items = filteredCourses())
            else state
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
                            Log.e(TAG, "loadCourses ex: $result")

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
        viewModelScope.launch {
            toggleFavoriteCourseUseCase(event.courseID)
        }
    }

    private fun filteredCourses(): List<CatalogUiStateCourseItem> {
        val filtered = if (searchQuery.isBlank()) allCourses
        else allCourses.filter { course ->
            course.title.contains(searchQuery, ignoreCase = true) ||
                course.text.contains(searchQuery, ignoreCase = true)
        }
        return if (isSortedByDate) {
            filtered.sortedByDescending { parsePublishDate(it.publishDate) }
        } else {
            filtered
        }
    }

    private fun parsePublishDate(dateStr: String): LocalDate {
        return try {
            LocalDate.parse(dateStr, dateFormatter)
        } catch (e: Exception) {
            LocalDate.MIN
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
