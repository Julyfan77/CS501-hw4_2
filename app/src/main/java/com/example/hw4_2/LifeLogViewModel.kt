@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.hw4_2

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

enum class LifeEventType(val label: String, val color: Color) {
    OnCreate("onCreate", Color(0xFF2962FF)),
    OnStart("onStart", Color(0xFF2E7D32)),
    OnResume("onResume", Color(0xFF00695C)),
    OnPause("onPause", Color(0xFFF9A825)),
    OnStop("onStop", Color(0xFFC62828)),
    OnDestroy("onDestroy", Color(0xFF424242))
}

data class LifeEvent(
    val id: Long,
    val type: LifeEventType,
    val timestamp: Long
)

class LifeLogViewModel : ViewModel() {

    private val seq = AtomicLong(0)

    private val _events = MutableStateFlow<List<LifeEvent>>(emptyList())
    val events: StateFlow<List<LifeEvent>> = _events

    private val _snackbarEnabled = MutableStateFlow(true)
    val snackbarEnabled: StateFlow<Boolean> = _snackbarEnabled

    // ✅ 用 stateIn 转成 StateFlow
    val current: StateFlow<LifeEventType?> =
        events.map { it.lastOrNull()?.type }
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                null
            )

    fun record(type: LifeEventType) {
        val ev = LifeEvent(
            id = seq.incrementAndGet(),
            type = type,
            timestamp = System.currentTimeMillis()
        )
        _events.update { it + ev }
    }

    fun setSnackbarEnabled(enabled: Boolean) {
        _snackbarEnabled.value = enabled
    }
}
