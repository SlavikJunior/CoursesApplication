package com.github.slavikjunior.impl.favoritesscreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.slavikjunior.api.domain.model.ID
import com.github.slavikjunior.designsystem.CoursesColors
import com.github.slavikjunior.designsystem.CoursesDimens
import com.github.slavikjunior.designsystem.CoursesTypography
import com.github.slavikjunior.impl.R
import com.github.slavikjunior.impl.catalogscreen.BottomNavTab
import com.github.slavikjunior.impl.catalogscreen.BottomNavBar
import com.github.slavikjunior.impl.catalogscreen.CatalogUiState
import com.github.slavikjunior.impl.ui.CourseCard

@Composable
internal fun FavoritesScreen(viewModelFactory: ViewModelProvider.Factory) {
    val viewModel = viewModel<FavoritesViewModel>(factory = viewModelFactory)
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CoursesColors.background,
        bottomBar = {
            BottomNavBar(
                selectedTab = BottomNavTab.FAVORITES,
                onHomeClick = { viewModel.reduce(FavoritesUIStateEvent.NavigateToHome) },
                onAccountClick = { viewModel.reduce(FavoritesUIStateEvent.NavigateToAccount) },
            )
        },
    ) { paddingValues ->
        when (uiState) {
            is CatalogUiState.Success -> FavoritesSuccessContent(
                uiState = uiState as CatalogUiState.Success,
                paddingValues = paddingValues,
                onToggleFavorite = { courseId ->
                    viewModel.reduce(FavoritesUIStateEvent.ToggleFavoriteCourse(ID(courseId)))
                },
            )
            is CatalogUiState.Error -> FavoritesErrorContent(
                message = (uiState as CatalogUiState.Error).message,
                paddingValues = paddingValues,
            )
            CatalogUiState.Loading -> FavoritesLoadingContent(paddingValues)
        }
    }
}

@Composable
private fun FavoritesSuccessContent(
    uiState: CatalogUiState.Success,
    paddingValues: PaddingValues,
    onToggleFavorite: (String) -> Unit,
) {
    if (uiState.items.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.favorites_empty_title),
                    style = CoursesTypography.courseTitle,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(CoursesDimens.spacing8))
                Text(
                    text = stringResource(R.string.favorites_empty_subtitle),
                    color = CoursesColors.placeholder,
                    textAlign = TextAlign.Center,
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                horizontal = CoursesDimens.screenHorizontalPadding,
                vertical = CoursesDimens.spacing12,
            ),
            verticalArrangement = Arrangement.spacedBy(CoursesDimens.spacing16),
        ) {
            items(uiState.items, key = { it.id }) { course ->
                CourseCard(
                    course = course,
                    onToggleFavorite = { onToggleFavorite(course.id) },
                )
            }
        }
    }
}

@Composable
private fun FavoritesErrorContent(message: String, paddingValues: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            color = CoursesColors.placeholder,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = CoursesDimens.screenHorizontalPadding),
        )
    }
}

@Composable
private fun FavoritesLoadingContent(paddingValues: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = CoursesColors.primary)
    }
}
