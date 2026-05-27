package com.github.slavikjunior.impl.data.service

import com.github.slavikjunior.impl.data.response.CourseResponse
import retrofit2.http.GET

internal interface CatalogService {

    @GET("/u/0/uc?id=15arTK7XT2b7Yv4BJsmDctA4Hg-BbS8-q&export=download")
    suspend fun loadCourses(): CourseResponse
}