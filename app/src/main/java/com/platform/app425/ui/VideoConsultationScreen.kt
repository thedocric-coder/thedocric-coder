package com.platform.app425.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.platform.app425.service.AndroidWebRtcService
import org.webrtc.SurfaceViewRenderer

@Composable
fun VideoConsultationScreen(
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] == true &&
                permissions[Manifest.permission.RECORD_AUDIO] == true
    }

    androidx.compose.runtime.LaunchedEffect(key1 = true) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
                )
            )
        }
    }

    val webRtcService = remember { AndroidWebRtcService.getInstance(context) }
    var isMuted by remember { mutableStateOf(false) }
    var isCameraOff by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        webRtcService.startCall()
        onDispose {
            webRtcService.endCall()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (!hasCameraPermission) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Camera and Audio permissions are required for consultation",
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                // Remote Video Surface (Background Fullscreen)
                VideoSurfaceRenderer(
                    modifier = Modifier.fillMaxSize(),
                    isLocal = false,
                    webRtcService = webRtcService
                )

                // Local Video Surface (Floating PIP)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(120.dp, 160.dp)
                        .clip(MaterialTheme.shape.medium)
                        .background(Color.DarkGray)
                ) {
                    VideoSurfaceRenderer(
                        modifier = Modifier.fillMaxSize(),
                        isLocal = true,
                        webRtcService = webRtcService
                    )
                }

                // Call Controls Bottom Bar
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MuteAudioButton(
                            isMuted = isMuted,
                            onToggle = {
                                isMuted = !isMuted
                                webRtcService.toggleAudio(isMuted)
                            }
                        )

                        Spacer(modifier = Modifier.size(24.dp))

                        ToggleCameraButton(
                            isCameraOff = isCameraOff,
                            onToggle = {
                                isCameraOff = !isCameraOff
                                webRtcService.toggleCamera(isCameraOff)
                            }
                        )

                        Spacer(modifier = Modifier.size(24.dp))

                        EndCallButton(
                            onEndCall = {
                                webRtcService.endCall()
                                onEndCall()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoSurfaceRenderer(
    modifier: Modifier = Modifier,
    isLocal: Boolean,
    webRtcService: AndroidWebRtcService
) {
    val context = LocalContext.current
    val surfaceViewRenderer = remember {
        SurfaceViewRenderer(context).apply {
            if (isLocal) {
                webRtcService.initLocalRenderer(this)
            } else {
                webRtcService.initRemoteRenderer(this)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            surfaceViewRenderer.release()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { surfaceViewRenderer }
    )
}

@Composable
fun MuteAudioButton(
    isMuted: Boolean,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier
            .size(56.dp)
            .background(
                color = if (isMuted) Color.Red else Color.White.copy(alpha = 0.2f),
                shape = CircleShape
            )
    ) {
        Icon(
            imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
            contentDescription = "Mute Audio",
            tint = Color.White
        )
    }
}

@Composable
fun ToggleCameraButton(
    isCameraOff: Boolean,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier
            .size(56.dp)
            .background(
                color = if (isCameraOff) Color.Red else Color.White.copy(alpha = 0.2f),
                shape = CircleShape
            )
    ) {
        Icon(
            imageVector = if (isCameraOff) Icons.Default.VideocamOff else Icons.Default.Videocam,
            contentDescription = "Toggle Camera",
            tint = Color.White
        )
    }
}

@Composable
fun EndCallButton(
    onEndCall: () -> Unit
) {
    IconButton(
        onClick = onEndCall,
        modifier = Modifier
            .size(56.dp)
            .background(
                color = Color.Red,
                shape = CircleShape
            )
    ) {
        Icon(
            imageVector = Icons.Default.CallEnd,
            contentDescription = "End Call",
            tint = Color.White
        )
    }
}