package com.example.dogbreedsgallery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.ui.components.BreedPhoto
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.example.dogbreedsgallery.ui.viewmodel.BreedViewModel


@Composable
fun Details(breedId: Int, viewModel: BreedViewModel, onBack: () -> Unit ) {
    val breedFlow = remember(breedId) {
        viewModel.getBreedById(breedId)
    }

    val breed by breedFlow.collectAsStateWithLifecycle(
        initialValue = null
    )

    val images by viewModel.breedImages.collectAsStateWithLifecycle()

    LaunchedEffect(breedId) {
        viewModel.loadBreedImages(breedId)
    }

    DetailsContent(
        breed = breed,
        images = images,
        onBack = onBack,
        onFavorite = { viewModel.toggleFavorite(breedId) }
    )
}

@Composable
fun DetailsContent(
    breed: BreedEntity?,
    images: List<String>,
    onBack: () -> Unit,
    onFavorite: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBack) {
                Text("Назад")
            }

            if (breed != null) {
                Button(onClick = onFavorite) {
                    Text(
                        if (breed.isFavorite) {
                            "Убрать из избранного"
                        } else {
                            "В избранное"
                        }
                    )
                }
            }
        }

        if (breed != null) {
            Text(
                text = breed.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            val photos = if (images.isEmpty()) {
                listOf(breed.imageUrl)
            } else {
                images
            }

            val pagerState = rememberPagerState(
                pageCount = { photos.size }
            )

            HorizontalPager(state = pagerState) { page ->
                BreedPhoto(
                    imageUrl = photos[page],
                    name = breed.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
            }

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val information = listOf(
                        "Описание" to (breed.description ?: "Описание отсутствует"),
                        "Темперамент" to breed.temperament,
                        "Происхождение" to (breed.origin ?: "Не указано"),
                        "Продолжительность жизни" to breed.lifeSpan
                    )

                    for ((title, value) in information) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    style = SpanStyle(fontWeight = FontWeight.Bold)
                                ) {
                                    append("$title: ")
                                }
                                append(value)
                            }
                        )
                    }
                }
            }
        } else {
            Text("Информация о породе пока недоступна")
        }

    }
}


@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun DetailsPreview() {
    DogBreedsGalleryTheme {
        Scaffold { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                DetailsContent(
                    breed = BreedEntity(
                        id = 1,
                        name = "Аффенпинчер",
                        temperament = "Активный, любознательный",
                        origin = "Германия",
                        lifeSpan = "10–12 лет",
                        description = "Небольшая, энергичная порода собак.",
                        imageUrl = "https://cdn2.thedogapi.com/images/BJa4kxc4X.jpg"
                    ),
                    images = emptyList(),
                    onBack = { },
                    onFavorite = { }
                )
            }
        }
    }
}