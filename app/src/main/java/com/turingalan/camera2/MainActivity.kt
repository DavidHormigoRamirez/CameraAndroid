package com.turingalan.camera2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.turingalan.camera2.background.UploadPhotosWorker
import com.turingalan.camera2.navigation.MainNavigation
import com.turingalan.camera2.ui.theme.Camera2Theme
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity() : ComponentActivity() {
    @Inject lateinit var workManager: WorkManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            Camera2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainNavigation(modifier = Modifier.consumeWindowInsets(innerPadding).padding(innerPadding))
                }
            }
        }

        schedulePhotoSync(workManager)

    }

    private fun schedulePhotoSync(workManager: WorkManager) {
        // Queremos planificar un proceso que cada 2 horas sincronice las fotos que
        // usamos en la aplicación con una api
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .setRequiresBatteryNotLow(true)
            .build()
        val uploadPhotosRequest =
            PeriodicWorkRequestBuilder<UploadPhotosWorker>(2,TimeUnit.HOURS)
            .setConstraints(constraints = constraints)
            .build()
        workManager.enqueueUniquePeriodicWork(
            uniqueWorkName = "CAMERA2-UPLOAD",
            existingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.REPLACE,
            request = uploadPhotosRequest)


    }
}



