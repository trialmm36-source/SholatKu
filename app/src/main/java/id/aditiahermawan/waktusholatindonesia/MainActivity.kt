
package id.aditiahermawan.waktusholatindonesia

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.floor

private val Forest = Color(0xFF123F35)
private val Green = Color(0xFF1D6B55)
private val Gold = Color(0xFFE7C77B)
private val Cream = Color(0xFFF6F5EF)
private val Ink = Color(0xFF183B32)

data class PrayerCity(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

private val cities = listOf(
    PrayerCity("Jambi", -1.6101, 103.6131),
    PrayerCity("Jakarta", -6.2088, 106.8456),
    PrayerCity("Bandung", -6.9175, 107.6191),
    PrayerCity("Semarang", -6.9667, 110.4167),
    PrayerCity("Yogyakarta", -7.7956, 110.3695),
    PrayerCity("Surabaya", -7.2575, 112.7521),
    PrayerCity("Medan", 3.5952, 98.6722),
    PrayerCity("Padang", -0.9471, 100.4172),
    PrayerCity("Pekanbaru", 0.5071, 101.4478),
    PrayerCity("Palembang", -2.9761, 104.7754),
    PrayerCity("Bengkulu", -3.8004, 102.2655),
    PrayerCity("Bandar Lampung", -5.3971, 105.2668),
    PrayerCity("Pontianak", -0.0263, 109.3425),
    PrayerCity("Banjarmasin", -3.3194, 114.5908),
    PrayerCity("Samarinda", -0.5022, 117.1537),
    PrayerCity("Makassar", -5.1477, 119.4327),
    PrayerCity("Denpasar", -8.6705, 115.2126),
    PrayerCity("Mataram", -8.5833, 116.1167),
    PrayerCity("Jayapura", -2.5337, 140.7181)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(18, 63, 53)
        window.navigationBarColor = android.graphics.Color.rgb(18, 63, 53)

        setContent {
            WaktuSholatApp()
        }
    }
}

@Composable
fun WaktuSholatApp() {
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(5000)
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
        if (showSplash) {
            SplashScreen()
        } else {
            MainDashboard()
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Forest),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .background(Color(0xFF1C5949), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.NightsStay,
                    contentDescription = null,
                    tint = Gold,
                    modifier = Modifier.size(58.dp)
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                "WaktuSholat",
                color = Color.White,
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "INDONESIA",
                color = Gold,
                fontSize = 13.sp,
                letterSpacing = 4.sp
            )

            Spacer(Modifier.height(34.dp))

            Text(
                "Created by Aditia Hermawan",
                color = Color(0xFFD5E3DC),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun MainDashboard() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Beranda") }
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CalendarMonth, null) },
                    label = { Text("Kalender") }
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Notifications, null) },
                    label = { Text("Adzan") }
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, null) },
                    label = { Text("Pengaturan") }
                )
            }
        }
    ) { padding ->

        when (selectedTab) {
            0 -> HomePage(Modifier.padding(padding))

            1 -> PlaceholderPage(
                Modifier.padding(padding),
                "Kalender Hijriah",
                "Kalender Hijriah akan dikembangkan pada tahap berikutnya."
            )

            2 -> PlaceholderPage(
                Modifier.padding(padding),
                "Pengaturan Adzan",
                "Pengaturan suara adzan dan pengingat akan dikembangkan."
            )

            else -> PlaceholderPage(
                Modifier.padding(padding),
                "Pengaturan",
                "Pengaturan metode perhitungan dan koreksi waktu."
            )
        }
    }
}

