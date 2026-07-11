package com.example.yaplm

sealed interface ModelState {
    data object Checking : ModelState
    data object Loading : ModelState
    data class Ready(val modelPath: String) : ModelState
    data class Missing(val hint: String) : ModelState
    data class Error(val message: String) : ModelState
}
