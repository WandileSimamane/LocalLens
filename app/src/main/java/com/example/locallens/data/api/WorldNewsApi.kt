package com.example.locallens.data.api

import com.example.locallens.data.model.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query
import com.example.locallens.BuildConfig

interface WorldNewsApi {
    @GET("search-news")
    suspend fun getNews(
        @Query("source-country") country: String,
        @Query("language") language: String = "en",
        @Query("earliest-publish-date") earliestPublishDate: String,
        @Query("offset") offset: Int,
        @Query("number") number: Int = ApiConstants.DEFAULT_PAGE_SIZE,
        @Query("api-key") apiKey: String = BuildConfig.WORLD_NEWS_API_KEY
    ): NewsResponse
}