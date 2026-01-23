package com.turingalan.camera2

import android.content.ContentValues
import android.content.Context
import android.provider.MediaStore
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA
import androidx.camera.core.CameraSelector.DEFAULT_FRONT_CAMERA
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.turingalan.camera2.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val savedStateHandle: SavedStateHandle,
): ViewModel() {

    private lateinit var processCameraProvider: ProcessCameraProvider
    private val _surfaceRequest = MutableStateFlow<SurfaceRequest?>(null)
    private val _capturedImage = MutableStateFlow<String?>(null)
    private var cameraSelector: CameraSelector = DEFAULT_BACK_CAMERA

    val capturedImage: StateFlow<String?>
        get() = _capturedImage.asStateFlow()
    val surfaceRequest: StateFlow<SurfaceRequest?>
        get() = _surfaceRequest.asStateFlow()

    private val cameraPreviewUseCase = Preview.Builder().build().apply {
        setSurfaceProvider {
            newSurfaceRequest -> _surfaceRequest.value = newSurfaceRequest
        }
    }

    private val imageCaptureUseCase = ImageCapture.Builder().build()

    fun switchCamera() {
        if (cameraSelector==DEFAULT_FRONT_CAMERA) {
            cameraSelector = DEFAULT_BACK_CAMERA
        }
        else {
            cameraSelector = DEFAULT_FRONT_CAMERA
        }
    }

    suspend fun bindToCamera(context: Context,lifecycleOwner: LifecycleOwner,

    ) {
        processCameraProvider = ProcessCameraProvider.awaitInstance(context)
        processCameraProvider.bindToLifecycle(
            lifecycleOwner = lifecycleOwner,
            cameraSelector = cameraSelector,
            cameraPreviewUseCase,imageCaptureUseCase
        )

        try {
            awaitCancellation()
        }
        finally {
            processCameraProvider.unbindAll()
        }

    }

    fun lastestCapturedImage(): String {
        val image = savedStateHandle.toRoute<Routes.Preview>()
        return image.previewUri
    }
    fun unbindCamera() {
        processCameraProvider.unbindAll()
    }

    fun resetCapturedImage() {
        _capturedImage.value = null
    }

    fun captureImage() {
        val fileName = SimpleDateFormat("DDMMYYYY")
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.MIME_TYPE,"image/jpeg")
            put(MediaStore.MediaColumns.DISPLAY_NAME, "image_${fileName}.jpg")
        }
        val outputOptions = ImageCapture.OutputFileOptions
            .Builder(context.contentResolver,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
                )
            .build()
        imageCaptureUseCase.takePicture(
         outputOptions,
         context.mainExecutor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                _capturedImage.value = outputFileResults.savedUri.toString()
            }

            override fun onError(exception: ImageCaptureException) {
                resetCapturedImage()
            }

        }

        )
    }


}