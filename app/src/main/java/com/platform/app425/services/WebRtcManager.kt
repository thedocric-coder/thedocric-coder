package com.platform.app425.services

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WebRtcManager(private val context: Context) {

    private val _callState = MutableStateFlow<CallState>(CallState.Idle)
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isVideoEnabled = MutableStateFlow(true)
    val isVideoEnabled: StateFlow<Boolean> = _isVideoEnabled.asStateFlow()

    sealed class CallState {
        object Idle : CallState()
        object Calling : CallState()
        object Incoming : CallState()
        object Connected : CallState()
        object Ended : CallState()
    }

    fun startCall(recipient: String) {
        _callState.value = CallState.Calling
        // Simulação de estabelecimento de chamada P2P local
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (_callState.value is CallState.Calling) {
                _callState.value = CallState.Connected
            }
        }, 2000)
    }

    fun answerCall() {
        _callState.value = CallState.Connected
    }

    fun endCall() {
        _callState.value = CallState.Ended
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            _callState.value = CallState.Idle
        }, 500)
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    fun toggleVideo() {
        _isVideoEnabled.value = !_isVideoEnabled.value
    }

    fun simulateIncomingCall(callerName: String) {
        if (_callState.value is CallState.Idle) {
            _callState.value = CallState.Incoming
        }
    }
}