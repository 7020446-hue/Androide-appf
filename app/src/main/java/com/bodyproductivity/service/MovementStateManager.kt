package com.bodyproductivity.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object MovementStateManager {
    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive

    fun updateStatus(active: Boolean) {
        _isActive.value = active
    }
}
