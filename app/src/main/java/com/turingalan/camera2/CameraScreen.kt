package com.turingalan.camera2

import android.Manifest
import androidx.camera.compose.CameraXViewfinder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    modifier:Modifier = Modifier,
    viewModel: CameraViewModel,
) {

    val cameraPermissionState: PermissionState = rememberPermissionState(
        Manifest.permission.CAMERA
    )

    // Tenemos permisos pintamos la pantalla
    if (cameraPermissionState.status.isGranted) {
        CameraPreview(modifier=modifier, viewModel = viewModel)
        Text(modifier=modifier,text="Tengo permisos")
    }
    // No tenemos permisos de usar la camara
    else {

        LaunchedEffect("CAMERA_PERMISSION") {
            cameraPermissionState.launchPermissionRequest()
        }
    }
}

@Composable
fun CameraPreview(
    modifier:Modifier= Modifier,
    viewModel: CameraViewModel = CameraViewModel(),
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current
) {
    val surfaceRequest by viewModel.surfaceRequest.collectAsStateWithLifecycle()

    val context = LocalContext.current
    LaunchedEffect(lifecycleOwner) {
        viewModel.bindToCamera(context = context.applicationContext, lifecycleOwner = lifecycleOwner)
    }

    surfaceRequest?.let { newSurfaceRequest ->

        CameraXViewfinder(
            surfaceRequest = newSurfaceRequest,
            modifier = modifier,
        )
    }
}