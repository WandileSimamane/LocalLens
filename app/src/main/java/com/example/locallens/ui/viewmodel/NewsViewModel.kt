package com.example.locallens.ui.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.locallens.BuildConfig
import com.example.locallens.data.api.ApiConstants
import com.example.locallens.data.api.WorldNewsApi
import com.example.locallens.data.location.LocationProvider
import com.example.locallens.data.location.ReverseGeocoder
import com.example.locallens.ui.state.NewsUiState
import com.example.locallens.util.DateFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NewsViewModel(application: Application) : AndroidViewModel(application) {

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("x-api-key", BuildConfig.WORLD_NEWS_API_KEY)
                .build()
            chain.proceed(request)
        }
        .build()

    private val api = Retrofit.Builder()
        .baseUrl(ApiConstants.BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WorldNewsApi::class.java)

    private val locationProvider = LocationProvider(application)
    private val geocoder = ReverseGeocoder(application)

    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    private val _locationText = MutableStateFlow("Location not set")
    val locationText: StateFlow<String> = _locationText.asStateFlow()

    private var currentOffset = 0
    private var currentCountry = "za"
    private var isLastPage = false

    init {
        loadNews(currentCountry)
    }

    fun loadNews(country: String = currentCountry, loadMore: Boolean = false) {
        if (loadMore && isLastPage) return

        viewModelScope.launch {
            try {
                if (!loadMore) {
                    _uiState.value = NewsUiState.Loading
                    currentOffset = 0
                }
                currentCountry = country

                val date = DateFormatter.getDynamicEarliestDate()
                val response = api.getNews(
                    country = currentCountry,
                    earliestPublishDate = date,
                    offset = currentOffset
                )

                val existingArticles = if (loadMore && _uiState.value is NewsUiState.Success) {
                    (_uiState.value as NewsUiState.Success).articles
                } else emptyList()

                if (response.news.isEmpty()) {
                    isLastPage = true
                    if (!loadMore) _uiState.value = NewsUiState.Error("No news found.")
                } else {
                    currentOffset += response.number
                    _uiState.value = NewsUiState.Success(existingArticles + response.news)
                }
            } catch (e: Exception) {
                _uiState.value = NewsUiState.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    fun fetchLocationAndNews() {
        viewModelScope.launch {
            _locationText.value = "Fetching location..."
            val location: Location? = locationProvider.getCurrentLocation()

            if (location != null) {
                _locationText.value = "Lat: ${location.latitude}, Lng: ${location.longitude}"
                val countryCode = geocoder.getCountryCode(location.latitude, location.longitude)

                if (countryCode != null) {
                    loadNews(countryCode)
                } else {
                    _uiState.value = NewsUiState.Error("Could not determine country from location.")
                }
            } else {
                _locationText.value = "Failed to get location."
                _uiState.value = NewsUiState.Error("Location services unavailable.")
            }
        }
    }
}