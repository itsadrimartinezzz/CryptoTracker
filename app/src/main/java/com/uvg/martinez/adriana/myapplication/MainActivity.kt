package com.uvg.martinez.adriana.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.uvg.martinez.adriana.myapplication.ui.AssetDetailRoute
import com.uvg.martinez.adriana.myapplication.ui.AssetDetailScreen
import com.uvg.martinez.adriana.myapplication.ui.AssetListRoute
import com.uvg.martinez.adriana.myapplication.ui.AssetListScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {

            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CryptoApp()
                }
            }
        }
    }
}

@Composable
fun CryptoApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AssetListRoute
    ) {
        composable<AssetListRoute> {
            AssetListScreen(
                onAssetClick = { id ->
                    navController.navigate(AssetDetailRoute(assetId = id))
                }
            )
        }

        composable<AssetDetailRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<AssetDetailRoute>()
            AssetDetailScreen(
                assetId = args.assetId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
