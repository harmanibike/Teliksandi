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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TataCctvApp() }
    }
}

private val Navy = Color(0xFF102A43)
private val Blue = Color(0xFF1976D2)
private val Page = Color(0xFFF4F7FB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TataCctvApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Blue,
            background = Page,
            surface = Color.White
        )
    ) {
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
                        containerColor = Navy,
                        titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.GridView, contentDescription = "Kamera") },
                        label = { Text("Kamera") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Pengaturan") },
                        label = { Text("Pengaturan") }
                    )
                }
            },
            containerColor = Page
        ) { padding ->
            if (selectedTab == 0) CameraHome(padding)
            else SettingsHome(padding)
        }
    }
}

@Composable
private fun CameraHome(padding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Perangkat saya", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = Navy)
                Text("Kamera yang tersimpan akan muncul di sini.",
                    style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Button(onClick = { /* Camera setup is added in the next implementation step. */ }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text("Tambah")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(76.dp).background(
                        Blue.copy(alpha = 0.09f), RoundedCornerShape(24.dp)
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null,
                        tint = Blue, modifier = Modifier.size(38.dp))
                }
                Text("Belum ada kamera", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Text(
                    "Tambahkan kamera IP atau DVR/NVR yang mendukung RTSP atau ONVIF.",
                    style = MaterialTheme.typography.bodyMedium, color = Color.Gray
                )
                Text("Kamera V380 tertentu mungkin memerlukan layanan P2P resmi dan belum tentu kompatibel.",
                    style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        Text("Fitur yang disiapkan", fontWeight = FontWeight.SemiBold, color = Navy)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("Live view", "Pantau kamera", Modifier.weight(1f))
            FeatureCard("Multi-kamera", "Tampilan 1–4 layar", Modifier.weight(1f))
        }
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
private fun SettingsHome(padding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = Navy)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("Keamanan aplikasi", fontWeight = FontWeight.SemiBold)
                Text("Kunci PIN dan penyimpanan kredensial terenkripsi akan dibuat sebelum fitur penyimpanan kamera diaktifkan.",
                    color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("Tentang Tata CCTV", fontWeight = FontWeight.SemiBold)
                Text("Versi 0.1.0 • Fondasi awal", color = Color.Gray)
            }
        }
    }
}
