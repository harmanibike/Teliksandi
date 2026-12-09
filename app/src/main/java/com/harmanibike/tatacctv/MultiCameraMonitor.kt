package com.harmanibike.tatacctv

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
fun MultiCameraMonitor(cameras: List<CameraEntry>, onDismiss: () -> Unit) {
    var gridSize by remember { mutableStateOf(4) }
    val available = cameras.filter { it.protocol == "RTSP" }.take(gridSize)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFF101820)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pemantauan langsung", color = Color.White,
                    style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = onDismiss) { Text("Tutup") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 4, 9).forEach { count ->
                    if (gridSize == count) Button(onClick = { gridSize = count }) { Text("$count layar") }
                    else OutlinedButton(onClick = { gridSize = count }) { Text("$count layar") }
                }
            }
            Text(
                "RTSP: ${available.size} dari ${cameras.count { it.protocol == "RTSP" }} kamera ditampilkan. " +
                    "Setiap stream memakai decoder dan jaringan tersendiri.",
                color = Color.LightGray, style = MaterialTheme.typography.bodySmall
            )
            if (available.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada kamera RTSP. Tambahkan kamera terlebih dahulu.",
                        color = Color.White)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (gridSize == 1) 1 else if (gridSize == 4) 2 else 3),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(available, key = { it.id }) { camera ->
                        CameraStreamTile(camera)
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraStreamTile(camera: CameraEntry) {
    val context = LocalContext.current
    var status by remember(camera.id) { mutableStateOf("Siap diputar") }
    var playing by remember(camera.id) { mutableStateOf(false) }
    val vlc = remember(camera.id) {
        LibVLC(context, arrayListOf("--rtsp-tcp", "--network-caching=500"))
    }
    val player = remember(camera.id) { MediaPlayer(vlc) }

    DisposableEffect(player) {
        player.setEventListener { event ->
            when (event.type) {
                MediaPlayer.Event.Opening -> status = "Menghubungkan…"
                MediaPlayer.Event.Buffering -> status = "Memuat…"
                MediaPlayer.Event.Playing -> { status = "LIVE"; playing = true }
                MediaPlayer.Event.EncounteredError -> {
                    status = "Gagal terhubung"; playing = false
                }
                MediaPlayer.Event.Stopped -> { status = "Dihentikan"; playing = false }
            }
        }
        onDispose {
            player.setEventListener(null)
            runCatching { player.stop() }
            player.detachViews()
            player.release()
            vlc.release()
        }
    }

    Column(Modifier.fillMaxWidth().background(Color(0xFF263746)).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(camera.name, color = Color.White, modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge, maxLines = 1)
            Text(status, color = if (playing) Color(0xFF71E39A) else Color.LightGray,
                style = MaterialTheme.typography.labelSmall)
        }
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black),
            contentAlignment = Alignment.Center) {
            AndroidView(
                factory = { viewContext ->
                    VLCVideoLayout(viewContext).also {
                        player.attachViews(it, null, false, false)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            if (!playing) Text("Tidak ada video", color = Color.White,
                style = MaterialTheme.typography.labelSmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = {
                runCatching {
                    status = "Menghubungkan…"
                    val credentials = if (camera.username.isNotBlank() || camera.password.isNotBlank()) {
                        val user = Uri.encode(camera.username)
                        val pass = if (camera.password.isNotBlank()) ":${Uri.encode(camera.password)}" else ""
                        "$user$pass@"
                    } else ""
                    val authority = "$credentials${camera.host}:${camera.port}"
                    val path = if (camera.streamPath.startsWith("/")) camera.streamPath else "/${camera.streamPath}"
                    val uri = Uri.Builder().scheme("rtsp").encodedAuthority(authority)
                        .encodedPath(path).build()
                    val media = Media(vlc, uri)
                    media.setHWDecoderEnabled(true, false)
                    media.addOption(":rtsp-tcp")
                    media.addOption(":network-caching=500")
                    player.media = media
                    media.release()
                    player.play()
                }.onFailure { status = "Alamat tidak valid" }
            }, modifier = Modifier.weight(1f)) { Text("Putar") }
            OutlinedButton(onClick = {
                runCatching { player.stop() }
                playing = false
                status = "Dihentikan"
            }, modifier = Modifier.weight(1f)) { Text("Stop") }
        }
    }
}
