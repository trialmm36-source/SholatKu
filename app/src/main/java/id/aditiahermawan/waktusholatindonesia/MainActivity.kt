package id.aditiahermawan.waktusholatindonesia

import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Forest = Color(0xFF123F35)
private val Green = Color(0xFF1D6B55)
private val Gold = Color(0xFFE7C77B)
private val Cream = Color(0xFFF6F5EF)
private val Ink = Color(0xFF183B32)

data class PrayerCity(val name: String, val latitude: Double, val longitude: Double)

private val cities = listOf(
    PrayerCity("Ambon", -3.6954, 128.1814),
    PrayerCity("Balikpapan", -1.2379, 116.8529),
    PrayerCity("Banda Aceh", 5.5483, 95.3238),
    PrayerCity("Bandar Lampung", -5.3971, 105.2668),
    PrayerCity("Bandung", -6.9175, 107.6191),
    PrayerCity("Banjar", -7.3667, 108.5333),
    PrayerCity("Banjarbaru", -3.4420, 114.8315),
    PrayerCity("Banjarmasin", -3.3194, 114.5908),
    PrayerCity("Banyuwangi", -8.2191, 114.3691),
    PrayerCity("Batam", 1.0456, 104.0305),
    PrayerCity("Batu", -7.8671, 112.5239),
    PrayerCity("Bekasi", -6.2383, 106.9756),
    PrayerCity("Bengkulu", -3.8004, 102.2655),
    PrayerCity("Bogor", -6.5971, 106.8060),
    PrayerCity("Cilegon", -6.0025, 106.0112),
    PrayerCity("Cimahi", -6.8722, 107.5425),
    PrayerCity("Cirebon", -6.7320, 108.5523),
    PrayerCity("Denpasar", -8.6705, 115.2126),
    PrayerCity("Depok", -6.4025, 106.7942),
    PrayerCity("Gorontalo", 0.5435, 123.0568),
    PrayerCity("Jakarta", -6.2088, 106.8456),
    PrayerCity("Jambi", -1.6101, 103.6131),
    PrayerCity("Jayapura", -2.5337, 140.7181),
    PrayerCity("Kediri", -7.8480, 112.0178),
    PrayerCity("Kendari", -3.9985, 122.5129),
    PrayerCity("Kupang", -10.1772, 123.6070),
    PrayerCity("Langsa", 4.4683, 97.9683),
    PrayerCity("Madiun", -7.6298, 111.5239),
    PrayerCity("Magelang", -7.4797, 110.2177),
    PrayerCity("Makassar", -5.1477, 119.4327),
    PrayerCity("Malang", -7.9666, 112.6326),
    PrayerCity("Manado", 1.4748, 124.8421),
    PrayerCity("Mataram", -8.5833, 116.1167),
    PrayerCity("Medan", 3.5952, 98.6722),
    PrayerCity("Metro", -5.1131, 105.3067),
    PrayerCity("Padang", -0.9471, 100.4172),
    PrayerCity("Padang Panjang", -0.4707, 100.4059),
    PrayerCity("Palangka Raya", -2.2096, 113.9108),
    PrayerCity("Palembang", -2.9761, 104.7754),
    PrayerCity("Palopo", -2.9925, 120.1969),
    PrayerCity("Palu", -0.9003, 119.8779),
    PrayerCity("Pangkalpinang", -2.1291, 106.1138),
    PrayerCity("Parepare", -4.0135, 119.6255),
    PrayerCity("Pasuruan", -7.6453, 112.9075),
    PrayerCity("Pekanbaru", 0.5071, 101.4478),
    PrayerCity("Pematangsiantar", 2.9595, 99.0687),
    PrayerCity("Pontianak", -0.0263, 109.3425),
    PrayerCity("Prabumulih", -3.4328, 104.2354),
    PrayerCity("Probolinggo", -7.7764, 113.2037),
    PrayerCity("Salatiga", -7.3305, 110.5084),
    PrayerCity("Samarinda", -0.5022, 117.1537),
    PrayerCity("Sawahlunto", -0.6810, 100.7810),
    PrayerCity("Semarang", -6.9667, 110.4167),
    PrayerCity("Serang", -6.1200, 106.1503),
    PrayerCity("Singkawang", 0.9060, 108.9872),
    PrayerCity("Solok", -0.8030, 100.6540),
    PrayerCity("Sorong", -0.8762, 131.2558),
    PrayerCity("Sukabumi", -6.9277, 106.9299),
    PrayerCity("Surabaya", -7.2575, 112.7521),
    PrayerCity("Surakarta", -7.5755, 110.8243),
    PrayerCity("Tangerang", -6.1702, 106.6403),
    PrayerCity("Tangerang Selatan", -6.2886, 106.7179),
    PrayerCity("Tanjungbalai", 2.9667, 99.8000),
    PrayerCity("Tarakan", 3.3000, 117.6333),
    PrayerCity("Tasikmalaya", -7.3274, 108.2207),
    PrayerCity("Tebing Tinggi", 3.3274, 99.1490),
    PrayerCity("Tegal", -6.8694, 109.1402),
    PrayerCity("Ternate", 0.7906, 127.3842),
    PrayerCity("Yogyakarta", -7.7956, 110.3695),
    PrayerCity("Kabupaten Muaro Jambi (Sengeti)", -1.4589, 103.4897),
    PrayerCity("Kabupaten Batanghari (Muara Bulian)", -1.7167, 103.2500),
    PrayerCity("Kabupaten Bungo (Muara Bungo)", -1.4917, 102.1333),
    PrayerCity("Kabupaten Kerinci (Siulak)", -2.0833, 101.5000),
    PrayerCity("Kabupaten Merangin (Bangko)", -2.0667, 102.2667),
    PrayerCity("Kabupaten Sarolangun", -2.3000, 102.7000),
    PrayerCity("Kabupaten Tanjung Jabung Barat (Kuala Tungkal)", -0.8167, 103.4667),
    PrayerCity("Kabupaten Tanjung Jabung Timur (Muara Sabak)", -1.1333, 103.8333),
    PrayerCity("Kabupaten Tebo (Muara Tebo)", -1.4667, 102.4500),
    PrayerCity("Kabupaten Deli Serdang (Lubuk Pakam)", 3.5667, 98.8667),
    PrayerCity("Kabupaten Sleman", -7.7167, 110.3556),
    PrayerCity("Kabupaten Bantul", -7.8881, 110.3289),
    PrayerCity("Kabupaten Badung (Mangupura)", -8.5833, 115.1833),
    PrayerCity("Kabupaten Gianyar", -8.5333, 115.3333),
    PrayerCity("Kabupaten Gowa (Sungguminasa)", -5.2000, 119.4500)
)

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
    var splash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(5000)
        splash = false
    }
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest,
            secondary = Gold,
            background = Cream,
            surface = Color.White
        )
    ) {
        if (splash) SplashScreen() else MainDashboard()
    }
}

