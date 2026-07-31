package com.example.locallens.data.model

data class Country(
    val code: String,
    val name: String
)

val supportedCountries = listOf(
    Country("za", "South Africa"),
    Country("us", "United States"),
    Country("gb", "United Kingdom"),
    Country("au", "Australia"),
    Country("ca", "Canada")
)