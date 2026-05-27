package com.github.slavikjunior.impl.favoritesscreen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arttttt.nav3router.Router
import com.github.slavikjunior.api.domain.usecase.LoadFavoritesUseCase
import com.github.slavikjunior.api.domain.usecase.ToggleFavoriteCourseUseCase
import com.github.slavikjunior.api.route.AccountRoute
import com.github.slavikjunior.api.route.CatalogRoute
import com.github.slavikjunior.common.Result
import com.github.slavikjunior.impl.catalogscreen.CatalogUiState
import com.github.slavikjunior.impl.catalogscreen.toCatalogUiStateCourseItem
import com.github.slavikjunior.navigation.Route
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

internal class FavoritesViewModel
@Inject constructor(
    private val loadFavoritesUseCase: LoadFavoritesUseCase,
    private val toggleFavoriteCourseUseCase: ToggleFavoriteCourseUseCase,
    private val router: Router<Route>,
) : ViewModel() {

    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    fun reduce(event: FavoritesUIStateEvent) {
        when (event) {
            is FavoritesUIStateEvent.ToggleFavoriteCourse -> onToggleFavorite(event)
            FavoritesUIStateEvent.NavigateToHome -> router.replaceCurrent(CatalogRoute)
            FavoritesUIStateEvent.NavigateToAccount -> router.replaceCurrent(AccountRoute)
        }
    }

    private fun loadFavorites() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = CatalogUiState.Loading
            loadFavoritesUseCase()
                .collect { result ->
                    when (result) {
                        is Result.Success -> {
                            val items = result.data.map { it.toCatalogUiStateCourseItem() }
                            _uiState.value = CatalogUiState.Success(items)
                        }
                        is Result.Error -> {
                            Log.e(TAG, "loadFavorites ex: $result")
                            _uiState.value = CatalogUiState.Error(
                                result.exception.message ?: MSG_UNKNOWN_ERROR
                            )
                        }
                        Result.Loading -> {}
                    }
                }
        }
    }

    private fun onToggleFavorite(event: FavoritesUIStateEvent.ToggleFavoriteCourse) {
        viewModelScope.launch {
            toggleFavoriteCourseUseCase(event.courseID)
        }
    }

    override fun onCleared() {
        loadJob?.cancel(CancellationException("$TAG onCleared"))
        super.onCleared()
    }

    private companion object {
        const val TAG = "FavoritesViewModel"
        const val MSG_UNKNOWN_ERROR = "Неизвестная ошибка"
    }
}
