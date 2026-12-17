# Proposal Proyek Akhir — MingguKie

## 1. Identitas
- Nama aplikasi: MingguKie — Pengelola Agenda Mingguan Lokal
- Anggota (maksimal 3 orang):
  1. Veris Wiguna — [24091012]
  2. Fajar Rahmadani — [24091013]
  3. M. Rifa'i Ramadhani — [24091004]
- Repository: https://github.com/veriswiguna/MingguKie

## 2. Masalah dan Pengguna
- Pengguna: mahasiswa yang punya banyak tugas, praktikum, presentasi,
  dan kegiatan organisasi dalam satu minggu. Aplikasi dipakai saat
  menyusun agenda minggu depan dan saat di kampus untuk melihat agenda
  terdekat serta menerima pengingat.
- Masalah: mahasiswa sering lupa tenggat tugas atau jadwal presentasi
  karena catatannya tersebar di chat dan kertas. Akibatnya tugas
  terlambat dikumpulkan atau persiapan tidak sempat dilakukan.
- Solusi: aplikasi mencatat seluruh agenda mingguan secara lokal tanpa
  internet, menampilkan hitung mundur dan prioritas, serta membunyikan
  pengingat tepat waktu dengan suara dan getar.

## 3. Fitur Utama (MoSCoW)
- Must have (maksimal 3-4):
  1. Tambah agenda mingguan (judul, kategori, tanggal target, jam target,
     prioritas, catatan persiapan).
  2. Daftar agenda dengan ringkasan jumlah yang belum selesai, badge
     prioritas berwarna, dan hitung mundur otomatis (H-X, Hari ini,
     jam/menit, Lewat X hari).
  3. Detail agenda: melihat catatan persiapan, mengubah status
     selesai/belum, menyimpan perubahan, dan menghapus agenda.
  4. Penyimpanan seluruh agenda secara lokal dengan Room Database.
- Should have:
  1. Filter daftar agenda berdasarkan status (Semua, Belum Selesai,
     Selesai).
  2. Pengingat terjadwal pada waktu target dengan suara dan getar, serta
     Toast saat agenda disimpan; pengaturan suara, getar, dan pilihan
     nada, termasuk tombol uji suara dan getar.
  3. Pengingat tetap terjadwal setelah HP dihidupkan ulang, aplikasi
     diperbarui, atau jam perangkat diubah; alarm dibatalkan bila agenda
     dihapus atau ditandai selesai.
- Could have: ekspor atau bagikan ringkasan agenda sebagai teks.
- Won't have (sengaja tidak dikerjakan): sinkronisasi cloud, akun dan
  login, dan server backend; kolaborasi multi-pengguna real-time;
  widget layar utama dan integrasi kalender.
- Fitur eksploratif: pengingat terjadwal dengan notifikasi, suara, dan
  getar menggunakan AlarmManager (setAlarmClock) dan BroadcastReceiver.
  Izin yang dibutuhkan: POST_NOTIFICATIONS (Android 13 ke atas), VIBRATE,
  USE_FULL_SCREEN_INTENT (tampil penuh layar saat layar mati),
  RECEIVE_BOOT_COMPLETED (jadwalkan ulang alarm setelah restart), dan
  REQUEST_IGNORE_BATTERY_OPTIMIZATIONS (meminta pengecualian penghematan
  baterai agar alarm tidak tertahan; diminta satu kali dengan penjelasan).
  Penanganan bila POST_NOTIFICATIONS ditolak: aplikasi menampilkan Toast
  penjelasan dan notifikasi di luar aplikasi tidak ditampilkan. Pengingat
  berbentuk popup dengan suara dan getar tetap muncul selama aplikasi
  terbuka. Daftar agenda dan hitung mundur tetap berjalan normal tanpa
  force close.

## 4. Sumber Data
- Sumber utama: lokal
- Bila lokal:
  - Room: database `minggukie_database`, tabel `agenda_mingguan` dengan
    kolom id (kunci utama, otomatis), judulAgenda, kategori (Tugas,
    Praktikum, Presentasi, Organisasi), tanggalTarget (YYYY-MM-DD),
    jamTarget (HH:mm), prioritas (Tinggi, Sedang, Rendah),
    catatanPersiapan, dan sudahSelesai.
    Layar yang membaca: Daftar Agenda (daftar, filter, ringkasan,
    hitung mundur) dan Detail Agenda.
    Layar yang menulis: Tambah Agenda (menambah baris) dan Detail Agenda
    (mengubah catatan dan status, menghapus baris).
  - SharedPreferences (pengaturan pengingat): suara aktif, getar aktif,
    dan jenis nada.
    Layar yang menulis: Pengaturan.
    Pembaca: Pengaturan dan penerima pengingat saat alarm berbunyi.
- Bila API: tidak dipakai.
- Keadaan gagal:
  - Data kosong: Daftar Agenda menampilkan pesan kosong yang jelas.
  - Input kosong atau tidak valid: judul dan tanggal wajib diisi; bila
    kosong, Tambah Agenda menampilkan pesan kesalahan dan Toast,
    penyimpanan dibatalkan tanpa crash. Jam yang dikosongkan memakai
    nilai bawaan 23:59.
  - Izin notifikasi ditolak: lihat penanganan di bagian Fitur Utama.
  - Penghematan baterai membatasi aplikasi: alarm bisa tertahan; pengguna
    diarahkan ke pengaturan baterai dan hitung mundur tetap tampil.
  - Agenda dengan waktu yang sudah lewat: hitung mundur menampilkan
    "Lewat X hari" dan tidak menjadwalkan alarm yang tidak berguna.

