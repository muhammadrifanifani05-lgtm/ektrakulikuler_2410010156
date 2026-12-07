# Ekstrakurikuler_2410010156
Muhammad Rifani_2410010156
Aplikasi desktop Java Swing (NetBeans) untuk mengelola data ekstrakurikuler sekolah dengan operasi **Simpan, Ubah, Hapus, dan Tampil** pada 7 tabel MySQL.

## Fitur

- Menu utama (`frameUtama`) dengan satu tombol untuk setiap tabel.
- Setiap tabel punya form sendiri: field input, tombol **Simpan / Ubah / Hapus**, dan tabel data.
- Klik baris pada tabel untuk mengisi semua field.
- Ketik ID pada field pertama, field lain terisi otomatis jika datanya ada.
- Pengecekan duplikasi, validasi field wajib, dan pesan error yang jelas (data kembar, kode yang dirujuk belum ada, data masih dipakai tabel lain).

## Tabel

| Form | Tabel | Keterangan |
|---|---|---|
| Form Users | `users` | akun pengguna (`role`: admin / siswa / pembina) |
| Form Admin | `admin` | data admin, terhubung ke `users` |
| Form Pembina | `pembina` | data pembina, terhubung ke `users` |
| Form Siswa | `siswa` | data siswa, terhubung ke `users` |
| Form Ekstrakurikuler | `ekstrakurikuler` | data ekskul, terhubung ke `pembina` |
| Form Pendaftaran | `pendaftaran` | pendaftaran siswa ke ekskul |
| Form Pemberitahuan | `pemberitahuan` | pengumuman, terhubung ke `users` dan `ekstrakurikuler` |

Karena ada relasi antar tabel, isi data sesuai urutan: **Users, Admin / Pembina / Siswa, Ekstrakurikuler, Pendaftaran / Pemberitahuan**.

## Kebutuhan

- NetBeans (project Java with Ant)
- JDK 17 atau lebih baru
- MySQL / MariaDB, misalnya dari **Laragon** atau XAMPP
- Driver `mysql-connector-j-26.10.0.jar` (sudah ada di folder `lib/`)

## Cara menjalankan

1. Buka **Laragon**, klik **Start All** sampai MySQL berjalan.
2. Impor database: buka **Database** (HeidiSQL) atau phpMyAdmin, lalu impor file `database/ekstrakurikuler_0156.sql`. File ini sudah membuat database `ekstrakurikuler_0156` sendiri.
3. Buka folder proyek di NetBeans (**File > Open Project**).
4. Klik kanan proyek, pilih **Clean and Build**, lalu **Run**.

## Pengaturan koneksi

Pengaturan ada di bagian atas `src/crud/crud.java`:

```java
private String username ="root";
private String password ="";
private String urlDatabase ="jdbc:mysql://localhost:3306/ekstrakurikuler_0156?useSSL=false&allowPublicKeyRetrieval=true";
```

Nilai di atas adalah bawaan Laragon (user `root`, password kosong, port `3306`). Ubah jika pengaturan MySQL Anda berbeda.

## Cara mengisi form

- **ID** boleh dikosongkan saat **Simpan**, nomor akan dibuat otomatis oleh database. ID wajib diisi untuk **Ubah** dan **Hapus**.
- **Kolom dengan nilai bawaan** (`kuota`, `status`, `target`, `tanggal_publikasi`): jika dikosongkan saat Simpan, database memakai nilai bawaannya. Jika dikosongkan saat Ubah, nilainya tidak diubah.
- **Kolom opsional** yang dikosongkan akan tersimpan sebagai `NULL`.
- **Kolom pilihan (enum)** diketik sesuai pilihan yang tertulis di label, misalnya `Role (admin/siswa/pembina)`.
- **Format tanggal dan jam**:

| Jenis | Format | Contoh |
|---|---|---|
| Tanggal | `yyyy-MM-dd` | `2026-12-07` |
| Jam | `HH:mm:ss` | `14:00:00` |
| Tanggal dan jam | `yyyy-MM-dd HH:mm` | `2026-12-07 08:30` |

## Struktur proyek

```
ekstrakurikuler_2410010156/
├── database/
│   └── ekstrakurikuler_0156.sql          # skema dan data contoh
├── lib/
│   └── mysql-connector-j-26.10.0.jar     # driver MySQL
└── src/
    ├── crud/crud.java                    # koneksi dan query (simpan / ubah / hapus)
    ├── frame/                            # frameUtama + 7 frame form (.java dan .form)
    └── ekstrakurikuler_2410010156/
        └── Ekstrakurikuler_2410010156.java   # kelas utama
```

## Masalah umum

| Pesan | Penyebab dan solusi |
|---|---|
| "Gagal terhubung ke database" | MySQL belum jalan. Klik **Start All** di Laragon dan pastikan database sudah diimpor. |
| "data yang dirujuk belum ada di tabel induknya" | ID yang diisi (misalnya ID User atau ID Pembina) belum ada. Isi tabel induknya dulu. |
| "data tidak bisa dihapus karena masih dipakai di tabel lain" | Hapus dulu data di tabel yang merujuknya. |
| "data sudah ada, tidak boleh sama" | `username` atau `nis` sudah dipakai. Gunakan nilai lain. |
| Library MySQL error di NetBeans | Pastikan file `lib/mysql-connector-j-26.10.0.jar` ada, lalu **Clean and Build** ulang. |
