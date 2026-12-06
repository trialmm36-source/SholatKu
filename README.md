# WaktuSholat Indonesia — Android Foundation

Fondasi awal aplikasi Android native berbasis Kotlin + Jetpack Compose.

## Yang sudah disiapkan
- Splash screen 5 detik dengan credit `Created by Aditia Hermawan`
- Kerangka navigasi: Beranda, Kalender, Adzan, Pengaturan
- Dashboard awal tanpa jadwal palsu (waktu ditampilkan `--:--` sampai mesin perhitungan ditambahkan)
- Izin Android yang akan diperlukan untuk notifikasi, alarm, dan lokasi
- GitHub Actions untuk membangun APK debug

## Build APK melalui GitHub
1. Buat repository GitHub baru, misalnya `WaktuSholatIndonesia`.
2. Ekstrak seluruh isi ZIP ini.
3. Upload semua file dan folder ke root repository (termasuk folder `.github`).
4. Pastikan branch utama bernama `main`.
5. Buka tab **Actions**, pilih workflow **Build WaktuSholat Indonesia APK**.
6. Setelah selesai, buka hasil run dan unduh artifact `WaktuSholat-Indonesia-debug`.

## Status
Ini adalah fondasi proyek, belum versi aplikasi final. Mesin hitung waktu sholat offline, database kota Indonesia, audio adzan, notifikasi terjadwal, kalender Hijriah, dan pemilihan lokasi akan ditambahkan pada tahap berikutnya.

## Konsep visual fotografi realistis
Beranda kini memiliki lima kartu gambar lokal untuk suasana Subuh, Dzuhur, Ashar, Maghrib, dan Isya. Aset gambar disimpan di `app/src/main/res/drawable-nodpi/`, sehingga tampil tanpa koneksi internet. Jadwal masih berupa placeholder sampai mesin perhitungan waktu sholat dan pemilihan lokasi selesai dibuat.
