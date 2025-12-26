package com.example.myapplication

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChronometerService : Service() {

    private val binder = ChronometerBinder()
    private var job: Job? = null
    private val _seconds = MutableStateFlow(0)
    val seconds = _seconds.asStateFlow()

    inner class ChronometerBinder : Binder() {
        fun getService(): ChronometerService = this@ChronometerService
    }

    override fun onBind(intent: Intent): IBinder = binder

    fun start() {
        job = CoroutineScope(Dispatchers.Main).launch {
            while (true) {
                delay(1000)
                _seconds.value++
            }
        }
    }

    fun stop() {
        job?.cancel()
        _seconds.value = 0
    }
}