package com.turingalan.camera2

import android.Manifest
import androidx.camera.core.CameraSelector.DEFAULT_FRONT_CAMERA
import androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    val shiftScope = rememberCoroutineScope()


    surfaceRequest?.let { newSurfaceRequest ->


        ConstraintLayout {
            val (shift,capture,preview) = createRefs()
            val bottomGuideline = createGuidelineFromBottom(192.dp)
            CameraXViewfinder(
                surfaceRequest = newSurfaceRequest,
                modifier = modifier.constrainAs(preview) {
                    bottom.linkTo(parent.bottom)
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            )

            Button(
                modifier = Modifier.clip(CircleShape)
                    .size(96.dp)
                    .constrainAs(capture) {
                        bottom.linkTo(bottomGuideline)
                        top.linkTo(bottomGuideline)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    },
                onClick = {}
            ) {
                Icon(modifier = Modifier.size(24.dp),
                    painter= painterResource(R.drawable.photo_camera_24px),
                    contentDescription = "Capture")
            }

            Button(
                modifier = Modifier.padding(start=8.dp).clip(CircleShape)
                    .size(64.dp)

                    .constrainAs(shift) {
                        bottom.linkTo(bottomGuideline)
                        top.linkTo(bottomGuideline)
                        start.linkTo(capture.end)
                    },
                onClick = {

                        shiftScope.launch {
                            viewModel.unbindCamera()
                            viewModel.bindToCamera(
                                context = context.applicationContext,
                                lifecycleOwner = lifecycleOwner,
                            )
                        }

                }
            ) {
                Icon(modifier = Modifier.size(24.dp),
                    painter= painterResource(R.drawable.flip_camera_android_24px),
                    contentDescription = "Capture")
            }
        }

    }
}