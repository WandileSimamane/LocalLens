package com.example.locallens.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.locallens.ui.components.ArticleCard
import com.example.locallens.ui.state.NewsUiState
import com.example.locallens.ui.viewmodel.NewsViewModel

@Composable
fun HomeScreen(viewModel: NewsViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val locationText by viewModel.locationText.collectAsState()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                viewModel.fetchLocationAndNews()
            }
        }
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(
            onClick = { locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Use My Location")
        }

        Text(text = locationText, modifier = Modifier.padding(vertical = 8.dp))

        when (uiState) {
            is NewsUiState.Loading -> CircularProgressIndicator()
            is NewsUiState.Error -> Text((uiState as NewsUiState.Error).message, color = MaterialTheme.colorScheme.error)
            is NewsUiState.Success -> {
                val articles = (uiState as NewsUiState.Success).articles
                LazyColumn {
                    itemsIndexed(articles) { index, article ->
                        ArticleCard(article = article)

                        // Load more when reaching the bottom
                        if (index == articles.lastIndex) {
                            LaunchedEffect(Unit) {
                                viewModel.loadNews(loadMore = true)
                            }
                        }
                    }
                }
            }
        }
    }
}