@Composable
fun HomePage(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    var latitude by remember { mutableDoubleStateOf(Double.NaN) }
    var longitude by remember { mutableDoubleStateOf(Double.NaN) }

    var locationName by remember {
        mutableStateOf("Lokasi belum dipilih")
    }

    var locationMessage by remember {
        mutableStateOf("Gunakan GPS atau pilih kota manual")
    }

    var expanded by remember { mutableStateOf(false) }

    var nowMillis by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    val hasLocation = latitude.isFinite() && longitude.isFinite()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val granted =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            locationMessage = "Sedang mencari lokasi..."

            requestDeviceLocation(context) { location ->
                latitude = location.latitude
                longitude = location.longitude
                locationMessage = "Lokasi GPS berhasil ditemukan"

                getLocationName(context, location) { name ->
                    locationName = name
                }
            }
        } else {
            locationMessage =
                "Izin lokasi ditolak. Pilih kota secara manual."
        }
    }

    fun startGps() {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            locationMessage = "Sedang mencari lokasi..."

            requestDeviceLocation(context) { location ->
                latitude = location.latitude
                longitude = location.longitude
                locationMessage = "Lokasi GPS berhasil ditemukan"

                getLocationName(context, location) { name ->
                    locationName = name
                }
            }
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        startGps()

        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    val calendar = Calendar.getInstance().apply {
        timeInMillis = nowMillis
    }

    val prayerTimes = remember(
        latitude,
        longitude,
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.DAY_OF_YEAR)
    ) {
        if (hasLocation) {
            PrayerCalculator.calculate(
                latitude,
                longitude,
                calendar
            )
        } else {
            null
        }
    }

    val prayerList = prayerTimes?.let {
        listOf(
            "Subuh" to it.subuh,
            "Zuhur" to it.dzuhur,
            "Asar" to it.ashar,
            "Magrib" to it.maghrib,
            "Isya" to it.isya
        )
    } ?: emptyList()

    val nextPrayer = prayerList.mapNotNull { (name, hour) ->
        if (!hour.isFinite()) {
            return@mapNotNull null
        }

        val totalMinutes = (hour * 60).toInt()
        val target = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, totalMinutes / 60)
            set(Calendar.MINUTE, totalMinutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (target.timeInMillis > nowMillis) {
            Triple(name, target.timeInMillis, hour)
        } else {
            null
        }
    }.firstOrNull()

    val countdownTarget = nextPrayer ?: prayerList.firstOrNull()?.let {
        (name, hour) ->

        if (hour.isFinite()) {
            val totalMinutes = (hour * 60).toInt()

            val target = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, totalMinutes / 60)
                set(Calendar.MINUTE, totalMinutes % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            Triple(name, target.timeInMillis, hour)
        } else {
            null
        }
    }

    val countdown = countdownTarget?.let {
        val seconds = (
            (it.second - nowMillis) / 1000
        ).coerceAtLeast(0)

        String.format(
            Locale.getDefault(),
            "%02d:%02d:%02d",
            seconds / 3600,
            (seconds % 3600) / 60,
            seconds % 60
        )
    } ?: "--:--:--"

    val dateText = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        Locale("id", "ID")
    ).format(Date(nowMillis))

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "ASSALAMUALAIKUM",
                        color = Green,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "WaktuSholat Indonesia",
                        color = Ink,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        dateText,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                Icon(
                    Icons.Default.NightsStay,
                    null,
                    tint = Green,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Forest
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {

                    Text(
                        "LOKASI SAAT INI",
                        color = Color(0xFFC6D9D0),
                        fontSize = 11.sp,
                        letterSpacing = 1.3.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        locationName,
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        locationMessage,
                        color = Color(0xFFD5E3DC),
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { startGps() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Green
                            )
                        ) {
                            Icon(Icons.Default.MyLocation, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Gunakan GPS")
                        }

                        OutlinedButton(
                            onClick = { expanded = true },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Gold
                            )
                        ) {
                            Icon(Icons.Default.LocationCity, null)
                            Spacer(Modifier.width(5.dp))
                            Text("Pilih kota")
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            cities.forEach { city ->
                                DropdownMenuItem(
                                    text = { Text(city.name) },
                                    onClick = {
                                        latitude = city.latitude
                                        longitude = city.longitude
                                        locationName = city.name
                                        locationMessage =
                                            "Lokasi dipilih secara manual"
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    HorizontalDivider(
                        color = Color(0x557FA797)
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        "WAKTU SHOLAT BERIKUTNYA",
                        color = Color(0xFFC6D9D0),
                        fontSize = 11.sp
                    )

                    Text(
                        countdownTarget?.first ?: "--",
                        color = Gold,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        countdown,
                        color = Gold,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Hitung mundur menuju waktu salat berikutnya",
                        color = Color(0xFFD5E3DC),
                        fontSize = 11.sp
                    )
                }
            }
        }

        item {
            Text(
                "Jadwal sholat hari ini",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            if (!hasLocation) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            null,
                            tint = Green,
                            modifier = Modifier.size(36.dp)
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Menunggu lokasi",
                            color = Ink,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Aktifkan GPS atau pilih kota untuk melihat jadwal salat.",
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                prayerList.forEach { (name, hour) ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 9.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Row(
                      
