-- ============================================================
-- Database : jasa_2410010642  (Jasa Pencucian Kendaraan)
-- Import   : phpMyAdmin > Import  (atau: mysql -u root < file ini)
-- ============================================================
CREATE DATABASE IF NOT EXISTS `jasa_2410010642`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `jasa_2410010642`;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET FOREIGN_KEY_CHECKS = 0;

DROP VIEW  IF EXISTS `vw_transaksi_pencucian`;
DROP VIEW  IF EXISTS `vw_kendaraan_pelanggan`;
DROP TABLE IF EXISTS `transaksi_pencucian`;
DROP TABLE IF EXISTS `tst_kendaraan_pelanggan`;
DROP TABLE IF EXISTS `master_tempat_cuci`;
DROP TABLE IF EXISTS `master_pencucian`;
DROP TABLE IF EXISTS `master_pelanggan`;
DROP TABLE IF EXISTS `master_pegawai`;
DROP TABLE IF EXISTS `master_kendaraan`;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
CREATE TABLE `master_kendaraan` (
  `id_kendaraan`   int(11) NOT NULL AUTO_INCREMENT,
  `jenis`          varchar(50)  NOT NULL,            -- Mobil / Motor
  `nama_kendaraan` varchar(100) NOT NULL,
  `merk_kendaraan` varchar(100) NOT NULL,
  PRIMARY KEY (`id_kendaraan`),
  UNIQUE KEY `uq_kendaraan` (`nama_kendaraan`,`merk_kendaraan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `master_pegawai` (
  `id_pegawai`       int(11) NOT NULL AUTO_INCREMENT,
  `Nama`             varchar(100) NOT NULL,
  `jenis_kelamin`    varchar(20)  DEFAULT NULL,
  `tempat_lahir`     varchar(100) DEFAULT NULL,
  `tanggal_lahir`    date         DEFAULT NULL,
  `Alamat`           text         DEFAULT NULL,
  `no_hp`            varchar(20)  DEFAULT NULL,
  `tanggal_masuk`    date         DEFAULT NULL,
  `gaji_cuci_mobil`  decimal(12,2) NOT NULL DEFAULT 0.00,   -- upah per 1x cuci mobil
  `gaji_cuci_motor`  decimal(12,2) NOT NULL DEFAULT 0.00,   -- upah per 1x cuci motor
  `total_cuci_mobil` int(11) NOT NULL DEFAULT 0,
  `total_cuci_motor` int(11) NOT NULL DEFAULT 0,
  `Status`           varchar(30)  NOT NULL DEFAULT 'Aktif', -- Aktif / Nonaktif
  PRIMARY KEY (`id_pegawai`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `master_pelanggan` (
  `id_pelanggan`     int(11) NOT NULL AUTO_INCREMENT,
  `Nama`             varchar(100) NOT NULL,
  `no_hp`            varchar(20)  DEFAULT NULL,
  `total_cuci_mobil` int(11) NOT NULL DEFAULT 0,
  `total_cuci_motor` int(11) NOT NULL DEFAULT 0,
  `kode_pelanggan`   varchar(30)  DEFAULT NULL,
  PRIMARY KEY (`id_pelanggan`),
  UNIQUE KEY `kode_pelanggan` (`kode_pelanggan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `master_pencucian` (
  `id_jenis_cuci`   int(11) NOT NULL AUTO_INCREMENT,
  `jenis_kendaraan` varchar(50)   NOT NULL,
  `jenis_cuci`      varchar(100)  NOT NULL,
  `harga_cuci`      decimal(12,2) NOT NULL,
  PRIMARY KEY (`id_jenis_cuci`),
  UNIQUE KEY `uq_paket` (`jenis_kendaraan`,`jenis_cuci`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `master_tempat_cuci` (
  `Id`              int(11) NOT NULL AUTO_INCREMENT,
  `jenis_kendaraan` varchar(50) NOT NULL,
  `Tempat`          int(11)     NOT NULL,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `uq_tempat` (`jenis_kendaraan`,`Tempat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `tst_kendaraan_pelanggan` (
  `id`           int(11) NOT NULL AUTO_INCREMENT,
  `id_pelanggan` int(11) NOT NULL,
  `id_kendaraan` int(11) NOT NULL,
  `nomor_polisi` varchar(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_nopol` (`nomor_polisi`),
  KEY `id_pelanggan` (`id_pelanggan`),
  KEY `id_kendaraan` (`id_kendaraan`),
  CONSTRAINT `tst_kendaraan_pelanggan_ibfk_1` FOREIGN KEY (`id_pelanggan`) REFERENCES `master_pelanggan` (`id_pelanggan`),
  CONSTRAINT `tst_kendaraan_pelanggan_ibfk_2` FOREIGN KEY (`id_kendaraan`) REFERENCES `master_kendaraan` (`id_kendaraan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- kolom `tempat` = Id baris di master_tempat_cuci (bukan nomor tempat)
CREATE TABLE `transaksi_pencucian` (
  `id_transaksi`   int(11) NOT NULL AUTO_INCREMENT,
  `tgl_transaksi`  datetime      NOT NULL,
  `kode_pelanggan` varchar(30)   NOT NULL,
  `id_kendaraan`   int(11)       NOT NULL,
  `id_jenis_cuci`  int(11)       NOT NULL,
  `id_pegawai_1`   int(11)       NOT NULL,
  `id_pegawai_2`   int(11)       DEFAULT NULL,
  `dibayar`        decimal(12,2) NOT NULL,
  `kembali`        decimal(12,2) NOT NULL,
  `tempat`         int(11)       NOT NULL,
  `status`         varchar(30)   NOT NULL DEFAULT 'Selesai',
  `petugas`        varchar(100)  DEFAULT NULL,
  PRIMARY KEY (`id_transaksi`),
  KEY `kode_pelanggan` (`kode_pelanggan`),
  KEY `id_kendaraan` (`id_kendaraan`),
  KEY `id_jenis_cuci` (`id_jenis_cuci`),
  KEY `id_pegawai_1` (`id_pegawai_1`),
  KEY `id_pegawai_2` (`id_pegawai_2`),
  KEY `tempat` (`tempat`),
  CONSTRAINT `transaksi_pencucian_ibfk_1` FOREIGN KEY (`kode_pelanggan`) REFERENCES `master_pelanggan` (`kode_pelanggan`),
  CONSTRAINT `transaksi_pencucian_ibfk_2` FOREIGN KEY (`id_kendaraan`)   REFERENCES `master_kendaraan` (`id_kendaraan`),
  CONSTRAINT `transaksi_pencucian_ibfk_3` FOREIGN KEY (`id_jenis_cuci`)  REFERENCES `master_pencucian` (`id_jenis_cuci`),
  CONSTRAINT `transaksi_pencucian_ibfk_4` FOREIGN KEY (`id_pegawai_1`)   REFERENCES `master_pegawai` (`id_pegawai`),
  CONSTRAINT `transaksi_pencucian_ibfk_5` FOREIGN KEY (`id_pegawai_2`)   REFERENCES `master_pegawai` (`id_pegawai`),
  CONSTRAINT `transaksi_pencucian_ibfk_6` FOREIGN KEY (`tempat`)         REFERENCES `master_tempat_cuci` (`Id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ------------------------------------------------------------
-- VIEW (tanpa DEFINER supaya bisa di-import di komputer mana pun)
-- ------------------------------------------------------------
CREATE SQL SECURITY INVOKER VIEW `vw_kendaraan_pelanggan` AS
SELECT p.id_pelanggan, p.Nama, p.no_hp, p.total_cuci_mobil, p.total_cuci_motor, p.kode_pelanggan,
       k.id_kendaraan, k.jenis, k.nama_kendaraan, k.merk_kendaraan, t.nomor_polisi,
       t.id AS id_kepemilikan
FROM tst_kendaraan_pelanggan t
JOIN master_pelanggan p ON t.id_pelanggan = p.id_pelanggan
JOIN master_kendaraan k ON t.id_kendaraan = k.id_kendaraan;

-- harga = dibayar - kembali (harga saat transaksi, tidak ikut berubah bila harga paket diubah)
CREATE SQL SECURITY INVOKER VIEW `vw_transaksi_pencucian` AS
SELECT tr.id_transaksi, tr.tgl_transaksi,
       p.Nama AS nama_pelanggan, tr.kode_pelanggan,
       k.nama_kendaraan, k.merk_kendaraan,
       c.jenis_cuci, (tr.dibayar - tr.kembali) AS harga_cuci,
       pg1.Nama AS pegawai_1, pg2.Nama AS pegawai_2,
       tr.dibayar, tr.kembali,
       tc.Tempat AS tempat, tc.jenis_kendaraan AS jenis_tempat,
       tr.status, tr.petugas
FROM transaksi_pencucian tr
LEFT JOIN master_pelanggan   p   ON tr.kode_pelanggan = p.kode_pelanggan
LEFT JOIN master_kendaraan   k   ON tr.id_kendaraan   = k.id_kendaraan
LEFT JOIN master_pencucian   c   ON tr.id_jenis_cuci  = c.id_jenis_cuci
LEFT JOIN master_pegawai     pg1 ON tr.id_pegawai_1   = pg1.id_pegawai
LEFT JOIN master_pegawai     pg2 ON tr.id_pegawai_2   = pg2.id_pegawai
LEFT JOIN master_tempat_cuci tc  ON tr.tempat         = tc.Id;

-- ------------------------------------------------------------
-- DATA WAJIB: pelanggan Non Member (kode CUS00000) dipakai FK transaksi
-- ------------------------------------------------------------
INSERT INTO `master_pelanggan` (`id_pelanggan`,`Nama`,`no_hp`,`total_cuci_mobil`,`total_cuci_motor`,`kode_pelanggan`)
VALUES (0,'Non Member',NULL,0,0,'CUS00000');
