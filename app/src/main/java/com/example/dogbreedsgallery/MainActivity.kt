package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.dogbreedsgallery.ui.screens.Catalog
import com.example.dogbreedsgallery.ui.screens.Details
import com.example.dogbreedsgallery.ui.screens.Favorites
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.example.dogbreedsgallery.ui.viewmodel.BreedViewModel
import com.example.dogbreedsgallery.ui.viewmodel.BreedViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DogBreedsGalleryTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val breedViewModel: BreedViewModel = viewModel(
        factory = BreedViewModelFactory(
            AppDependencies.getRepository(context)
        )
    )

    val backStack = rememberNavBackStack(CatalogScreen)
    val onNavigation: (NavKey) -> Unit = { backStack.add(it) }

    val onBack: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    NavDisplay(
        modifier = modifier.fillMaxSize(),
        backStack = backStack,
        onBack = onBack,
        entryProvider = entryProvider {
            entry<CatalogScreen> { Catalog(breedViewModel, onNavigation) }
            entry<DetailsScreen> { key -> Details(key.breedId, breedViewModel, onBack) }
            entry<FavoritesScreen> { Favorites(breedViewModel, onNavigation, onBack) }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    DogBreedsGalleryTheme {
        Scaffold { innerPadding ->
            MainScreen(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}