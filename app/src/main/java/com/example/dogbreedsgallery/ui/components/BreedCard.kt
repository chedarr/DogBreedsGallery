package com.example.dogbreedsgallery.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.dogbreedsgallery.data.local.BreedEntity
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme

@Composable
fun BreedCard(breed: BreedEntity, onClick: () -> Unit) {
    Card(modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BreedPhoto(
                imageUrl = breed.imageUrl,
                name = breed.name,
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = breed.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = breed.description ?: breed.temperament,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun BreedPhoto(
    imageUrl: String,
    name: String,
    modifier: Modifier = Modifier
) {
    var isLoading by remember(imageUrl) { mutableStateOf(false) }

    val placeholder = ColorPainter(
        MaterialTheme.colorScheme.surfaceVariant
    )

    Box(
        modifier = modifier.clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = name,
            placeholder = placeholder,
            error = placeholder,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            onLoading = { isLoading = true },
            onSuccess = { isLoading = false },
            onError = { isLoading = false }
        )

        if (isLoading) {
            CircularProgressIndicator()
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
fun BreedCardPreview() {
    DogBreedsGalleryTheme {
        Scaffold { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                BreedCard(
                    breed = BreedEntity(
                        id = 1,
                        name = "Аффенпинчер",
                        temperament = "Активный, любознательный",
                        origin = "Германия",
                        lifeSpan = "10–12 лет",
                        description = "Небольшая, энергичная порода собак.",
                        imageUrl = "https://cdn2.thedogapi.com/images/BJa4kxc4X.jpg"
                    ),
                    onClick = { }
                )
            }
        }
    }
}