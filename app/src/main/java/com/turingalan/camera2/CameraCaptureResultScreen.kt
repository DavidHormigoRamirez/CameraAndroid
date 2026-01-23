package com.turingalan.camera2


import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import coil3.compose.AsyncImage


@Composable
fun CameraCaptureResultScreen(
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel,
) {

    AsyncImage(
        model = viewModel.lastestCapturedImage(),
        contentDescription = "Captured Image",
        modifier = modifier.fillMaxSize()
    )
    viewModel.resetCapturedImage()
}
