package com.github.slavikjunior.impl.catalogscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.github.slavikjunior.api.domain.model.ID
import com.github.slavikjunior.api.domain.model.Price
import com.github.slavikjunior.designsystem.CoursesColors
import com.github.slavikjunior.designsystem.CoursesColors.fieldBackground
import com.github.slavikjunior.designsystem.CoursesDimens
import com.github.slavikjunior.designsystem.CoursesShapes
import com.github.slavikjunior.designsystem.CoursesTypography
import com.github.slavikjunior.impl.R

@Composable
internal fun CatalogScreen(viewModelFactory: ViewModelProvider.Factory) {
    val viewModel = viewModel<CatalogViewModel>(factory = viewModelFactory)
    val uiState by viewModel.uiState.collectAsState()

    CatalogScreenContent(
        uiState = uiState,
        onEvent = viewModel::reduce,
    )
}

@Composable
private fun CatalogScreenContent(
    uiState: CatalogUiState,
    onEvent: (CatalogUIStateEvent) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CoursesColors.background,
        bottomBar = { CatalogBottomNavBar() },
    ) { paddingValues ->
        when (uiState) {
            is CatalogUiState.Success -> CatalogUiStateSuccessContent(uiState, onEvent, paddingValues)
            is CatalogUiState.Error -> CatalogUiStateErrorContent(uiState.message, paddingValues)
            CatalogUiState.Loading -> CatalogUiStateLoadingContent(paddingValues)
        }
    }
}

@Composable
private fun CatalogUiStateSuccessContent(
    uiState: CatalogUiState.Success,
    onEvent: (CatalogUIStateEvent) -> Unit,
    paddingValues: PaddingValues,
) {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = CoursesDimens.screenHorizontalPadding,
                    vertical = CoursesDimens.spacing12,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CatalogSearchBar(
                query = searchQuery,
                onQueryChange = { query ->
                    searchQuery = query
                    onEvent(CatalogUIStateEvent.SearchCourses(query))
                },
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(CoursesDimens.spacing12))
            CatalogFilterButton()
        }

        Text(
            text = stringResource(R.string.catalog_sort_by_date),
            color = CoursesColors.primary,
            fontSize = 13.sp,
            modifier = Modifier.padding(
                horizontal = CoursesDimens.screenHorizontalPadding,
                vertical = CoursesDimens.spacing4,
            ),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = CoursesDimens.screenHorizontalPadding,
                vertical = CoursesDimens.spacing12,
            ),
            verticalArrangement = Arrangement.spacedBy(CoursesDimens.spacing16),
        ) {
            items(uiState.items, key = { it.id }) { course ->
                CourseCard(
                    course = course,
                    onToggleFavorite = {
                        onEvent(CatalogUIStateEvent.ToggleFavoriteCourse(ID(course.id)))
                    },
                )
            }
        }
    }
}

@Composable
private fun CatalogUiStateErrorContent(message: String, paddingValues: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.catalog_error_title),
                style = CoursesTypography.courseTitle,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(CoursesDimens.spacing8))
            Text(
                text = message,
                color = CoursesColors.placeholder,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = CoursesDimens.screenHorizontalPadding),
            )
        }
    }
}

@Composable
private fun CatalogUiStateLoadingContent(paddingValues: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = CoursesColors.primary)
    }
}

@Composable
private fun CatalogSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        shape = CoursesShapes.textField,
        placeholder = {
            Text(
                text = stringResource(R.string.catalog_search_placeholder),
                color = CoursesColors.placeholder,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = CoursesColors.placeholder,
            )
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CoursesColors.fieldBackground,
            unfocusedContainerColor = CoursesColors.fieldBackground,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            cursorColor = CoursesColors.primary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
    )
}

@Composable
private fun CatalogFilterButton() {
    Box(
        modifier = Modifier
            .size(CoursesDimens.buttonHeight)
            .background(CoursesColors.fieldBackground, CoursesShapes.textField),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.FilterList,
            contentDescription = stringResource(R.string.catalog_cd_filter),
            tint = Color.White,
        )
    }
}

