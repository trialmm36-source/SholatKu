package id.aditiahermawan.waktusholatindonesia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Forest = Color(0xFF123F35)
private val Green = Color(0xFF1D6B55)
private val Gold = Color(0xFFE7C77B)
private val Cream = Color(0xFFF6F5EF)
private val Ink = Color(0xFF183B32)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(18, 63, 53)
        window.navigationBarColor = android.graphics.Color.rgb(18, 63, 53)
        setContent { WaktuSholatApp() }
    }
}

@Composable
fun WaktuSholatApp() {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(5_000)
        showSplash = false
    }
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest,
            secondary = Gold,
            background = Cream,
            surface = Color.White
        )
    ) {
        Crossfade(targetState = showSplash, label = "splash") { splash ->
            if (splash) SplashScreen() else MainDashboard()
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(Forest),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(104.dp).background(Color(0xFF1C5949), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.NightsStay, contentDescription = null, tint = Gold, modifier = Modifier.size(58.dp))
            }
            Spacer(Modifier.height(22.dp))
            Text("WaktuSholat", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Text("INDONESIA", color = Gold, fontSize = 13.sp, letterSpacing = 4.sp)
            Spacer(Modifier.height(34.dp))
            Text("Created by Aditia Hermawan", color = Color(0xFFD5E3DC), fontSize = 12.sp)
        }
    }
}

@Composable
fun MainDashboard() {
    var selectedTab by remember { mutableStateOf(0) }
    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, null) }, label = { Text("Beranda") })
                NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Kalender") })
                NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Adzan") })
                NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Pengaturan") })
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> HomePage(Modifier.padding(padding))
            1 -> PlaceholderPage(Modifier.padding(padding), "Kalender Hijriah", "Kalender Hijriah akan ditambahkan pada tahap berikutnya.")
            2 -> PlaceholderPage(Modifier.padding(padding), "Pengaturan Adzan", "Pilihan adzan lengkap dan pengingat singkat akan tersedia pada tahap audio dan notifikasi.")
            else -> PlaceholderPage(Modifier.padding(padding), "Pengaturan", "Pengaturan lokasi, metode perhitungan, koreksi waktu, dan tema.")
        }
    }
}

@Composable
fun HomePage(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("ASSALAMUALAIKUM", color = Green, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                    Text("WaktuSholat Indonesia", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Default.NightsStay, contentDescription = null, tint = Green, modifier = Modifier.size(32.dp))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(22.dp)) {
                    Text("LOKASI SAAT INI", color = Color(0xFFC6D9D0), fontSize = 11.sp, letterSpacing = 1.3.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Lokasi belum dipilih", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Pilih kota atau gunakan lokasi perangkat", color = Color(0xFFD5E3DC), fontSize = 12.sp)
                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider(color = Color(0x557FA797))
                    Spacer(Modifier.height(16.dp))
                    Text("WAKTU SHOLAT BERIKUTNYA", color = Color(0xFFC6D9D0), fontSize = 11.sp)
                    Text("--:--:--", color = Gold, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text("Hitung mundur akan aktif setelah lokasi ditentukan", color = Color(0xFFD5E3DC), fontSize = 11.sp)
                }
            }
        }
        item {
            Text("Jadwal sholat hari ini", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            val prayers = listOf(
                Triple("Subuh", "--:--", R.drawable.prayer_subuh),
                Triple("Dzuhur", "--:--", R.drawable.prayer_dzuhur),
                Triple("Ashar", "--:--", R.drawable.prayer_ashar),
                Triple("Maghrib", "--:--", R.drawable.prayer_maghrib),
                Triple("Isya", "--:--", R.drawable.prayer_isya)
            )
            prayers.forEach { prayer ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box {
                        androidx.compose.foundation.Image(
                            painter = painterResource(prayer.third),
                            contentDescription = "Suasana ${prayer.first}",
                            modifier = Modifier.fillMaxWidth().height(112.dp),
                            contentScale = ContentScale.Crop
                        )
                        Row(
                            Modifier.fillMaxWidth().height(112.dp)
                                .background(Color(0x66091D19))
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(prayer.first, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("Waktu sholat", color = Color(0xFFE5EEE9), fontSize = 11.sp)
                            }
                            Text(prayer.second, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Text("Jadwal akan dihitung secara offline setelah lokasi ditentukan.", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
fun PlaceholderPage(modifier: Modifier = Modifier, title: String, description: String) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Construction, contentDescription = null, tint = Green, modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Color.Gray, textAlign = TextAlign.Center, fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))
        Text("Sedang disiapkan", color = Green, fontWeight = FontWeight.SemiBold)
    }
}
