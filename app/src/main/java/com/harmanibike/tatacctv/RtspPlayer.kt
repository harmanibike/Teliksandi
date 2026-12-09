package com.harmanibike.tatacctv

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout

@Composable
fun RtspPlayerDialog(camera: CameraEntry, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var status by remember(camera.id) { mutableStateOf("Menyiapkan pemutar…") }
    var playing by remember(camera.id) { mutableStateOf(false) }

    val libVlc = remember(camera.id) {
        LibVLC(context, arrayListOf("--rtsp-tcp", "--network-caching=1000", "--live-caching=1000", "--clock-jitter=0", "--verbose=2"))
    }
    val player = remember(camera.id) { MediaPlayer(libVlc) }

    DisposableEffect(player) {
        val listener = MediaPlayer.EventListener { event ->
            when (event.type) {
                MediaPlayer.Event.Opening -> status = "Menghubungkan ke kamera…"
                MediaPlayer.Event.Buffering -> status = "Memuat video…"
                MediaPlayer.Event.Playing -> {
                    status = "Terhubung"
                    playing = true
                }
                MediaPlayer.Event.EncounteredError -> {
                    status = "Koneksi/video gagal. Coba mode kompatibilitas; periksa codec kamera dan RTSP."
                    playing = false
                }
                MediaPlayer.Event.Stopped -> {
                    status = "Streaming dihentikan"
                    playing = false
                }
            }
        }
        player.setEventListener(listener)
        onDispose {
            player.setEventListener(null)
            player.stop()
            player.detachViews()
            player.release()
            libVlc.release()
        }
    }

    fun startStream() {
        runCatching {
            status = "Menghubungkan ke kamera…"
            val credentials = if (camera.username.isNotBlank() || camera.password.isNotBlank()) {
                val user = Uri.encode(camera.username)
                val pass = if (camera.password.isNotBlank()) ":${Uri.encode(camera.password)}" else ""
                "$user$pass@"
            } else ""
            val authority = "$credentials${camera.host}:${camera.port}"
            val path = if (camera.streamPath.startsWith("/")) camera.streamPath else "/${camera.streamPath}"
            val streamUri = Uri.Builder()
                .scheme("rtsp")
                .encodedAuthority(authority)
                .encodedPath(path)
                .build()
            val media = Media(libVlc, streamUri)
            media.setHWDecoderEnabled(false, false)
            media.addOption(":rtsp-tcp")
            media.addOption(":network-caching=1000")
            player.media = media
            media.release()
            player.play()
        }.onFailure {
            status = "Alamat stream tidak valid: ${it.localizedMessage ?: "periksa konfigurasi"}"
            playing = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(12.dp).background(Color(0xFF101820), MaterialTheme.shapes.large)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(camera.name, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text("${camera.host}:${camera.port}${camera.streamPath}", color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall)
                }
                Text(status, color = Color(0xFFB8D8F5), style = MaterialTheme.typography.labelSmall)
            }
            Box(
                Modifier.fillMaxWidth().height(230.dp).background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { viewContext ->
                        VLCVideoLayout(viewContext).also {
                            player.attachViews(it, null, false, false)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(230.dp)
                )
                if (!playing) {
                    Text("Menunggu video dari kamera…", color = Color.White)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { startStream() }, modifier = Modifier.weight(1f)) {
                    Text("Putar")
                }
                OutlinedButton(
                    onClick = {
                        player.stop()
                        status = "Streaming dihentikan"
                        playing = false
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Hentikan") }
                OutlinedButton(onClick = onDismiss) { Text("Tutup") }
            }
            Text(
                "Streaming memerlukan kamera yang mendukung RTSP dan dapat dijangkau melalui jaringan.",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
