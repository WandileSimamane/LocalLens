package com.example.locallens.data.model
import com.google.gson.annotations.SerializedName

data class NewsResponse(
    val offset: Int,
    val number: Int,
    val available: Int,
    val news: List<Article>
)

