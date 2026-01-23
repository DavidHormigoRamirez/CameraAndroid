package com.turingalan.camera2.background

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay

class UploadPhotosWorker(appContext: Context,workerParams: WorkerParameters):
    CoroutineWorker(appContext,workerParams) {
    override suspend fun doWork(): Result {
        return uploadPhotos()
    }

    private suspend fun uploadPhotos(): Result {
        delay(5_000L)
        return Result.success()
    }
}