@Composable
fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(Forest), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(104.dp).background(Color(0xFF1C5949), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.NightsStay, null, tint = Gold, modifier = Modifier.size(58.dp))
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
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("azan_settings", Context.MODE_PRIVATE)
    }

    var tab by rememberSaveable { mutableIntStateOf(0) }

    var latitude by rememberSaveable {
        mutableDoubleStateOf(
            prefs.getFloat("latitude", Float.NaN).toDouble()
        )
    }

    var longitude by rememberSaveable {
        mutableDoubleStateOf(
            prefs.getFloat("longitude", Float.NaN).toDouble()
        )
    }

    var locationName by rememberSaveable {
        mutableStateOf(
            prefs.getString("location_name", "Lokasi belum dipilih")
                ?: "Lokasi belum dipilih"
        )
    }

    var locationMessage by rememberSaveable {
        mutableStateOf("Gunakan GPS atau cari kota manual")
    }

    var manualMode by rememberSaveable {
        mutableStateOf(false)
    }

    var offsetMinutes by rememberSaveable {
        mutableIntStateOf(prefs.getInt("offset", 0))
    }

    var asrFactor by rememberSaveable {
        mutableIntStateOf(prefs.getInt("asr_factor", 1))
    }

    var fajrReminder by rememberSaveable {
        mutableStateOf(prefs.getBoolean("subuh", true))
    }

    var dhuhrReminder by rememberSaveable {
        mutableStateOf(prefs.getBoolean("zuhur", true))
    }

    var asrReminder by rememberSaveable {
        mutableStateOf(prefs.getBoolean("asar", true))
    }

    var maghribReminder by rememberSaveable {
        mutableStateOf(prefs.getBoolean("magrib", true))
    }

    var ishaReminder by rememberSaveable {
        mutableStateOf(prefs.getBoolean("isya", true))
    }

    // Meminta izin notifikasi pada Android 13 ke atas.
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

    LaunchedEffect(Unit) {
        if (
            android.os.Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

    // Simpan seluruh pengaturan dan perbarui jadwal azan.
    LaunchedEffect(
        latitude,
        longitude,
        locationName,
        offsetMinutes,
        asrFactor,
        fajrReminder,
        dhuhrReminder,
        asrReminder,
        maghribReminder,
        ishaReminder
    ) {
        prefs.edit()
            .putFloat("latitude", latitude.toFloat())
            .putFloat("longitude", longitude.toFloat())
            .putString("location_name", locationName)
            .putInt("offset", offsetMinutes)
            .putInt("asr_factor", asrFactor)
            .putBoolean("subuh", fajrReminder)
            .putBoolean("zuhur", dhuhrReminder)
            .putBoolean("asar", asrReminder)
            .putBoolean("magrib", maghribReminder)
            .putBoolean("isya", ishaReminder)
            .apply()

        if (latitude.isFinite() && longitude.isFinite()) {
            AzanScheduler.scheduleAll(context)
        }
    }

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    tab == 0,
                    { tab = 0 },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Beranda") }
                )

                NavigationBarItem(
                    tab == 1,
                    { tab = 1 },
                    icon = { Icon(Icons.Default.CalendarMonth, null) },
                    label = { Text("Kalender") }
                )

                NavigationBarItem(
                    tab == 2,
                    { tab = 2 },
                    icon = { Icon(Icons.Default.NotificationsActive, null) },
                    label = { Text("Adzan") }
                )

                NavigationBarItem(
                    tab == 3,
                    { tab = 3 },
                    icon = { Icon(Icons.Default.Settings, null) },
                    label = { Text("Pengaturan") }
                )
            }
        }
    ) { padding ->

        when (tab) {
            0 -> HomePage(
                Modifier.padding(padding),
                latitude,
                longitude,
                locationName,
                locationMessage,
                onLocation = { lat, lon, name, message ->
                    latitude = lat
                    longitude = lon
                    locationName = name
                    locationMessage = message
                    manualMode = message.contains("manual", true)
                },
                offsetMinutes = offsetMinutes,
                asrFactor = asrFactor
            )

            1 -> CalendarPage(
                Modifier.padding(padding),
                latitude,
                longitude,
                offsetMinutes,
                asrFactor
            )

            2 -> AdzanPage(
                Modifier.padding(padding),
                listOf(
                    fajrReminder,
                    dhuhrReminder,
                    asrReminder,
                    maghribReminder,
                    ishaReminder
                ),
                { index, value ->
                    when (index) {
                        0 -> fajrReminder = value
                        1 -> dhuhrReminder = value
                        2 -> asrReminder = value
                        3 -> maghribReminder = value
                        4 -> ishaReminder = value
                    }
                }
            )

            else -> SettingsPage(
                Modifier.padding(padding),
                locationName,
                latitude,
                longitude,
                offsetMinutes,
                asrFactor,
                onLocation = { city ->
                    latitude = city.latitude
                    longitude = city.longitude
                    locationName = city.name
                    locationMessage = "Lokasi dipilih secara manual"
                    manualMode = true
                },
                onOffset = {
                    offsetMinutes = it
                },
                onAsr = {
                    asrFactor = it
                }
            )
        }
    }
}
@Composable
fun HomePage(
    modifier: Modifier,
    latitude: Double,
    longitude: Double,
    locationName: String,
    locationMessage: String,
    onLocation: (Double, Double, String, String) -> Unit,
    offsetMinutes: Int,
    asrFactor: Int
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var gpsMessage by remember { mutableStateOf("") }
    val hasLocation = latitude.isFinite() && longitude.isFinite()

    fun applyLocation(location: Location) {
        onLocation(location.latitude, location.longitude, "Mendeteksi nama lokasi...", "Lokasi GPS berhasil ditemukan")
        scope.launch {
            val name = resolveLocationName(context, location)
            onLocation(location.latitude, location.longitude, name, "Lokasi GPS berhasil ditemukan")
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result[Manifest.permission.ACCESS_FINE_LOCATION] == true || result[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            gpsMessage = "Sedang mencari lokasi..."
            requestDeviceLocation(context, ::applyLocation) { gpsMessage = "Lokasi belum ditemukan. Periksa GPS." }
        } else gpsMessage = "Izin lokasi ditolak. Kamu tetap bisa memilih kota di Pengaturan."
    }

    fun startGps() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            gpsMessage = "Sedang mencari lokasi..."
            requestDeviceLocation(context, ::applyLocation) { gpsMessage = "Lokasi belum ditemukan. Periksa GPS." }
        } else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    LaunchedEffect(Unit) {
        if (!hasLocation) startGps()
        while (true) { now = System.currentTimeMillis(); delay(1000) }
    }

    val calendar = Calendar.getInstance().apply { timeInMillis = now }
    val prayerTimes = remember(latitude, longitude, calendar.get(Calendar.YEAR), calendar.get(Calendar.DAY_OF_YEAR), asrFactor) {
        if (hasLocation) PrayerCalculator.calculate(latitude, longitude, calendar, asrFactor.toDouble()) else null
    }
    val prayerList = prayerTimes?.let {
        listOf("Subuh" to it.subuh, "Zuhur" to it.dzuhur, "Asar" to it.ashar, "Magrib" to it.maghrib, "Isya" to it.isya)
            .map { pair -> pair.first to (pair.second + offsetMinutes / 60.0) }
    } ?: emptyList()
    val nextPrayer = prayerList.firstOrNull { (_, hour) -> hour.isFinite() && prayerTarget(now, hour, false) > now }
    val target = if (nextPrayer != null) prayerTarget(now, nextPrayer.second, false) else prayerList.firstOrNull()?.let { prayerTarget(now, it.second, true) }
    val nextName = nextPrayer?.first ?: if (target != null) prayerList.firstOrNull()?.first else null
    val countdown = target?.let {
        val seconds = ((it - now) / 1000).coerceAtLeast(0)
        String.format(Locale.getDefault(), "%02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60)
    } ?: "--:--:--"
    val dateText = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date(now))

    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("ASSALAMUALAIKUM", color = Green, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                    Text("WaktuSholat Indonesia", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(dateText, color = Color.Gray, fontSize = 12.sp)
                }
                Icon(Icons.Default.NightsStay, null, tint = Green, modifier = Modifier.size(32.dp))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("LOKASI SAAT INI", color = Color(0xFFC6D9D0), fontSize = 11.sp, letterSpacing = 1.3.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(locationName, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(if (gpsMessage.isNotBlank()) gpsMessage else locationMessage, color = Color(0xFFD5E3DC), fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { startGps() }, colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                        Icon(Icons.Default.MyLocation, null); Spacer(Modifier.width(6.dp)); Text("Gunakan GPS")
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0x557FA797))
                    Spacer(Modifier.height(14.dp))
                    Text("WAKTU SHOLAT BERIKUTNYA", color = Color(0xFFC6D9D0), fontSize = 11.sp)
                    Text(nextName ?: "--", color = Gold, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(countdown, color = Gold, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text("Hitung mundur menuju waktu salat berikutnya", color = Color(0xFFD5E3DC), fontSize = 11.sp)
                }
            }
        }
        item { Text("Jadwal sholat hari ini", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        if (!hasLocation) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LocationOn, null, tint = Green, modifier = Modifier.size(36.dp))
                        Text("Menunggu lokasi", color = Ink, fontWeight = FontWeight.Bold)
                        Text("Aktifkan GPS atau cari kota melalui menu Pengaturan.", color = Color.Gray, textAlign = TextAlign.Center, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(prayerList) { (name, hour) ->
                PrayerTimeCard(name, hour)
            }
        }
        item {
            Text("Waktu salat dihitung berdasarkan koordinat lokasi. Cocokkan hasilnya dengan jadwal resmi setempat.", color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}


@Composable
fun PrayerTimeCard(name: String, hour: Double) {
    val minutes = ((hour * 60).toInt() % (24 * 60) + (24 * 60)) % (24 * 60)

    val timeText = String.format(
        Locale.getDefault(),
        "%02d:%02d",
        minutes / 60,
        minutes % 60
    )

    val imageRes = when (name.lowercase()) {
        "subuh" -> R.drawable.subuh
        "zuhur", "dzuhur" -> R.drawable.zuhur
        "asar" -> R.drawable.asar
        "magrib" -> R.drawable.magrib
        "isya" -> R.drawable.isya
        else -> R.drawable.subuh
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = "Suasana waktu $name",
                modifier = Modifier
                    .width(105.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(14.dp))

            Text(
                name,
                modifier = Modifier.weight(1f),
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                timeText,
                color = Forest,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}



@Composable
fun CalendarPage(
    modifier: Modifier,
    latitude: Double,
    longitude: Double,
    offsetMinutes: Int,
    asrFactor: Int
) {
    var selectedDate by remember {
        mutableStateOf(Calendar.getInstance())
    }
    var hijriMode by rememberSaveable {
        mutableStateOf(false)
    }
    var correctionDays by rememberSaveable {
        mutableIntStateOf(0)
    }

    val date = selectedDate.clone() as Calendar

    val selectedHijri = HijriCalendarConverter.fromGregorian(
        date,
        correctionDays
    )

    val monthDates = remember(date.get(Calendar.YEAR), date.get(Calendar.MONTH), hijriMode, selectedHijri.year, selectedHijri.month) {
        val result = mutableListOf<Calendar>()

        if (!hijriMode) {
            val first = date.clone() as Calendar
            first.set(Calendar.DAY_OF_MONTH, 1)

            val max = first.getActualMaximum(Calendar.DAY_OF_MONTH)

            for (day in 1..max) {
                result.add(
                    (first.clone() as Calendar).apply {
                        set(Calendar.DAY_OF_MONTH, day)
                    }
                )
            }
        } else {
            var first = date.clone() as Calendar

            repeat(35) {
                val previous = first.clone() as Calendar
                previous.add(Calendar.DAY_OF_MONTH, -1)

                val previousHijri =
                    HijriCalendarConverter.fromGregorian(previous, correctionDays)

                val currentHijri =
                    HijriCalendarConverter.fromGregorian(first, correctionDays)

                if (
                    previousHijri.month == currentHijri.month &&
                    previousHijri.year == currentHijri.year
                ) {
                    first = previous
                }
            }

            repeat(31) { index ->
                val current = (first.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_MONTH, index)
                }

                val h = HijriCalendarConverter.fromGregorian(
                    current,
                    correctionDays
                )

                if (
                    h.month == selectedHijri.month &&
                    h.year == selectedHijri.year
                ) {
                    result.add(current)
                }
            }
        }

        result
    }

    val firstDate = monthDates.firstOrNull()
    val startOffset = firstDate?.let {
        (it.get(Calendar.DAY_OF_WEEK) + 5) % 7
    } ?: 0

    val prayer = if (latitude.isFinite() && longitude.isFinite()) {
        PrayerCalculator.calculate(
            latitude,
            longitude,
            date,
            asrFactor.toDouble()
        )
    } else null

    val names = listOf("Subuh", "Zuhur", "Asar", "Magrib", "Isya")

    val hours = prayer?.let {
        listOf(it.subuh, it.dzuhur, it.ashar, it.maghrib, it.isya)
    }

    val event = HijriEvents.getEvent(
        selectedHijri.day,
        selectedHijri.month
    )

    val monthText = if (hijriMode) {
        "${selectedHijri.monthName()} ${selectedHijri.year} H"
    } else {
        SimpleDateFormat(
            "MMMM yyyy",
            Locale("id", "ID")
        ).format(date.time)
    }

    fun changeMonth(direction: Int) {
        val newDate = date.clone() as Calendar

        if (!hijriMode) {
            newDate.add(Calendar.MONTH, direction)
            newDate.set(Calendar.DAY_OF_MONTH, 1)
        } else {
            val oldMonth = selectedHijri.month
            val oldYear = selectedHijri.year

            newDate.add(
                Calendar.DAY_OF_MONTH,
                if (direction > 0) 30 else -30
            )

            var attempts = 0

            while (attempts < 35) {
                val h = HijriCalendarConverter.fromGregorian(
                    newDate,
                    correctionDays
                )

                if (
                    h.month != oldMonth ||
                    h.year != oldYear
                ) {
                    break
                }

                newDate.add(
                    Calendar.DAY_OF_MONTH,
                    if (direction > 0) 1 else -1
                )

                attempts++
            }

            repeat(35) {
                val previous = newDate.clone() as Calendar
                previous.add(Calendar.DAY_OF_MONTH, -1)

                val h = HijriCalendarConverter.fromGregorian(
                    previous,
                    correctionDays
                )

                val current = HijriCalendarConverter.fromGregorian(
                    newDate,
                    correctionDays
                )

                if (
                    h.month == current.month &&
                    h.year == current.year
                ) {
                    newDate.add(Calendar.DAY_OF_MONTH, -1)
                }
            }
        }

        selectedDate = newDate
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "Kalender",
            color = Ink,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Lihat tanggal Masehi dan Hijriyah beserta jadwal salat.",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !hijriMode,
                onClick = { hijriMode = false },
                label = { Text("Masehi") }
            )

            FilterChip(
                selected = hijriMode,
                onClick = { hijriMode = true },
                label = { Text("Hijriyah") }
            )
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Forest
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { changeMonth(-1) }
                    ) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            null,
                            tint = Color.White
                        )
                    }

                    Text(
                        monthText,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = { changeMonth(1) }
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            null,
                            tint = Color.White
                        )
                    }
                }

                Row(
                    Modifier.fillMaxWidth()
                ) {
                    listOf(
                        "Sen", "Sel", "Rab", "Kam",
                        "Jum", "Sab", "Min"
                    ).forEach {
                        Text(
                            it,
                            color = Gold,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val cells = List(startOffset) { null } + monthDates

                for (week in 0..5) {
                    Row(Modifier.fillMaxWidth()) {
                        for (col in 0..6) {
                            val index = week * 7 + col
                            val cellDate = cells.getOrNull(index)

                            if (cellDate == null) {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            } else {
                                val h = HijriCalendarConverter.fromGregorian(
                                    cellDate,
                                    correctionDays
                                )

                                val isSelected =
                                    cellDate.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                                    cellDate.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)

                                val marked = HijriEvents.getEvent(
                                    h.day,
                                    h.month
                                ) != null

                                Box(
                                    Modifier
                                        .weight(1f)
                                        .padding(2.dp)
                                        .aspectRatio(1f)
                                        .background(
                                            if (isSelected) Gold else Color.Transparent,
                                            CircleShape
                                        )
                                        .clickable {
                                            selectedDate =
                                                cellDate.clone() as Calendar
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            if (hijriMode) h.day.toString()
                                            else cellDate.get(Calendar.DAY_OF_MONTH).toString(),
                                            color = if (isSelected) Forest else Color.White,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )

                                        if (marked) {
                                            Box(
                                                Modifier
                                                    .size(4.dp)
                                                    .background(
                                                        Gold,
                                                        CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    SimpleDateFormat(
                        "EEEE, dd MMMM yyyy",
                        Locale("id", "ID")
                    ).format(date.time),
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Text(
                    selectedHijri.formatted(),
                    color = Green,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                if (event != null) {
                    Text(
                        "★ $event",
                        color = Green,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                HorizontalDivider()

                Text(
                    "Koreksi tanggal Hijriyah",
                    color = Ink,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Penyesuaian: ${if (correctionDays > 0) "+" else ""}$correctionDays hari",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )

                    Row {
                        IconButton(
                            onClick = {
                                correctionDays =
                                    (correctionDays - 1).coerceAtLeast(-1)
                            }
                        ) {
                            Icon(Icons.Default.Remove, null)
                        }

                        IconButton(
                            onClick = {
                                correctionDays =
                                    (correctionDays + 1).coerceAtMost(1)
                            }
                        ) {
                            Icon(Icons.Default.Add, null)
                        }
                    }
                }
            }
        }

        Text(
            "Jadwal salat pada tanggal terpilih",
            color = Ink,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )

        if (hours == null) {
            Text(
                "Pilih lokasi GPS atau kota melalui menu Pengaturan untuk melihat jadwal.",
                color = Color.Gray
            )
        } else {
            names.zip(hours).forEach { (name, hour) ->
                PrayerTimeCard(
                    name,
                    hour + offsetMinutes / 60.0
                )
            }
        }

        Text(
            "Konversi Hijriyah dihitung secara offline dan dapat berbeda satu hari dari kalender resmi Kementerian Agama. Gunakan koreksi tanggal jika diperlukan.",
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}


@Composable
fun AdzanPage(
    modifier: Modifier,
    reminders: List<Boolean>,
    onChange: (Int, Boolean) -> Unit
) {
    val names = listOf(
        "Subuh",
        "Zuhur",
        "Asar",
        "Magrib",
        "Isya"
    )

    val descriptions = listOf(
        "Azan otomatis waktu Subuh",
        "Azan otomatis waktu Zuhur",
        "Azan otomatis waktu Asar",
        "Azan otomatis waktu Magrib",
        "Azan otomatis waktu Isya"
    )

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "Pengaturan Adzan",
            color = Ink,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Aktifkan atau matikan azan otomatis untuk setiap waktu salat.",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Forest
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.NotificationsActive,
                    null,
                    tint = Gold,
                    modifier = Modifier.size(34.dp)
                )

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        "Azan otomatis",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Suara azan akan diputar sesuai jadwal salat ketika fitur diaktifkan.",
                        color = Color(0xFFD5E3DC),
                        fontSize = 11.sp
                    )
                }
            }
        }

        names.forEachIndexed { index, name ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 10.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        Modifier.weight(1f)
                    ) {
                        Text(
                            name,
                            color = Ink,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            descriptions[index],
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }

                    Switch(
                        checked = reminders[index],
                        onCheckedChange = {
                            onChange(index, it)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsPage(
    modifier: Modifier, locationName: String, latitude: Double, longitude: Double,
    offsetMinutes: Int, asrFactor: Int, onLocation: (PrayerCity) -> Unit,
    onOffset: (Int) -> Unit, onAsr: (Int) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var showCities by remember { mutableStateOf(false) }
    val filtered = remember(query) { cities.filter { it.name.contains(query.trim(), ignoreCase = true) }.take(60) }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Pengaturan", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Lokasi perhitungan", color = Ink, fontWeight = FontWeight.Bold)
                Text(locationName, color = Green, fontSize = 14.sp)
                Text(if (latitude.isFinite()) "Koordinat: ${"%.4f".format(Locale.US, latitude)}, ${"%.4f".format(Locale.US, longitude)}" else "Belum ada koordinat lokasi", color = Color.Gray, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it; showCities = true },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Cari kota atau kabupaten") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    placeholder = { Text("Contoh: Jambi, Muaro Jambi, Bandung") }
                )
                if (showCities && query.isNotBlank()) {
                    if (filtered.isEmpty()) Text("Belum ada hasil. Gunakan GPS untuk lokasi yang tidak tercantum.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
                    else LazyColumn(Modifier.heightIn(max = 220.dp)) {
                        items(filtered) { city ->
                            Row(Modifier.fillMaxWidth().clickable {
                                onLocation(city); query = city.name; showCities = false
                            }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationCity, null, tint = Green)
                                Spacer(Modifier.width(10.dp))
                                Text(city.name, color = Ink)
                            }
                            HorizontalDivider(color = Color(0xFFECECE6))
                        }
                    }
                }
                TextButton(onClick = { query = ""; showCities = false }) { Text("Bersihkan pencarian") }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Koreksi waktu salat", color = Ink, fontWeight = FontWeight.Bold)
                Text("Penyesuaian berlaku untuk semua waktu salat.", color = Color.Gray, fontSize = 11.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Koreksi menit: $offsetMinutes", color = Ink)
                    Row {
                        IconButton(onClick = { onOffset((offsetMinutes - 1).coerceAtLeast(-30)) }) { Icon(Icons.Default.Remove, null) }
                        IconButton(onClick = { onOffset((offsetMinutes + 1).coerceAtMost(30)) }) { Icon(Icons.Default.Add, null) }
                    }
                }
                HorizontalDivider()
                Text("Metode Asar", color = Ink, fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = asrFactor == 1, onClick = { onAsr(1) })
                    Text("Standar", color = Ink)
                    Spacer(Modifier.width(14.dp))
                    RadioButton(selected = asrFactor == 2, onClick = { onAsr(2) })
                    Text("Hanafi", color = Ink)
                }
                Text("Metode ini hanya mengubah faktor perhitungan waktu Asar. Metode sudut Subuh/Isya masih mengikuti kalkulator saat ini.", color = Color.Gray, fontSize = 11.sp)
            }
        }
        Text("Lokasi GPS tetap dapat digunakan walaupun nama kota tidak tersedia dalam daftar manual.", color = Green, fontSize = 12.sp)
    }
}

private fun prayerTarget(now: Long, hour: Double, tomorrow: Boolean): Long {
    val totalMinutes = ((hour * 60).toInt() % (24 * 60) + (24 * 60)) % (24 * 60)
    return Calendar.getInstance().apply {
        timeInMillis = now
        if (tomorrow) add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, totalMinutes / 60)
        set(Calendar.MINUTE, totalMinutes % 60)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun requestDeviceLocation(context: Context, onResult: (Location) -> Unit, onFailure: () -> Unit) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    try {
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        val last = providers.mapNotNull { provider ->
            try { manager.getLastKnownLocation(provider) } catch (_: Exception) { null }
        }.minByOrNull { it.accuracy }
        if (last != null) { onResult(last); return }
        val provider = providers.firstOrNull { try { manager.isProviderEnabled(it) } catch (_: Exception) { false } }
        if (provider == null) { onFailure(); return }
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                try { manager.removeUpdates(this) } catch (_: Exception) {}
                onResult(location)
            }
            @Deprecated("Deprecated in Android")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
    } catch (_: SecurityException) { onFailure() } catch (_: Exception) { onFailure() }
}

private suspend fun resolveLocationName(context: Context, location: Location): String = withContext(Dispatchers.IO) {
    try {
        if (!Geocoder.isPresent()) return@withContext "Lokasi GPS"
        val geocoder = Geocoder(context, Locale("id", "ID"))
        @Suppress("DEPRECATION")
        val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
        val address = addresses?.firstOrNull()
        address?.subAdminArea ?: address?.locality ?: address?.adminArea ?: "Lokasi GPS"
    } catch (_: Exception) { "Lokasi GPS" }
}
