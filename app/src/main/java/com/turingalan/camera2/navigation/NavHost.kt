package com.turingalan.camera2.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.turingalan.camera2.CameraCaptureResultScreen
import com.turingalan.camera2.CameraScreen
import com.turingalan.camera2.CameraViewModel


@Composable
fun MainNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.MainGraph
    ) {
        navigation<Routes.MainGraph>(
            startDestination = Routes.Camera
        ) {
            composable<Routes.Camera> { bse ->
                val viewModel: CameraViewModel = getCameraViewModel(bse, navController)
                val capturedImage by viewModel.capturedImage.collectAsStateWithLifecycle()
                LaunchedEffect(capturedImage) {
                    capturedImage?.let {
                        navController.navigate(Routes.Preview(capturedImage!!))
                    }
                }
                CameraScreen(
                    modifier = modifier,
                    viewModel = viewModel,
                    )
            }
            composable<Routes.Preview> { bse ->
                val viewModel: CameraViewModel = getCameraViewModel(bse, navController)
                CameraCaptureResultScreen(
                    modifier = modifier,
                    viewModel = viewModel
                )
            }
        }

    }
}

@Composable
private fun getCameraViewModel(
    bse: NavBackStackEntry,
    navController: NavHostController
): CameraViewModel {
    val parentEntry = remember(bse) {
        navController.getBackStackEntry(Routes.MainGraph)
    }
    val viewModel: CameraViewModel = hiltViewModel<CameraViewModel>(parentEntry)
    return viewModel
}