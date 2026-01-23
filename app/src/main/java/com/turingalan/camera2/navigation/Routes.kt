package com.turingalan.camera2.navigation

import kotlinx.serialization.Serializable


@Serializable
sealed class Routes {
    @Serializable
    object MainGraph:Routes()
    @Serializable
    object Camera: Routes()
    @Serializable
    data class Preview(val previewUri:String): Routes()
}