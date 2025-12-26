package com.example.myapplication

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {

    private var chronometerService by mutableStateOf<ChronometerService?>(null)

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as ChronometerService.ChronometerBinder
            chronometerService = binder.getService()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            chronometerService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChronometerScreen(chronometerService, ::startMusic, ::stopMusic)
        }
    }

    override fun onStart() {
        super.onStart()
        Intent(this, ChronometerService::class.java).also { intent ->
            bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun onStop() {
        super.onStop()
        unbindService(connection)
    }

    private fun startMusic() {
        startService(Intent(this, MusicService::class.java))
    }

    private fun stopMusic() {
        stopService(Intent(this, MusicService::class.java))
    }
}

@Composable
fun ChronometerScreen(chronometerService: ChronometerService?, startMusic: () -> Unit, stopMusic: () -> Unit) {
    val seconds by chronometerService?.seconds?.collectAsState(initial = 0) ?: mutableStateOf(0)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Seconds: $seconds")
        Row {
            Button(onClick = { chronometerService?.start() }) {
                Text("Start Chronometer")
            }
            Button(onClick = { chronometerService?.stop() }) {
                Text("Stop Chronometer")
            }
        }
        Row {
            Button(onClick = startMusic) {
                Text("Start Music")
            }
            Button(onClick = stopMusic) {
                Text("Stop Music")
            }
        }
    }
}