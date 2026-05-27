package com.github.slavikjunior.impl.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.github.slavikjunior.designsystem.CoursesColors
import com.github.slavikjunior.designsystem.CoursesColors.fieldBackground
import com.github.slavikjunior.designsystem.CoursesDimens
import com.github.slavikjunior.designsystem.CoursesTypography
import com.github.slavikjunior.impl.R
import com.github.slavikjunior.impl.catalogscreen.CatalogUiStateCourseItem

@Composable
internal fun CourseCard(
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
