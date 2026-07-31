package com.example.locallens.data.model

import com.google.gson.annotations.SerializedName

data class Article(
    val id: Int,
    val title: String,
    val summary: String?,
    val image: String?,
    val url: String,
    @SerializedName("publish_date") val publishDate: String?,
    val author: String?,
    @SerializedName("source_country") val sourceCountry: String?,
    val category: String?
)