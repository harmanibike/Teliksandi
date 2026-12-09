package com.harmanibike.tatacctv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = CameraStore(applicationContext)
        setContent { TataCctvApp(store) }
    }
}

private val Navy = Color(0xFF102A43)
private val Blue = Color(0xFF1976D2)
private val Page = Color(0xFFF4F7FB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TataCctvApp(store: CameraStore) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCamera by remember { androidx.compose.runtime.mutableStateOf<CameraEntry?>(null) }
    var showOnvifNotice by remember { androidx.compose.runtime.mutableStateOf(false) }
    var showMonitor by remember { androidx.compose.runtime.mutableStateOf(false) }
    val cameras = remember { mutableStateListOf<CameraEntry>() }
    LaunchedEffect(Unit) { cameras.addAll(store.load()) }

    MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(
        primary = Blue, background = Page, surface = Color.White
    )) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Tata CCTV", fontWeight = FontWeight.Bold)
                            Text("Pemantau kamera", style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Navy, titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.GridView, contentDescription = "Kamera") },
                        label = { Text("Kamera") })
                    NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Pengaturan") },
                        label = { Text("Pengaturan") })
                }
            },
            containerColor = Page
        ) { padding ->
            if (selectedTab == 0) {
                CameraHome(padding, cameras,
                    onMonitor = { showMonitor = true },
                    onOpen = { camera ->
                        if (camera.protocol == "RTSP") selectedCamera = camera
                        else showOnvifNotice = true
                    },
                    onAdd = { entry -> store.save(entry); cameras.add(entry) },
                    onDelete = { entry -> store.delete(entry.id); cameras.remove(entry) })
            } else SettingsHome(padding)
        }
        if (showMonitor) MultiCameraMonitor(cameras = cameras, onDismiss = { showMonitor = false })
        if (selectedCamera != null) {
            RtspPlayerDialog(camera = selectedCamera!!, onDismiss = { selectedCamera = null })
        }
        if (showOnvifNotice) {
            AlertDialog(
                onDismissRequest = { showOnvifNotice = false },
                title = { Text("ONVIF belum tersedia") },
                text = { Text("Pengelolaan dan pencarian perangkat ONVIF akan ditambahkan pada tahap berikutnya. Untuk saat ini, pemutar langsung mendukung kamera dengan alamat RTSP.") },
                confirmButton = { TextButton(onClick = { showOnvifNotice = false }) { Text("Mengerti") } }
            )
        }
    }
}

@Composable
private fun CameraHome(
    padding: PaddingValues,
    cameras: List<CameraEntry>,
    onMonitor: () -> Unit,
    onOpen: (CameraEntry) -> Unit,
    onAdd: (CameraEntry) -> Unit,
    onDelete: (CameraEntry) -> Unit
) {
    var showAdd by remember { androidx.compose.runtime.mutableStateOf(false) }
    var selectedCamera by remember { androidx.compose.runtime.mutableStateOf<CameraEntry?>(null) }
    Column(Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Perangkat saya", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = Navy)
                Text("${cameras.size} kamera tersimpan",
                    style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            OutlinedButton(onClick = onMonitor) {
                Icon(Icons.Default.GridView, contentDescription = null)
                Text("Pantau")
            }\n            Button(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("Tambah")
            }
        }

        if (cameras.isEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(76.dp).background(Blue.copy(alpha = 0.09f),
                        RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null,
                            tint = Blue, modifier = Modifier.size(38.dp))
                    }
                    Text("Belum ada kamera", fontWeight = FontWeight.SemiBold)
                    Text("Tambahkan kamera IP atau DVR/NVR yang mendukung RTSP atau ONVIF.",
                        color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                    Text("Kamera V380 tertentu mungkin memerlukan layanan P2P resmi dan belum tentu kompatibel.",
                        color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(cameras, key = { it.id }) { camera ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Blue)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(camera.name, fontWeight = FontWeight.SemiBold)
                                Text("${camera.protocol} • ${camera.host}:${camera.port}",
                                    style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Text("Tersimpan • siap dibuka",
                                    style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                            IconButton(onClick = { onOpen(camera) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Buka kamera", tint = Blue)
                            }
                            IconButton(onClick = { onDelete(camera) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus kamera",
                                    tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) AddCameraDialog(onDismiss = { showAdd = false }, onSave = {
        onAdd(it)
        showAdd = false
    })
}

@Composable
private fun AddCameraDialog(onDismiss: () -> Unit, onSave: (CameraEntry) -> Unit) {
    var name by remember { androidx.compose.runtime.mutableStateOf("") }
    var host by remember { androidx.compose.runtime.mutableStateOf("") }
    var port by remember { androidx.compose.runtime.mutableStateOf("554") }
    var username by remember { androidx.compose.runtime.mutableStateOf("") }
    var password by remember { androidx.compose.runtime.mutableStateOf("") }
    var streamPath by remember { androidx.compose.runtime.mutableStateOf("/stream1") }
    var protocol by remember { androidx.compose.runtime.mutableStateOf("RTSP") }
    var expanded by remember { androidx.compose.runtime.mutableStateOf(false) }
    var error by remember { androidx.compose.runtime.mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah kamera") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nama kamera") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(host, { host = it }, label = { Text("Alamat IP / host") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        OutlinedTextField(protocol, {}, readOnly = true,
                            label = { Text("Protokol") }, modifier = Modifier.fillMaxWidth())
                        Box(Modifier.matchParentSize()) {
                            TextButton(onClick = { expanded = true }, modifier = Modifier.align(Alignment.CenterEnd)) { Text("Pilih") }
                            DropdownMenu(expanded, { expanded = false }) {
                                listOf("RTSP", "ONVIF").forEach { value ->
                                    DropdownMenuItem(text = { Text(value) },
                                        onClick = { protocol = value; expanded = false })
                                }
                            }
                        }
                    }
                    OutlinedTextField(port, { port = it.filter(Char::isDigit) },
                        label = { Text("Port") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f))
                }
                OutlinedTextField(username, { username = it }, label = { Text("Username kamera") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, { password = it }, label = { Text("Password kamera") },
                    singleLine = true, visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth())
                if (protocol == "RTSP") {
                    OutlinedTextField(streamPath, { streamPath = it },
                        label = { Text("Path stream (contoh: /stream1)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
                Text("Password dienkripsi di perangkat. Jangan masukkan kredensial kamera ke GitHub.",
                    color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = port.toIntOrNull()
                error = when {
                    name.isBlank() -> "Nama kamera wajib diisi."
                    host.isBlank() -> "Alamat IP atau host wajib diisi."
                    p == null || p !in 1..65535 -> "Port harus antara 1 sampai 65535."
                    username.isBlank() || password.isBlank() -> "Username dan password kamera wajib diisi."
                    else -> ""
                }
                if (error.isBlank()) onSave(CameraEntry(
                    id = java.util.UUID.randomUUID().toString(), name = name.trim(),
                    host = host.trim(), port = p!!, protocol = protocol,
                    username = username, password = password,
                    streamPath = streamPath.ifBlank { "/" }
                ))
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun SettingsHome(padding: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = Navy)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("Keamanan kamera", fontWeight = FontWeight.SemiBold)
                Text("Password kamera dienkripsi menggunakan Android Keystore pada perangkat ini.",
                    color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("Tentang Tata CCTV", fontWeight = FontWeight.SemiBold)
                Text("Versi 0.3.0 • Pemutar RTSP",
                    color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
