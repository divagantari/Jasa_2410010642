# Aplikasi Jasa Pencucian Kendaraan

Aplikasi desktop berbasis Java Swing dengan database MySQL/MariaDB untuk mengelola usaha jasa pencucian mobil dan motor. Dibuat dengan NetBeans sebagai tugas praktikum Pemrograman Berorientasi Objek.

- **Nama:** Marchella Diva Gantari
- **NIM:** 2410010642

## Fitur

- **Master Kendaraan**: tambah, ubah, hapus data kendaraan (jenis, nama, merk)
- **Master Pelanggan**: kode pelanggan dibuat otomatis (`CUS00001`, dst)
- **Master Pegawai**: data pegawai, gaji per cuci mobil/motor, status aktif/nonaktif
- **Master Paket Pencucian**: jenis cuci dan harga untuk mobil dan motor
- **Master Tempat Cuci**: nomor tempat cuci per jenis kendaraan
- **Kepemilikan Kendaraan**: menghubungkan pelanggan dengan kendaraan dan nomor polisi
- **Transaksi Pencucian**: member atau non-member, hitung kembalian otomatis, cetak nota
- **Histori & Laporan**: pencarian histori, laporan per tanggal, total pendapatan

## Teknologi

- Java (NetBeans, Swing)
- MySQL / MariaDB (XAMPP)
- MySQL Connector/J (sudah ada di folder `lib`)

## Cara Menjalankan

1. **Jalankan MySQL** lewat XAMPP (Start pada modul MySQL).
2. **Import database:** buka phpMyAdmin (`http://localhost/phpmyadmin`), pilih tab **Import**, lalu pilih file `jasa_2410010642.sql` dari repository ini. File tersebut sudah membuat database `jasa_2410010642` beserta tabel dan view-nya.
3. **Buka project** di NetBeans: **File > Open Project**, pilih folder project ini.
4. Jika muncul peringatan *Resolve Reference Problems*, arahkan library ke `lib/mysql-connector-j-26.10.0.jar`.
5. **Jalankan** dengan klik kanan project > **Run** (kelas utama: `jasa_2410010642.Jasa_2410010642`).

## Konfigurasi Database

Koneksi diatur di `src/crud/crud.java`:

| Pengaturan | Nilai |
|------------|-------|
| URL | `jdbc:mysql://localhost:3306/jasa_2410010642` |
| Username | `root` |
| Password | (kosong) |

Sesuaikan jika MySQL di komputer Anda memakai pengaturan berbeda.

## Struktur Folder

```
jasa_2410010642/
├── src/
│   ├── crud/            # class crud (semua proses database)
│   ├── frame/           # form-form antarmuka (JFrame)
│   └── jasa_2410010642/ # class utama (main)
├── lib/                 # MySQL Connector/J
├── nbproject/           # konfigurasi NetBeans
└── jasa_2410010642.sql  # struktur database
```

## Catatan Penggunaan

Isi data master terlebih dahulu sebelum membuat transaksi: **Pegawai**, **Paket Pencucian**, **Tempat Cuci**, dan **Kendaraan**. Untuk pelanggan member, daftarkan juga kendaraannya di menu **Kepemilikan Kendaraan**.
