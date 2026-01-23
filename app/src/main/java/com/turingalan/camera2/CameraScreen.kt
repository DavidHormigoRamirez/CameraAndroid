package com.turingalan.camera2

import android.Manifest
import androidx.camera.compose.CameraXViewfinder
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch


@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = hiltViewModel(),

) {
    val cameraPermissionState: PermissionState = rememberPermissionState(
        Manifest.permission.CAMERA
    )

    // Tenemos permisos pintamos la pantalla
    if (cameraPermissionState.status.isGranted) {
        CameraPreview(
            modifier=modifier,
            viewModel = viewModel)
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
    viewModel: CameraViewModel,
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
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
                onClick = {
                    viewModel.captureImage()
                }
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
                            viewModel.switchCamera()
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