@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.hw4_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {

    private val vm by viewModels<LifeLogViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vm.record(LifeEventType.OnCreate)
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) { vm.record(LifeEventType.OnStart) }
            override fun onResume(owner: LifecycleOwner) { vm.record(LifeEventType.OnResume) }
            override fun onPause(owner: LifecycleOwner) { vm.record(LifeEventType.OnPause) }
            override fun onStop(owner: LifecycleOwner) { vm.record(LifeEventType.OnStop) }
            override fun onDestroy(owner: LifecycleOwner) { vm.record(LifeEventType.OnDestroy) }
        })
        setContent { LifeTrackerApp(vm) }
    }
}

@Composable
fun LifeTrackerApp(vm: LifeLogViewModel) {
    val events by vm.events.collectAsStateWithLifecycle()
    val enableSnack by vm.snackbarEnabled.collectAsStateWithLifecycle()
    val current by vm.current.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(events.size, enableSnack) {
        if (events.isNotEmpty() && enableSnack) {
            val e = events.last()
            snackbarHostState.showSnackbar("${e.type.label} • ${formatTime(e.timestamp)}")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("LifeTracker") },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            StateHeader(current)
            Spacer(Modifier.height(16.dp))
            LogList(events)
        }
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Settings") },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Show Snackbar on transition")
                    Switch(checked = enableSnack, onCheckedChange = { vm.setSnackbarEnabled(it) })
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) { Text("Done") }
            }
        )
    }
}

@Composable
fun StateHeader(current: LifeEventType?) {
    val color = current?.color ?: Color.Gray
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color)
                    .height(20.dp)
                    .padding(horizontal = 10.dp)
            )
            Spacer(Modifier.height(0.dp).weight(0.02f))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = current?.label ?: "Idle",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "Current lifecycle state",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LogList(items: List<LifeEvent>) {
    LazyColumn {
        items(items, key = { it.id }) { e ->
            LogRow(e)
        }
    }
}

@Composable
fun LogRow(e: LifeEvent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(e.type.color)
                .height(12.dp)
                .padding(horizontal = 6.dp)
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = e.type.label,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = formatTime(e.timestamp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatTime(ts: Long): String {
    val dt = Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault())
    return DateTimeFormatter.ofPattern("HH:mm:ss.SSS").format(dt)
}
