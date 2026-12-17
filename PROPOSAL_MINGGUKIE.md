# Proposal Proyek Akhir — MingguKie

## 1. Identitas dan Ide
- **Nama Aplikasi**: **MingguKie** (Pengelola Agenda Mingguan Lokal)
- **Anggota Kelompok**: Veris Fajar Rifa'i
- **Pengguna Spesifik**: Mahasiswa yang memiliki jadwal tugas, praktikum, presentasi, dan kegiatan organisasi mingguan yang sering menumpuk.
- **Rumusan Masalah**:
  Mahasiswa sering lupa tenggat pengumpulan tugas atau jadwal presentasi mingguan karena catatan tersebar di chat dan kertas. Aplikasi ini membantu mencatat seluruh agenda mingguan secara 100% lokal tanpa internet, lengkap dengan hitung mundur hari/jam serta pengingat notifikasi bergetar dan bersuara.

## 2. Fitur Utama (MoSCoW)
- **Must Have**:
  1. Tambah agenda mingguan (`judulAgenda`, `kategori`, `tanggalTarget`, `jamTarget`, `prioritas`, `catatanPersiapan`).
  2. Daftar agenda dengan ringkasan jumlah belum selesai, badge prioritas berwarna, dan hitung mundur otomatis (`H-X`, `Hari ini`, `Jam/Menit`, `Lewat X hari`).
  3. Detail agenda untuk melihat catatan persiapan, mengubah status selesai/belum, menyimpan perubahan, dan menghapus agenda.
  4. Penyimpanan 100% lokal menggunakan Room Database.
- **Should Have**:
  1. Filter daftar agenda berdasarkan status (**Semua**, **Belum Selesai**, **Selesai**) menggunakan `ChipGroup`.
  2. Pengingat notifikasi lokal terjadwal (`AlarmManager` + `BroadcastReceiver`) dengan suara dan getar (`VIBRATE`), serta `Toast` realtime saat agenda disimpan.
- **Could Have**:
  1. Ekspor/berbagi ringkasan agenda ke teks.
- **Won't Have**:
  1. Sinkronisasi cloud / login akun / server backend.
  2. Kolaborasi multi-pengguna realtime.

## 3. Sumber Data (100% Lokal — Room Database)
- **Database**: `minggukie_database` (`AppDatabase`)
- **Tabel**: `agenda_mingguan` (`AgendaEntity`)
  - `id`: `Int` (PrimaryKey, `autoGenerate = true`)
  - `judulAgenda`: `String`
  - `kategori`: `String` (`Tugas`, `Praktikum`, `Presentasi`, `Organisasi`)
  - `tanggalTarget`: `String` (`YYYY-MM-DD`)
  - `jamTarget`: `String` (`HH:mm`)
  - `prioritas`: `String` (`Tinggi`, `Sedang`, `Rendah`)
  - `catatanPersiapan`: `String`
  - `sudahSelesai`: `Boolean`
- **Keadaan Gagal & Izin**:
  - **Data kosong**: Menampilkan pesan *empty state* yang jelas di `MainActivity`.
  - **Input kosong**: Validasi pada `TambahAgendaActivity` menampilkan error & `Toast`, penyimpanan dibatalkan tanpa *crash*.
  - **Izin `POST_NOTIFICATIONS` (API 33+) ditolak**: Aplikasi tetap berjalan normal menampilkan daftar agenda dan hitung mundur tanpa *force close*.

## 4. Arsitektur 3 Layar & Alur Navigasi
1. **Layar 1 — `MainActivity` (Daftar Agenda)**:
   - Menampilkan header, ringkasan jumlah belum selesai, filter `ChipGroup`, `RecyclerView` agenda, *empty state*, dan FAB `+`.
   - Klik item → ke `DetailAgendaActivity`. Klik FAB `+` → ke `TambahAgendaActivity`.
2. **Layar 2 — `DetailAgendaActivity` (Detail & Aksi)**:
   - Menampilkan detail agenda, hitung mundur hari & jam, edit `catatanPersiapan`, tombol ubah status selesai/belum, simpan perubahan, hapus agenda, dan tombol **Kembali** (`finish()`).
3. **Layar 3 — `TambahAgendaActivity` (Form Tambah)**:
   - Input judul, `DatePickerDialog` (`YYYY-MM-DD`), `TimePickerDialog` (`HH:mm`), `Spinner` kategori & prioritas, catatan persiapan, tombol simpan (beserta penjadwalan alarm tepat waktu `AlarmManager.setAlarmClock` + `Toast` realtime), dan tombol **Kembali** (`finish()`).
4. **Layar 4 — `PengaturanActivity` (Pengaturan Pengingat)**:
   - Mengatur suara alarm (On/Off), getar (On/Off), pilihan nada (*Alarm Default*, *Nada Dering*, *Notifikasi Standar*) via `SharedPreferences` (`PrefsHelper`), serta tombol **Uji Suara & Getar** (berhenti otomatis 3 detik).

## 5. Rencana Kerja P13–P16
| Minggu | Fokus | Target | Bukti Selesai |
|---|---|---|---|
| P13 | Proposal | Ide, MoSCoW, skema Room, 3+ layar, presentasi | `PROPOSAL_MINGGUKIE.md` + repo awal |
| P14 | Pengembangan | Layar terhubung, Room CRUD, hitung mundur, alarm `setAlarmClock` & pengaturan | Aplikasi jalan di HP + commit berkala |
| P15 | Pengujian | Uji input kosong, data kosong, izin ditolak, dan ketepatan alarm | Catatan hasil uji + perbaikan |
| P16 | UAS Demo | Demo langsung ±3 menit + pengumpulan akhir | Demo di HP + laporan akhir |

## 6. Ide Pengembangan Lanjutan (Untuk Tim Lain / Versi Berikutnya)
1. **Sinkronisasi Cloud & Backup**: Menambahkan login akun dan backup otomatis ke Firebase/REST API agar agenda tetap aman saat ganti perangkat.
2. **Kolaborasi Tim / Kelas**: Berbagi agenda kelompok atau jadwal praktikum antar anggota tim dengan kode undangan.
3. **Widget Home Screen**: Menampilkan daftar 3 agenda terdekat (`H-X`) langsung di layar utama HP tanpa membuka aplikasi.
4. **Integrasi Kalender & Ekspor**: Sinkronisasi dua arah dengan Google Calendar serta ekspor ringkasan mingguan ke PDF/WhatsApp.
5. **Mode Fokus (Pomodoro)**: Menambahkan timer belajar terintegrasi pada setiap item agenda tugas.
