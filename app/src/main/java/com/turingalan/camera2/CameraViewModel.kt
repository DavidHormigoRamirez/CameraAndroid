package com.turingalan.camera2

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA
import androidx.camera.core.CameraSelector.DEFAULT_FRONT_CAMERA
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CameraViewModel(): ViewModel() {

    private lateinit var processCameraProvider: ProcessCameraProvider
    private val _surfaceRequest = MutableStateFlow<SurfaceRequest?>(null)
    private var cameraSelector: CameraSelector = DEFAULT_BACK_CAMERA

    val surfaceRequest: StateFlow<SurfaceRequest?>
        get() = _surfaceRequest.asStateFlow()

    private val cameraPreviewUseCase = Preview.Builder().build().apply {
        setSurfaceProvider {
            newSurfaceRequest -> _surfaceRequest.value = newSurfaceRequest
        }
    }

    suspend fun bindToCamera(context: Context,lifecycleOwner: LifecycleOwner,

    ) {
        if (cameraSelector==DEFAULT_FRONT_CAMERA) {
            cameraSelector = DEFAULT_BACK_CAMERA
        }
        else {
            cameraSelector = DEFAULT_FRONT_CAMERA
        }
        processCameraProvider = ProcessCameraProvider.awaitInstance(context)
        processCameraProvider.bindToLifecycle(
            lifecycleOwner = lifecycleOwner,
            cameraSelector = cameraSelector,
            cameraPreviewUseCase
        )

        try {
            awaitCancellation()
        }
        finally {
            processCameraProvider.unbindAll()
        }

    }

    suspend fun unbindCamera() {
        processCameraProvider.unbindAll()
    }


}