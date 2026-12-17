# MingguKie

Aplikasi Android untuk mencatat agenda mingguan mahasiswa (tugas, praktikum, presentasi, kegiatan organisasi) secara lokal tanpa internet, lengkap dengan hitung mundur dan pengingat tepat waktu.

Proyek akhir mata kuliah Pemrograman Mobile. Proposal lengkap ada di [PROPOSAL_MINGGUKIE.md](PROPOSAL_MINGGUKIE.md).

## Anggota Kelompok

| Nama | Bagian |
|---|---|
| Veris Wiguna | Layar Daftar Agenda, filter, hitung mundur, repository |
| Fajar Rahmadani | Pengingat/notifikasi, Layar Pengaturan, ikon aplikasi |
| M. Rifa'i Ramadhani | Room, Layar Detail dan Tambah Agenda |

NIM tercantum di [proposal](PROPOSAL_MINGGUKIE.md).

## Fitur

- Tambah agenda: judul, kategori, tanggal, jam, prioritas, catatan persiapan.
- Daftar agenda dengan badge prioritas dan hitung mundur otomatis (H-X, Hari ini, jam/menit, Lewat X hari).
- Filter: Semua, Belum Selesai, Selesai.
- Detail agenda: ubah catatan, tandai selesai/belum, hapus.
- Pengingat tepat waktu (suara dan getar) memakai `AlarmManager.setAlarmClock`, tetap terjadwal setelah HP restart.
- Pengaturan pengingat: suara, getar, pilihan nada, uji suara dan getar.
- Data tersimpan lokal dengan Room Database.

## Teknologi dan Versi

| Komponen | Versi |
|---|---|
| Bahasa | Kotlin 2.1.0 |
| Android Gradle Plugin (AGP) | 8.7.3 |
| KSP | 2.1.0-1.0.29 |
| Gradle | Sesuai `gradle/wrapper/gradle-wrapper.properties` (dipakai otomatis oleh wrapper) |
| JDK | 17 |
| compileSdk / targetSdk | 34 |
| minSdk | 24 (Android 7.0) |
| Room | 2.6.1 |
| UI | ViewBinding, Material Components, RecyclerView |

Versi di atas dicatat agar semua anggota memakai lingkungan yang sama. Jangan mengubahnya tanpa kesepakatan kelompok.

## Cara Menjalankan

1. Clone repository:
   ```
   git clone https://github.com/veriswiguna/MingguKie.git
   ```
2. Buka folder proyek di Android Studio, tunggu **Gradle Sync** selesai.
3. Hubungkan HP Android (aktifkan Opsi Pengembang dan USB debugging) atau jalankan emulator.
4. Klik **Run**.

Bila sync gagal dengan pesan versi Gradle tidak cocok dengan plugin Android, ubah `distributionUrl` di `gradle/wrapper/gradle-wrapper.properties` ke `gradle-8.9-bin.zip`, lalu sync ulang.

## Agar Pengingat Berbunyi Tepat Waktu

Beberapa HP membatasi aplikasi yang sudah ditutup. Di HP asli, lakukan:

1. Izinkan notifikasi saat aplikasi pertama kali dibuka (Android 13 ke atas).
2. Pengaturan HP > Aplikasi > MingguKie > Baterai > pilih **Tanpa pembatasan**.
3. Aktifkan **Autostart / Mulai otomatis** (Xiaomi, Oppo, Vivo, Realme).
4. Jangan menutup aplikasi dengan menggesernya dari daftar aplikasi terbaru, karena sebagian HP membatalkan alarm saat itu.

Bila izin notifikasi ditolak, daftar agenda dan hitung mundur tetap berjalan, dan pengingat berbentuk popup muncul selama aplikasi terbuka.

## Struktur Proyek

```
app/src/main/java/com/minggukie/app/
├── data/   AgendaEntity, AgendaDao, AppDatabase (Room)
├── ui/     MainActivity, DetailAgendaActivity, TambahAgendaActivity, PengaturanActivity, AgendaAdapter
└── util/   ReminderScheduler, AgendaReminderReceiver, BootReceiver,
            NotificationHelper, BatteryHelper, PrefsHelper, DateUtils
```

## Catatan

- Struktur tabel Room dibekukan. Database memakai `fallbackToDestructiveMigration`, jadi mengubah kolom menghapus data yang tersimpan.
