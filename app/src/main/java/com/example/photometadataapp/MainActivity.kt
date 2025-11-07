package com.example.photometadataapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.photometadataapp.ui.CameraScreen
import com.example.photometadataapp.ui.PhotoGalleryScreen
import com.example.photometadataapp.viewmodel.PhotoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val photoViewModel: PhotoViewModel = viewModel()
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "camera") {
                composable("camera") { CameraScreen(viewModel = photoViewModel, navController = navController) }
                composable("gallery") { PhotoGalleryScreen(viewModel = photoViewModel, navController = navController) }
            }
        }
    }
}