@Composable
private fun CourseCard(
    course: CatalogUiStateCourseItem,
    onToggleFavorite: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CoursesColors.cardBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(CoursesDimens.imageHeight),
        ) {
            if (course.imageUrl != null) {
                AsyncImage(
                    model = course.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(fieldBackground)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(CoursesDimens.spacing8),
                horizontalArrangement = Arrangement.spacedBy(CoursesDimens.spacing4),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .background(Color(0x32333A4D), RoundedCornerShape(20.dp))
                        .padding(horizontal = CoursesDimens.spacing8, vertical = CoursesDimens.spacing4),
                    horizontalArrangement = Arrangement.spacedBy(CoursesDimens.spacing4),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.star),
                        contentDescription = stringResource(R.string.catalog_cd_rating),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "%.1f".format(course.rate),
                        color = Color.White,
                        fontSize = 12.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .background(Color(0x32333A4D), RoundedCornerShape(20.dp))
                        .padding(horizontal = CoursesDimens.spacing8, vertical = CoursesDimens.spacing4),
                ) {
                    Text(
                        text = course.startDate,
                        color = Color.White,
                        fontSize = 12.sp,
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.align(Alignment.TopEnd),
            ) {
                Icon(
                    imageVector = if (course.hasLike) Icons.Default.Bookmark
                    else Icons.Default.BookmarkBorder,
                    contentDescription = stringResource(R.string.catalog_cd_favorite),
                    tint = if (course.hasLike) CoursesColors.primary else Color.White,
                )
            }
        }

        Column(
            modifier = Modifier.padding(CoursesDimens.spacing16),
        ) {
            Text(
                text = course.title,
                style = CoursesTypography.courseTitle,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(CoursesDimens.spacing8))

            Text(
                text = course.text,
                color = CoursesColors.placeholder,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(CoursesDimens.spacing12))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = course.price.display(),
                    style = CoursesTypography.coursePrice,
                    color = Color.White,
                )
                Text(
                    text = stringResource(R.string.catalog_details_link),
                    style = CoursesTypography.detailsLink,
                    color = CoursesColors.primary,
                )
            }
        }
    }
}

@Composable
private fun CatalogBottomNavBar() {
    NavigationBar(containerColor = CoursesColors.background) {
        NavigationBarItem(
            selected = true,
            onClick = {},
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = stringResource(R.string.catalog_nav_home),
                )
            },
            label = { Text(stringResource(R.string.catalog_nav_home)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = Color.White,
                indicatorColor = CoursesColors.primary.copy(alpha = 0.15f),
                unselectedIconColor = CoursesColors.placeholder,
                unselectedTextColor = CoursesColors.placeholder,
            ),
        )
        NavigationBarItem(
            selected = false,
            onClick = {},
            icon = {
                Icon(
                    imageVector = Icons.Default.BookmarkBorder,
                    contentDescription = stringResource(R.string.catalog_nav_favorites),
                )
            },
            label = { Text(stringResource(R.string.catalog_nav_favorites)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = Color.White,
                indicatorColor = CoursesColors.primary.copy(alpha = 0.15f),
                unselectedIconColor = CoursesColors.placeholder,
                unselectedTextColor = CoursesColors.placeholder,
            ),
        )
        NavigationBarItem(
            selected = false,
            onClick = {},
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.catalog_nav_account),
                )
            },
            label = { Text(stringResource(R.string.catalog_nav_account)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = Color.White,
                indicatorColor = CoursesColors.primary.copy(alpha = 0.15f),
                unselectedIconColor = CoursesColors.placeholder,
                unselectedTextColor = CoursesColors.placeholder,
            ),
        )
    }
}

@Composable
@Preview
private fun CatalogScreenSuccessContentPreview() = CatalogScreenContent(
    uiState = CatalogUiState.Success(
        items = listOf(
            CatalogUiStateCourseItem(
                id = "1234",
                title = "Kotlin для Джавистов",
                text = "Самый лучший курс",
                price = Price(firstPart = 1000, secondPart = 0),
                rate = 4.5f,
                startDate = "20.02.2026",
                hasLike = true,
                publishDate = "20.01.2026"
            ),
            CatalogUiStateCourseItem(
                id = "5678",
                title = "ML для начинающих",
                text = "Самый легкий курс, Самый легкий курс, Самый легкий курс, Самый легкий курс, Самый легкий курс, Самый легкий курс, ",
                price = Price(firstPart = 1000, secondPart = 0),
                rate = 4.2f,
                startDate = "20.02.2024",
                hasLike = false,
                publishDate = "20.01.2024"
            ),
            CatalogUiStateCourseItem(
                id = "911",
                title = "Kotlin для Джавистов",
                text = "Самый лучший курс",
                price = Price(firstPart = 1000, secondPart = 0),
                rate = 4.5f,
                startDate = "20.02.2026",
                hasLike = true,
                publishDate = "20.01.2026"
            )
        )
    ),
    onEvent = {}
)