## 5. Sketsa Layar dan Alur Navigasi
- Layar 1 Daftar Agenda: judul aplikasi, tombol "Pengaturan" di
  header, ringkasan jumlah agenda belum selesai, filter (Semua, Belum
  Selesai, Selesai), daftar agenda dengan badge prioritas dan hitung
  mundur, pesan kosong, dan tombol tambah (+).
- Layar 2 Detail Agenda: judul, kategori, tanggal dan jam, hitung
  mundur, kolom catatan persiapan, tombol ubah status selesai/belum,
  tombol Simpan, tombol Hapus, dan tombol Kembali.
- Layar 3 Tambah Agenda: kolom judul, pemilih tanggal dan jam, pilihan
  kategori dan prioritas, catatan persiapan, tombol Simpan (menjadwalkan
  pengingat), dan tombol Kembali.
- Layar 4 Pengaturan: pengaturan suara (aktif/nonaktif), getar
  (aktif/nonaktif), pilihan nada, tombol uji suara dan getar (berhenti
  otomatis setelah 3 detik), dan tombol Kembali.
- Alur: Layar 1 --ketuk agenda--> Layar 2; Layar 1 --tombol (+)-->
  Layar 3; Layar 1 --tombol "Pengaturan"--> Layar 4. Dari Layar 2,
  3, dan 4 kembali ke Layar 1 dengan tombol Kembali (finish). Setelah
  Simpan di Layar 3, aplikasi kembali ke Layar 1. Tidak ada layar buntu.
- Foto sketsa kertas 4 layar:


## 6. Rencana Kerja dan Pembagian Tugas
- P13 Proposal: proposal disetujui dan direvisi sesuai masukan,
  repository dibuat, kerangka aplikasi awal dan proposal ter-commit.
  Bukti: dokumen proposal dan commit awal di repository.
- P14 Pengembangan: empat layar terhubung, CRUD Room berfungsi, hitung
  mundur, filter, serta pengingat dan pengaturan berjalan di HP asli;
  fitur Must have lebih dulu, lalu Should have. Bukti: aplikasi
  terpasang dan berjalan di HP; commit berkala per bagian.
- P15 Pengujian: uji input kosong, data kosong, izin notifikasi
  ditolak, agenda dengan waktu lewat, dan ketepatan alarm (diuji dengan
  agenda beberapa menit ke depan, termasuk saat layar mati); perbaiki
  temuan; fitur Could hanya bila inti lolos. Bukti: catatan hasil uji
  (lolos/gagal) dan perbaikan ter-commit.
- P16 UAS: demo langsung perjalanan pengguna utama ±3 menit (tambah
  agenda, lihat daftar dan hitung mundur, pengingat berbunyi, satu
  keadaan gagal tertangani) dan laporan akhir. Bukti: demo di HP dan
  laporan akhir terkumpul.
- Pembagian tugas (per bagian aplikasi, agar tiap anggota punya file
  sendiri dan konflik commit kecil):
  1. Veris Wiguna: Layar 1 Daftar Agenda (`MainActivity`,
     `AgendaAdapter`), filter, ringkasan, hitung mundur (`DateUtils`),
     pemilik repository, README, dan penggabungan commit.
  2. Fajar Rahmadani: pengingat (`ReminderScheduler`,
     `AgendaReminderReceiver`, `BootReceiver`, `NotificationHelper`,
     `BatteryHelper`), Layar 4 Pengaturan (`PengaturanActivity`,
     `PrefsHelper`), ikon/logo aplikasi, dan pengujian ketepatan alarm.
  3. M. Rifa'i Ramadhani: Room (`AgendaEntity`, `AgendaDao`,
     `AppDatabase`), Layar 2 Detail Agenda (`DetailAgendaActivity`),
     Layar 3 Tambah Agenda (`TambahAgendaActivity`) beserta validasi
     input, dan pencatatan hasil pengujian P15.
     Setiap anggota commit dari akun GitHub sendiri dan siap menjelaskan
     bagian yang ia pegang saat demo.

## 7. Risiko dan Rencana Cadangan
1. Risiko: versi Gradle, plugin Android (AGP), atau Android Studio yang
   dipakai anggota berbeda sehingga proyek gagal sinkronisasi atau gagal
   dibangun di komputer lain.
   Cadangan: versi Gradle dan plugin dicatat di README repository dan
   tidak diubah tanpa kesepakatan; proyek diuji di-clone dan dibuka dari
   awal di komputer anggota lain sebelum P14 berakhir.
2. Risiko: konflik penggabungan (merge conflict) di Git karena tiga
   anggota mengubah berkas yang sama, terutama `AndroidManifest.xml` dan
   berkas layout.
   Cadangan: pembagian tugas dibuat per berkas, setiap anggota selalu
   `pull` sebelum mulai bekerja dan `commit` kecil dengan sering; berkas
   bersama seperti manifest hanya diubah satu anggota pada satu waktu
   dan diberi tahu ke kelompok.
3. Risiko: perubahan struktur tabel Room (menambah atau mengubah kolom)
   menghapus data agenda yang sudah tersimpan, karena database memakai
   migrasi destruktif.
   Cadangan: struktur tabel disepakati dan dibekukan sebelum P14
   berjalan jauh; bila harus berubah, hanya satu anggota yang mengubah
   dan data uji dimasukkan ulang; data demo disiapkan sebelum P16.