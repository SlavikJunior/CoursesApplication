package com.github.slavikjunior.designsystem

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object CoursesTypography {
    val screenTitle = TextStyle(
        fontSize = 28.sp,
        lineHeight = 36.sp,
    )
    val fieldLabel = TextStyle(
        fontSize = 16.sp,
        lineHeight = 18.sp,
    )
    val button = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
    )
    val courseTitle = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 22.sp,
    )
    val coursePrice = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
    )
    val detailsLink = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )
}
