package com.github.slavikjunior.impl.accountscreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.github.slavikjunior.designsystem.CoursesColors
import com.github.slavikjunior.impl.R
import com.github.slavikjunior.impl.catalogscreen.BottomNavBar
import com.github.slavikjunior.impl.catalogscreen.BottomNavTab

@Composable
internal fun AccountScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToFavorites: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CoursesColors.background,
        bottomBar = {
            BottomNavBar(
                selectedTab = BottomNavTab.ACCOUNT,
                onHomeClick = onNavigateToHome,
                onFavoritesClick = onNavigateToFavorites,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.account_stub_text),
                color = Color.White,
            )
        }
    }
}
