package com.example.dogbreedsgallery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.example.dogbreedsgallery.DetailsScreen
import com.example.dogbreedsgallery.FavoritesScreen
import com.example.dogbreedsgallery.ui.components.BreedCard
import com.example.dogbreedsgallery.ui.viewmodel.BreedViewModel


@Composable
fun Catalog(viewModel: BreedViewModel, onNavigation: (NavKey) -> Unit) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val breeds by viewModel.filteredBreeds.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    Column(modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 24.dp,
                bottom = 16.dp
            )
    ) {
        Row(modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Каталог пород",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (errorMessage != null) {
                TextButton(onClick = { viewModel.refreshBreeds() }) {
                    Text("Обновить")
                }
            }
            Button(onClick = { onNavigation(FavoritesScreen) })
            {
                Text("Избранное")
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            label = { Text("Поиск по названию") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { viewModel.refreshBreeds() },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (!isLoading && breeds.isEmpty() && errorMessage == null) {
                    item {
                        Text("Породы не найдены")
                    }
                }
                items(breeds, key = { it.id }) { breed ->
                    BreedCard(breed) {
                        onNavigation(DetailsScreen(breed.id))
                    }
                }
            }
            if (listState.firstVisibleItemIndex > 0) {
                FloatingActionButton(
                    onClick = { listState.requestScrollToItem(0) },
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Text("Вверх")
                }
            }
        }
    }
}