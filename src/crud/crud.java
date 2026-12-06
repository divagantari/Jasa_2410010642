package crud;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Semua proses database (CRUD) digabung dalam SATU class bernama crud.
 * Pemakaian di frame:   crud Perintah = new crud();   lalu   Perintah.simpanKendaraan(...)
 *
 * - Perintah.koneksidb  : koneksi database (bisa dipakai langsung dari frame)
 * - Perintah.DUPLIKASIDATA  : true kalau data yang disimpan/diubah ternyata sudah ada
 * - Perintah.VAR_...    : isi data yang sudah ada tersebut (untuk mengisi field di frame)
 * Method simpan/ubah/hapus mengembalikan true kalau berhasil.
 */
public class crud {

    private String username = "root";
    private String password = "";
    private String urlDatabase = "jdbc:mysql://localhost:3306/jasa_2410010642";
    public Connection koneksidb;

    // data hasil pengecekan duplikasi (dipakai frame untuk mengisi field)
    public String VAR_ID_KENDARAAN, VAR_JENIS, VAR_NAMA_KENDARAAN, VAR_MERK_KENDARAAN = null;
    public String VAR_ID_PEGAWAI, VAR_NAMA_PEGAWAI, VAR_NO_HP_PEGAWAI = null;
    public String VAR_ID_PELANGGAN, VAR_KODE_PELANGGAN, VAR_NAMA_PELANGGAN, VAR_NO_HP_PELANGGAN = null;
    public String VAR_ID_JENIS_CUCI, VAR_JENIS_KENDARAAN, VAR_JENIS_CUCI, VAR_HARGA_CUCI = null;
    public String VAR_ID_TEMPAT, VAR_TEMPAT = null;
    public String VAR_ID_KEPEMILIKAN, VAR_NOMOR_POLISI = null;
    public boolean DUPLIKASIDATA = false;

    // pelanggan bawaan untuk transaksi tanpa member
    public static final String KODE_NON_MEMBER = "CUS00000";

    public crud() {
        sambung(this.username, this.password);
    }

    public crud(String username, String password) {
        this.username = username;
        this.password = password;
        sambung(username, password);
    }

    private void sambung(String user, String pass) {
        try {
            this.koneksidb = DriverManager.getConnection(this.urlDatabase, user, pass);
            System.out.print("database terkoneksi ");
        } catch (Exception e) {
            this.koneksidb = null;
            JOptionPane.showMessageDialog(null, "Koneksi database gagal:\n" + e.getMessage());
        }
    }

    // koneksi dibuat ulang otomatis kalau terputus
    private Connection db() {
        try {
            if (koneksidb == null || koneksidb.isClosed() || !koneksidb.isValid(2)) {
                sambung(this.username, this.password);
            }
        } catch (Exception e) {
            sambung(this.username, this.password);
        }
        return koneksidb;
    }

    // teks kosong disimpan sebagai NULL
    private void isi(PreparedStatement perintah, int urutan, String nilai) throws Exception {
        if (nilai == null || nilai.trim().isEmpty()) {
            perintah.setNull(urutan, Types.VARCHAR);
        } else {
            perintah.setString(urutan, nilai.trim());
        }
    }

    private boolean jenisValid(String jenis) {
        return "Mobil".equals(jenis) || "Motor".equals(jenis);
    }

    // Pesan error yang lebih mudah dipahami
    private void pesanError(Exception e) {
        if (e instanceof SQLException) {
            int kode = ((SQLException) e).getErrorCode();
            if (kode == 1451) {
                JOptionPane.showMessageDialog(null, "Data tidak bisa dihapus/diubah karena masih dipakai di tabel lain.\nHapus dulu data turunannya yang memakai ID ini.");
                return;
            } else if (kode == 1452) {
                JOptionPane.showMessageDialog(null, "Data induknya belum ada di tabel lain.\nIsi dulu data induknya.");
                return;
            } else if (kode == 1062) {
                JOptionPane.showMessageDialog(null, "Data sudah ada (duplikat).");
                return;
            }
        }
        JOptionPane.showMessageDialog(null, e.getMessage());
    }

    // ============================================================
    // ===================== KENDARAAN =====================
    // ============================================================


    public boolean simpanKendaraan(String jenis, String namaKendaraan, String merkKendaraan) {
        if (!jenisValid(jenis)) {
            JOptionPane.showMessageDialog(null, "Jenis kendaraan harus Mobil atau Motor");
            return false;
        }
        if (cekDuplikatKendaraan(namaKendaraan, merkKendaraan, 0)) {
            JOptionPane.showMessageDialog(null, "Data kendaraan telah ada");
            return false;
        }
        String sql = "insert into master_kendaraan (jenis, nama_kendaraan, merk_kendaraan) values (?, ?, ?)";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            isi(perintah, 1, jenis);
            isi(perintah, 2, namaKendaraan);
            isi(perintah, 3, merkKendaraan);
            perintah.executeUpdate();
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
            return true;
        } catch (Exception e) {
            pesanError(e);
            return false;
        }
    }

    public boolean ubahKendaraan(String idKendaraan, String jenis, String namaKendaraan, String merkKendaraan) {
        if (!jenisValid(jenis)) {
            JOptionPane.showMessageDialog(null, "Jenis kendaraan harus Mobil atau Motor");
            return false;
        }
        int id;
        try {
            id = Integer.parseInt(idKendaraan.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "ID kendaraan tidak valid");
            return false;
        }
        if (cekDuplikatKendaraan(namaKendaraan, merkKendaraan, id)) {
            JOptionPane.showMessageDialog(null, "Data kendaraan telah ada");
            return false;
        }
        String sql = "update master_kendaraan set jenis = ?, nama_kendaraan = ?, merk_kendaraan = ? where id_kendaraan = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            isi(perintah, 1, jenis);
            isi(perintah, 2, namaKendaraan);
            isi(perintah, 3, merkKendaraan);
            perintah.setInt(4, id);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil diubah");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data kendaraan tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    public boolean hapusKendaraan(String idKendaraan) {
        String sql = "delete from master_kendaraan where id_kendaraan = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, idKendaraan);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data kendaraan tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    // cek data kembar; idKecuali = id yang sedang diubah (0 kalau tambah baru)
    public boolean cekDuplikatKendaraan(String namaKendaraan, String merkKendaraan, int idKecuali) {
        boolean ada = false;
        DUPLIKASIDATA = false;
        String sql = "select * from master_kendaraan "
                + "where nama_kendaraan = ? and merk_kendaraan = ? and id_kendaraan <> ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, namaKendaraan == null ? "" : namaKendaraan.trim());
            perintah.setString(2, merkKendaraan == null ? "" : merkKendaraan.trim());
            perintah.setInt(3, idKecuali);
            try (ResultSet hasil = perintah.executeQuery()) {
                ada = hasil.next();
                if (ada) {
                    DUPLIKASIDATA = true;
                    VAR_ID_KENDARAAN = hasil.getString("id_kendaraan");
                    VAR_JENIS = hasil.getString("jenis");
                    VAR_NAMA_KENDARAAN = hasil.getString("nama_kendaraan");
                    VAR_MERK_KENDARAAN = hasil.getString("merk_kendaraan");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return ada;
    }

    public boolean cekDuplikatKendaraan(String namaKendaraan, String merkKendaraan) {
        return cekDuplikatKendaraan(namaKendaraan, merkKendaraan, 0);
    }

    // daftar semua kendaraan untuk combobox: {id, nama, merk, jenis}
    public List<String[]> daftarKendaraan() {
        List<String[]> daftar = new ArrayList<>();
        String sql = "select id_kendaraan, nama_kendaraan, merk_kendaraan, jenis "
                + "from master_kendaraan order by jenis, nama_kendaraan";
        try (PreparedStatement perintah = db().prepareStatement(sql);
                ResultSet hasil = perintah.executeQuery()) {
            while (hasil.next()) {
                daftar.add(new String[]{
                    hasil.getString("id_kendaraan"),
                    hasil.getString("nama_kendaraan"),
                    hasil.getString("merk_kendaraan"),
                    hasil.getString("jenis")
                });
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return daftar;
    }

    // data untuk JTable (kataKunci kosong = tampil semua)
    public DefaultTableModel tampilKendaraan(String kataKunci) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Id Kendaraan", "Jenis", "Nama Kendaraan", "Merk Kendaraan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        String sql = "select id_kendaraan, jenis, nama_kendaraan, merk_kendaraan from master_kendaraan "
                + "where nama_kendaraan like ? or merk_kendaraan like ? or jenis like ? order by id_kendaraan";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            String kunci = "%" + kataKunci + "%";
            perintah.setString(1, kunci);
            perintah.setString(2, kunci);
            perintah.setString(3, kunci);
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    model.addRow(new Object[]{
                        hasil.getString("id_kendaraan"),
                        hasil.getString("jenis"),
                        hasil.getString("nama_kendaraan"),
                        hasil.getString("merk_kendaraan")
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return model;
    }

    // ============================================================
    // ===================== PEGAWAI =====================
    // ============================================================


    // ubah teks tanggal yyyy-mm-dd menjadi java.sql.Date (kosong = null); salah format -> exception
    private Date tanggal(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        return Date.valueOf(LocalDate.parse(teks.trim()));
    }

    // ubah teks gaji menjadi angka (kosong = 0); tidak boleh negatif
    private BigDecimal gaji(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal nilai = new BigDecimal(teks.trim());
        if (nilai.signum() < 0) {
            throw new NumberFormatException("negatif");
        }
        return nilai;
    }

    private boolean inputValid(String tanggalLahir, String gajiMobil, String gajiMotor, String status) {
        try {
            tanggal(tanggalLahir);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Tanggal lahir harus berformat yyyy-mm-dd, contoh 2000-05-31");
            return false;
        }
        try {
            gaji(gajiMobil);
            gaji(gajiMotor);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gaji harus berupa angka (tidak negatif)");
            return false;
        }
        if (!"Aktif".equals(status) && !"Nonaktif".equals(status)) {
            JOptionPane.showMessageDialog(null, "Status harus Aktif atau Nonaktif");
            return false;
        }
        return true;
    }

    public boolean simpanPegawai(String nama, String jenisKelamin, String tempatLahir, String tanggalLahir,
            String alamat, String noHp, String gajiMobil, String gajiMotor, String status) {
        if (!inputValid(tanggalLahir, gajiMobil, gajiMotor, status)) {
            return false;
        }
        if (cekDuplikatPegawai(nama, noHp, 0)) {
            JOptionPane.showMessageDialog(null, "Data pegawai telah ada");
            return false;
        }
        String sql = "insert into master_pegawai (nama, jenis_kelamin, tempat_lahir, tanggal_lahir, alamat, no_hp, "
                + "tanggal_masuk, gaji_cuci_mobil, gaji_cuci_motor, total_cuci_mobil, total_cuci_motor, status) "
                + "values (?, ?, ?, ?, ?, ?, curdate(), ?, ?, 0, 0, ?)";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            isi(perintah, 1, nama);
            isi(perintah, 2, jenisKelamin);
            isi(perintah, 3, tempatLahir);
            Date lahir = tanggal(tanggalLahir);
            if (lahir == null) {
                perintah.setNull(4, Types.DATE);
            } else {
                perintah.setDate(4, lahir);
            }
            isi(perintah, 5, alamat);
            isi(perintah, 6, noHp);
            perintah.setBigDecimal(7, gaji(gajiMobil));
            perintah.setBigDecimal(8, gaji(gajiMotor));
            perintah.setString(9, status);
            perintah.executeUpdate();
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
            return true;
        } catch (Exception e) {
            pesanError(e);
            return false;
        }
    }

    public boolean ubahPegawai(String idPegawai, String nama, String jenisKelamin, String tempatLahir,
            String tanggalLahir, String alamat, String noHp, String gajiMobil, String gajiMotor, String status) {
        if (!inputValid(tanggalLahir, gajiMobil, gajiMotor, status)) {
            return false;
        }
        int id;
        try {
            id = Integer.parseInt(idPegawai.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "ID pegawai tidak valid");
            return false;
        }
        if (cekDuplikatPegawai(nama, noHp, id)) {
            JOptionPane.showMessageDialog(null, "Data pegawai telah ada");
            return false;
        }
        String sql = "update master_pegawai set nama = ?, jenis_kelamin = ?, tempat_lahir = ?, tanggal_lahir = ?, "
                + "alamat = ?, no_hp = ?, gaji_cuci_mobil = ?, gaji_cuci_motor = ?, status = ? where id_pegawai = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            isi(perintah, 1, nama);
            isi(perintah, 2, jenisKelamin);
            isi(perintah, 3, tempatLahir);
            Date lahir = tanggal(tanggalLahir);
            if (lahir == null) {
                perintah.setNull(4, Types.DATE);
            } else {
                perintah.setDate(4, lahir);
            }
            isi(perintah, 5, alamat);
            isi(perintah, 6, noHp);
            perintah.setBigDecimal(7, gaji(gajiMobil));
            perintah.setBigDecimal(8, gaji(gajiMotor));
            perintah.setString(9, status);
            perintah.setInt(10, id);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil diubah");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data pegawai tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    public boolean hapusPegawai(String idPegawai) {
        String sql = "delete from master_pegawai where id_pegawai = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, idPegawai);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data pegawai tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
            JOptionPane.showMessageDialog(null,
                    "Jika pegawai sudah pernah dipakai di transaksi, ubah statusnya menjadi Nonaktif.");
        }
        return false;
    }

    // cek data kembar (nama + no hp); idKecuali = id yang sedang diubah
    public boolean cekDuplikatPegawai(String nama, String noHp, int idKecuali) {
        boolean ada = false;
        DUPLIKASIDATA = false;
        String sql = "select * from master_pegawai "
                + "where nama = ? and coalesce(no_hp, '') = ? and id_pegawai <> ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, nama == null ? "" : nama.trim());
            perintah.setString(2, noHp == null ? "" : noHp.trim());
            perintah.setInt(3, idKecuali);
            try (ResultSet hasil = perintah.executeQuery()) {
                ada = hasil.next();
                if (ada) {
                    DUPLIKASIDATA = true;
                    VAR_ID_PEGAWAI = hasil.getString("id_pegawai");
                    VAR_NAMA_PEGAWAI = hasil.getString("nama");
                    VAR_NO_HP_PEGAWAI = hasil.getString("no_hp");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return ada;
    }

    public boolean cekDuplikatPegawai(String nama, String noHp) {
        return cekDuplikatPegawai(nama, noHp, 0);
    }

    // daftar pegawai aktif untuk combobox: {id, nama}
    public List<String[]> daftarPegawaiAktif() {
        List<String[]> daftar = new ArrayList<>();
        String sql = "select id_pegawai, nama from master_pegawai where status = 'Aktif' order by nama";
        try (PreparedStatement perintah = db().prepareStatement(sql);
                ResultSet hasil = perintah.executeQuery()) {
            while (hasil.next()) {
                daftar.add(new String[]{hasil.getString("id_pegawai"), hasil.getString("nama")});
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return daftar;
    }

    // total gaji = upah per cuci x jumlah cuci (dihitung di query)
    public DefaultTableModel tampilPegawai(String kataKunci) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Id Pegawai", "Nama", "Jenis Kelamin", "Tempat Lahir", "Tanggal Lahir", "Alamat",
                    "No HP", "Tanggal Masuk", "Gaji/Cuci Mobil", "Gaji/Cuci Motor",
                    "Total Cuci Mobil", "Total Cuci Motor", "Total Gaji", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        String sql = "select id_pegawai, nama, jenis_kelamin, tempat_lahir, tanggal_lahir, alamat, no_hp, "
                + "tanggal_masuk, gaji_cuci_mobil, gaji_cuci_motor, total_cuci_mobil, total_cuci_motor, "
                + "(gaji_cuci_mobil * total_cuci_mobil + gaji_cuci_motor * total_cuci_motor) as total_gaji, status "
                + "from master_pegawai where nama like ? or no_hp like ? or status like ? order by id_pegawai";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            String kunci = "%" + kataKunci + "%";
            perintah.setString(1, kunci);
            perintah.setString(2, kunci);
            perintah.setString(3, kunci);
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    model.addRow(new Object[]{
                        hasil.getString("id_pegawai"),
                        hasil.getString("nama"),
                        hasil.getString("jenis_kelamin"),
                        hasil.getString("tempat_lahir"),
                        hasil.getString("tanggal_lahir"),
                        hasil.getString("alamat"),
                        hasil.getString("no_hp"),
                        hasil.getString("tanggal_masuk"),
                        hasil.getBigDecimal("gaji_cuci_mobil").toPlainString(),
                        hasil.getBigDecimal("gaji_cuci_motor").toPlainString(),
                        hasil.getString("total_cuci_mobil"),
                        hasil.getString("total_cuci_motor"),
                        hasil.getBigDecimal("total_gaji").toPlainString(),
                        hasil.getString("status")
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return model;
    }

    // ============================================================
    // ===================== PELANGGAN =====================
    // ============================================================



    private boolean nonMember(String kode) {
        return KODE_NON_MEMBER.equals(kode);
    }

    // SIMPAN: kode pelanggan dibuat otomatis CUS + id (5 digit)
    public boolean simpanPelanggan(String nama, String noHp) {
        if (cekDuplikatPelanggan(nama, noHp, 0)) {
            JOptionPane.showMessageDialog(null, "Data pelanggan telah ada");
            return false;
        }
        String sqlSimpan = "insert into master_pelanggan (nama, no_hp, total_cuci_mobil, total_cuci_motor, kode_pelanggan) "
                + "values (?, ?, 0, 0, NULL)";
        Connection c = db();
        try {
            c.setAutoCommit(false);
            String kode = null;
            try (PreparedStatement perintah = c.prepareStatement(sqlSimpan, Statement.RETURN_GENERATED_KEYS)) {
                isi(perintah, 1, nama);
                isi(perintah, 2, noHp);
                perintah.executeUpdate();
                try (ResultSet kunci = perintah.getGeneratedKeys()) {
                    if (kunci.next()) {
                        int id = kunci.getInt(1);
                        kode = String.format("CUS%05d", id);
                        try (PreparedStatement ubahKode = c.prepareStatement(
                                "update master_pelanggan set kode_pelanggan = ? where id_pelanggan = ?")) {
                            ubahKode.setString(1, kode);
                            ubahKode.setInt(2, id);
                            ubahKode.executeUpdate();
                        }
                    }
                }
            }
            c.commit();
            JOptionPane.showMessageDialog(null, "data berhasil disimpan\nKode pelanggan: " + kode);
            return true;
        } catch (Exception e) {
            try {
                c.rollback();
            } catch (Exception ex) {
                // abaikan
            }
            pesanError(e);
            return false;
        } finally {
            try {
                c.setAutoCommit(true);
            } catch (Exception ex) {
                // abaikan
            }
        }
    }

    public boolean ubahPelanggan(String idPelanggan, String nama, String noHp) {
        int id;
        try {
            id = Integer.parseInt(idPelanggan.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "ID pelanggan tidak valid");
            return false;
        }
        if (id == 0) {
            JOptionPane.showMessageDialog(null, "Pelanggan Non Member tidak boleh diubah");
            return false;
        }
        if (cekDuplikatPelanggan(nama, noHp, id)) {
            JOptionPane.showMessageDialog(null, "Data pelanggan telah ada");
            return false;
        }
        String sql = "update master_pelanggan set nama = ?, no_hp = ? where id_pelanggan = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            isi(perintah, 1, nama);
            isi(perintah, 2, noHp);
            perintah.setInt(3, id);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil diubah");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data pelanggan tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    public boolean hapusPelanggan(String idPelanggan) {
        if ("0".equals(idPelanggan == null ? "" : idPelanggan.trim())) {
            JOptionPane.showMessageDialog(null, "Pelanggan Non Member tidak boleh dihapus");
            return false;
        }
        String sql = "delete from master_pelanggan where id_pelanggan = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, idPelanggan);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data pelanggan tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    // cek data kembar (nama + no hp); idKecuali = id yang sedang diubah
    public boolean cekDuplikatPelanggan(String nama, String noHp, int idKecuali) {
        boolean ada = false;
        DUPLIKASIDATA = false;
        String sql = "select * from master_pelanggan "
                + "where nama = ? and coalesce(no_hp, '') = ? and id_pelanggan <> ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, nama == null ? "" : nama.trim());
            perintah.setString(2, noHp == null ? "" : noHp.trim());
            perintah.setInt(3, idKecuali);
            try (ResultSet hasil = perintah.executeQuery()) {
                ada = hasil.next();
                if (ada) {
                    DUPLIKASIDATA = true;
                    VAR_ID_PELANGGAN = hasil.getString("id_pelanggan");
                    VAR_KODE_PELANGGAN = hasil.getString("kode_pelanggan");
                    VAR_NAMA_PELANGGAN = hasil.getString("nama");
                    VAR_NO_HP_PELANGGAN = hasil.getString("no_hp");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return ada;
    }

    public boolean cekDuplikatPelanggan(String nama, String noHp) {
        return cekDuplikatPelanggan(nama, noHp, -1);
    }

    // cari pelanggan berdasarkan kode: {id, nama, no_hp} atau null
    public String[] cariPelangganByKode(String kodePelanggan) {
        String sql = "select id_pelanggan, nama, no_hp from master_pelanggan where kode_pelanggan = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, kodePelanggan == null ? "" : kodePelanggan.trim().toUpperCase());
            try (ResultSet hasil = perintah.executeQuery()) {
                if (hasil.next()) {
                    return new String[]{
                        hasil.getString("id_pelanggan"),
                        hasil.getString("nama"),
                        hasil.getString("no_hp")
                    };
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return null;
    }

    // daftar pelanggan untuk combobox (tanpa Non Member): {id, kode, nama}
    public List<String[]> daftarPelanggan() {
        List<String[]> daftar = new ArrayList<>();
        String sql = "select id_pelanggan, kode_pelanggan, nama from master_pelanggan "
                + "where kode_pelanggan <> ? order by nama";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, KODE_NON_MEMBER);
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    daftar.add(new String[]{
                        hasil.getString("id_pelanggan"),
                        hasil.getString("kode_pelanggan"),
                        hasil.getString("nama")
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return daftar;
    }

    public DefaultTableModel tampilPelanggan(String kataKunci) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Id Pelanggan", "Kode Pelanggan", "Nama", "No HP",
                    "Total Cuci Mobil", "Total Cuci Motor"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        String sql = "select id_pelanggan, kode_pelanggan, nama, no_hp, total_cuci_mobil, total_cuci_motor "
                + "from master_pelanggan "
                + "where nama like ? or no_hp like ? or kode_pelanggan like ? order by id_pelanggan";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            String kunci = "%" + kataKunci + "%";
            perintah.setString(1, kunci);
            perintah.setString(2, kunci);
            perintah.setString(3, kunci);
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    model.addRow(new Object[]{
                        hasil.getString("id_pelanggan"),
                        hasil.getString("kode_pelanggan"),
                        hasil.getString("nama"),
                        hasil.getString("no_hp"),
                        hasil.getString("total_cuci_mobil"),
                        hasil.getString("total_cuci_motor")
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return model;
    }

    // ============================================================
    // ===================== PAKET PENCUCIAN =====================
    // ============================================================


    // harga harus angka lebih dari 0, contoh: 35000
    private BigDecimal ambilAngkaHarga(String harga) {
        try {
            BigDecimal nilai = new BigDecimal(harga.trim());
            if (nilai.signum() > 0) {
                return nilai;
            }
        } catch (Exception e) {
            // jatuh ke pesan di bawah
        }
        JOptionPane.showMessageDialog(null, "Harga cuci harus berupa angka lebih dari 0");
        return null;
    }

    public boolean simpanPaket(String jenisKendaraan, String jenisCuci, String hargaCuci) {
        if (!jenisValid(jenisKendaraan)) {
            JOptionPane.showMessageDialog(null, "Jenis kendaraan harus Mobil atau Motor");
            return false;
        }
        BigDecimal harga = ambilAngkaHarga(hargaCuci);
        if (harga == null) {
            return false;
        }
        if (cekDuplikatPaket(jenisKendaraan, jenisCuci, 0)) {
            JOptionPane.showMessageDialog(null, "Paket pencucian telah ada");
            return false;
        }
        String sql = "insert into master_pencucian (jenis_kendaraan, jenis_cuci, harga_cuci) values (?, ?, ?)";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            isi(perintah, 1, jenisKendaraan);
            isi(perintah, 2, jenisCuci);
            perintah.setBigDecimal(3, harga);
            perintah.executeUpdate();
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
            return true;
        } catch (Exception e) {
            pesanError(e);
            return false;
        }
    }

    public boolean ubahPaket(String idJenisCuci, String jenisKendaraan, String jenisCuci, String hargaCuci) {
        if (!jenisValid(jenisKendaraan)) {
            JOptionPane.showMessageDialog(null, "Jenis kendaraan harus Mobil atau Motor");
            return false;
        }
        BigDecimal harga = ambilAngkaHarga(hargaCuci);
        if (harga == null) {
            return false;
        }
        int id;
        try {
            id = Integer.parseInt(idJenisCuci.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "ID jenis cuci tidak valid");
            return false;
        }
        if (cekDuplikatPaket(jenisKendaraan, jenisCuci, id)) {
            JOptionPane.showMessageDialog(null, "Paket pencucian telah ada");
            return false;
        }
        String sql = "update master_pencucian set jenis_kendaraan = ?, jenis_cuci = ?, harga_cuci = ? "
                + "where id_jenis_cuci = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            isi(perintah, 1, jenisKendaraan);
            isi(perintah, 2, jenisCuci);
            perintah.setBigDecimal(3, harga);
            perintah.setInt(4, id);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil diubah");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data paket tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    public boolean hapusPaket(String idJenisCuci) {
        String sql = "delete from master_pencucian where id_jenis_cuci = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, idJenisCuci);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data paket tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    // cek data kembar (jenis kendaraan + jenis cuci sama); idKecuali = id yang sedang diubah
    public boolean cekDuplikatPaket(String jenisKendaraan, String jenisCuci, int idKecuali) {
        boolean ada = false;
        DUPLIKASIDATA = false;
        String sql = "select * from master_pencucian "
                + "where jenis_kendaraan = ? and jenis_cuci = ? and id_jenis_cuci <> ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, jenisKendaraan == null ? "" : jenisKendaraan.trim());
            perintah.setString(2, jenisCuci == null ? "" : jenisCuci.trim());
            perintah.setInt(3, idKecuali);
            try (ResultSet hasil = perintah.executeQuery()) {
                ada = hasil.next();
                if (ada) {
                    DUPLIKASIDATA = true;
                    VAR_ID_JENIS_CUCI = hasil.getString("id_jenis_cuci");
                    VAR_JENIS_KENDARAAN = hasil.getString("jenis_kendaraan");
                    VAR_JENIS_CUCI = hasil.getString("jenis_cuci");
                    VAR_HARGA_CUCI = hasil.getString("harga_cuci");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return ada;
    }

    public boolean cekDuplikatPaket(String jenisKendaraan, String jenisCuci) {
        return cekDuplikatPaket(jenisKendaraan, jenisCuci, 0);
    }

    // ambil harga satu paket; -1 kalau paket tidak ditemukan
    public int ambilHarga(String idJenisCuci) {
        String sql = "select harga_cuci from master_pencucian where id_jenis_cuci = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, idJenisCuci);
            try (ResultSet hasil = perintah.executeQuery()) {
                if (hasil.next()) {
                    return hasil.getInt("harga_cuci");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return -1;
    }

    // paket untuk combobox, bisa disaring per jenis kendaraan: {id, jenis_kendaraan, jenis_cuci, harga}
    public List<String[]> daftarPaket(String jenisKendaraan) {
        List<String[]> daftar = new ArrayList<>();
        String sql = "select id_jenis_cuci, jenis_kendaraan, jenis_cuci, harga_cuci from master_pencucian "
                + "where jenis_kendaraan like ? order by jenis_kendaraan, harga_cuci";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, (jenisKendaraan == null || jenisKendaraan.isEmpty()) ? "%" : jenisKendaraan);
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    daftar.add(new String[]{
                        hasil.getString("id_jenis_cuci"),
                        hasil.getString("jenis_kendaraan"),
                        hasil.getString("jenis_cuci"),
                        String.valueOf(hasil.getInt("harga_cuci"))
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return daftar;
    }

    // data untuk JTable; kataKunci bisa "Mobil" / "Motor" untuk menyaring
    public DefaultTableModel tampilPaket(String kataKunci) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Id Jenis Cuci", "Jenis Kendaraan", "Jenis Cuci", "Harga Cuci"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        String sql = "select id_jenis_cuci, jenis_kendaraan, jenis_cuci, harga_cuci from master_pencucian "
                + "where jenis_kendaraan like ? or jenis_cuci like ? order by id_jenis_cuci";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            String kunci = "%" + kataKunci + "%";
            perintah.setString(1, kunci);
            perintah.setString(2, kunci);
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    model.addRow(new Object[]{
                        hasil.getString("id_jenis_cuci"),
                        hasil.getString("jenis_kendaraan"),
                        hasil.getString("jenis_cuci"),
                        hasil.getBigDecimal("harga_cuci").toPlainString()
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return model;
    }

    // ============================================================
    // ===================== TEMPAT CUCI =====================
    // ============================================================


    // nomor tempat terbesar untuk satu jenis kendaraan (0 kalau belum ada)
    public int jumlahTempat(String jenisKendaraan) {
        String sql = "select coalesce(max(tempat), 0) as jumlah from master_tempat_cuci where jenis_kendaraan = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, jenisKendaraan);
            try (ResultSet hasil = perintah.executeQuery()) {
                if (hasil.next()) {
                    return hasil.getInt("jumlah");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return 0;
    }

    // tombol "Tambah Tempat": menambah tempat nomor berikutnya
    public boolean tambahTempat(String jenisKendaraan) {
        if (!jenisValid(jenisKendaraan)) {
            JOptionPane.showMessageDialog(null, "Jenis kendaraan harus Mobil atau Motor");
            return false;
        }
        int berikutnya = jumlahTempat(jenisKendaraan) + 1;
        String sql = "insert into master_tempat_cuci (jenis_kendaraan, tempat) values (?, ?)";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, jenisKendaraan);
            perintah.setInt(2, berikutnya);
            perintah.executeUpdate();
            JOptionPane.showMessageDialog(null, "tempat " + jenisKendaraan + " nomor " + berikutnya + " berhasil ditambahkan");
            return true;
        } catch (Exception e) {
            pesanError(e);
            return false;
        }
    }

    // tombol "Kurang Tempat": menghapus tempat dengan nomor terbesar
    public boolean kurangTempat(String jenisKendaraan) {
        int terakhir = jumlahTempat(jenisKendaraan);
        if (terakhir == 0) {
            JOptionPane.showMessageDialog(null, "tidak ada tempat yang bisa dikurangi");
            return false;
        }
        String sql = "delete from master_tempat_cuci where jenis_kendaraan = ? and tempat = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, jenisKendaraan);
            perintah.setInt(2, terakhir);
            perintah.executeUpdate();
            JOptionPane.showMessageDialog(null, "tempat " + jenisKendaraan + " nomor " + terakhir + " berhasil dikurangi");
            return true;
        } catch (Exception e) {
            pesanError(e);
            return false;
        }
    }

    public boolean simpanTempat(String jenisKendaraan, int tempat) {
        if (!jenisValid(jenisKendaraan)) {
            JOptionPane.showMessageDialog(null, "Jenis kendaraan harus Mobil atau Motor");
            return false;
        }
        if (tempat <= 0) {
            JOptionPane.showMessageDialog(null, "Nomor tempat harus lebih dari 0");
            return false;
        }
        if (cekDuplikatTempat(jenisKendaraan, tempat, 0)) {
            JOptionPane.showMessageDialog(null, "Tempat tersebut sudah terdaftar");
            return false;
        }
        String sql = "insert into master_tempat_cuci (jenis_kendaraan, tempat) values (?, ?)";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, jenisKendaraan);
            perintah.setInt(2, tempat);
            perintah.executeUpdate();
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
            return true;
        } catch (Exception e) {
            pesanError(e);
            return false;
        }
    }

    public boolean ubahTempat(String id, String jenisKendaraan, int tempat) {
        if (!jenisValid(jenisKendaraan)) {
            JOptionPane.showMessageDialog(null, "Jenis kendaraan harus Mobil atau Motor");
            return false;
        }
        if (tempat <= 0) {
            JOptionPane.showMessageDialog(null, "Nomor tempat harus lebih dari 0");
            return false;
        }
        int idInt;
        try {
            idInt = Integer.parseInt(id.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "ID tempat tidak valid");
            return false;
        }
        if (cekDuplikatTempat(jenisKendaraan, tempat, idInt)) {
            JOptionPane.showMessageDialog(null, "Tempat tersebut sudah terdaftar");
            return false;
        }
        String sql = "update master_tempat_cuci set jenis_kendaraan = ?, tempat = ? where id = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, jenisKendaraan);
            perintah.setInt(2, tempat);
            perintah.setInt(3, idInt);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil diubah");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data tempat tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    public boolean hapusTempat(String id) {
        String sql = "delete from master_tempat_cuci where id = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, id);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data tempat tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    // cek data kembar (jenis kendaraan + nomor tempat sama); idKecuali = id yang sedang diubah
    public boolean cekDuplikatTempat(String jenisKendaraan, int tempat, int idKecuali) {
        boolean ada = false;
        DUPLIKASIDATA = false;
        String sql = "select * from master_tempat_cuci where jenis_kendaraan = ? and tempat = ? and id <> ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, jenisKendaraan);
            perintah.setInt(2, tempat);
            perintah.setInt(3, idKecuali);
            try (ResultSet hasil = perintah.executeQuery()) {
                ada = hasil.next();
                if (ada) {
                    DUPLIKASIDATA = true;
                    VAR_ID_TEMPAT = hasil.getString("id");
                    VAR_JENIS_KENDARAAN = hasil.getString("jenis_kendaraan");
                    VAR_TEMPAT = hasil.getString("tempat");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return ada;
    }

    public boolean cekDuplikatTempat(String jenisKendaraan, int tempat) {
        return cekDuplikatTempat(jenisKendaraan, tempat, 0);
    }

    // tempat untuk combobox transaksi: {id, jenis_kendaraan, nomor tempat}
    public List<String[]> daftarTempat(String jenisKendaraan) {
        List<String[]> daftar = new ArrayList<>();
        String sql = "select id, jenis_kendaraan, tempat from master_tempat_cuci "
                + "where jenis_kendaraan like ? order by jenis_kendaraan, tempat";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, (jenisKendaraan == null || jenisKendaraan.isEmpty()) ? "%" : jenisKendaraan);
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    daftar.add(new String[]{
                        hasil.getString("id"),
                        hasil.getString("jenis_kendaraan"),
                        hasil.getString("tempat")
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return daftar;
    }

    public DefaultTableModel tampilTempat(String kataKunci) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Id", "Jenis Kendaraan", "Tempat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        String sql = "select id, jenis_kendaraan, tempat from master_tempat_cuci "
                + "where jenis_kendaraan like ? order by jenis_kendaraan, tempat";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, "%" + kataKunci + "%");
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    model.addRow(new Object[]{
                        hasil.getString("id"),
                        hasil.getString("jenis_kendaraan"),
                        hasil.getString("tempat")
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return model;
    }

    // ============================================================
    // ===================== KEPEMILIKAN KENDARAAN PELANGGAN =====================
    // ============================================================


    // nomor polisi disimpan huruf besar tanpa spasi di pinggir, contoh: "kt 111 it" -> "KT 111 IT"
    private String rapikanPolisi(String nomorPolisi) {
        return nomorPolisi == null ? "" : nomorPolisi.trim().replaceAll("\\s+", " ").toUpperCase();
    }

    // pelanggan Non Member (id 0) tidak punya data kendaraan
    private boolean pelangganBoleh(int idPelanggan) {
        if (idPelanggan == 0) {
            JOptionPane.showMessageDialog(null, "Pelanggan Non Member tidak bisa memiliki data kendaraan");
            return false;
        }
        return true;
    }

    public boolean simpanKepemilikan(int idPelanggan, int idKendaraan, String nomorPolisi) {
        if (!pelangganBoleh(idPelanggan)) {
            return false;
        }
        if (cekDuplikatKepemilikan(nomorPolisi, 0)) {
            JOptionPane.showMessageDialog(null, "Nomor polisi telah terdaftar");
            return false;
        }
        String sql = "insert into tst_kendaraan_pelanggan (id_pelanggan, id_kendaraan, nomor_polisi) values (?, ?, ?)";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setInt(1, idPelanggan);
            perintah.setInt(2, idKendaraan);
            perintah.setString(3, rapikanPolisi(nomorPolisi));
            perintah.executeUpdate();
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
            return true;
        } catch (Exception e) {
            pesanError(e);
            return false;
        }
    }

    public boolean ubahKepemilikan(String id, int idPelanggan, int idKendaraan, String nomorPolisi) {
        if (!pelangganBoleh(idPelanggan)) {
            return false;
        }
        int idInt;
        try {
            idInt = Integer.parseInt(id.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "ID kepemilikan tidak valid");
            return false;
        }
        if (cekDuplikatKepemilikan(nomorPolisi, idInt)) {
            JOptionPane.showMessageDialog(null, "Nomor polisi telah terdaftar");
            return false;
        }
        String sql = "update tst_kendaraan_pelanggan set id_pelanggan = ?, id_kendaraan = ?, nomor_polisi = ? where id = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setInt(1, idPelanggan);
            perintah.setInt(2, idKendaraan);
            perintah.setString(3, rapikanPolisi(nomorPolisi));
            perintah.setInt(4, idInt);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil diubah");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data kepemilikan tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    public boolean hapusKepemilikan(String id) {
        String sql = "delete from tst_kendaraan_pelanggan where id = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, id);
            if (perintah.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data kepemilikan tidak ditemukan");
        } catch (Exception e) {
            pesanError(e);
        }
        return false;
    }

    // cek nomor polisi yang sudah terdaftar; idKecuali = id yang sedang diubah
    public boolean cekDuplikatKepemilikan(String nomorPolisi, int idKecuali) {
        boolean ada = false;
        DUPLIKASIDATA = false;
        String sql = "select * from tst_kendaraan_pelanggan where nomor_polisi = ? and id <> ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, rapikanPolisi(nomorPolisi));
            perintah.setInt(2, idKecuali);
            try (ResultSet hasil = perintah.executeQuery()) {
                ada = hasil.next();
                if (ada) {
                    DUPLIKASIDATA = true;
                    VAR_ID_KEPEMILIKAN = hasil.getString("id");
                    VAR_NOMOR_POLISI = hasil.getString("nomor_polisi");
                    VAR_ID_PELANGGAN = hasil.getString("id_pelanggan");
                    VAR_ID_KENDARAAN = hasil.getString("id_kendaraan");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return ada;
    }

    public boolean cekDuplikatKepemilikan(String nomorPolisi) {
        return cekDuplikatKepemilikan(nomorPolisi, 0);
    }

    // kendaraan milik satu pelanggan (untuk combobox transaksi): {id_kendaraan, nama_kendaraan, nomor_polisi, jenis}
    public List<String[]> kendaraanByKode(String kodePelanggan) {
        List<String[]> daftar = new ArrayList<>();
        String sql = "select id_kendaraan, nama_kendaraan, nomor_polisi, jenis from vw_kendaraan_pelanggan "
                + "where kode_pelanggan = ? order by nama_kendaraan";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, kodePelanggan == null ? "" : kodePelanggan.trim().toUpperCase());
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    daftar.add(new String[]{
                        hasil.getString("id_kendaraan"),
                        hasil.getString("nama_kendaraan"),
                        hasil.getString("nomor_polisi"),
                        hasil.getString("jenis")
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return daftar;
    }

    // data untuk JTable (memakai view vw_kendaraan_pelanggan)
    public DefaultTableModel tampilKepemilikan(String kataKunci) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Id", "Id Pelanggan", "Id Kendaraan", "Kode Pelanggan", "Nama Pelanggan",
                    "Jenis", "Nama Kendaraan", "Merk Kendaraan", "Nomor Polisi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        String sql = "select id_kepemilikan, id_pelanggan, id_kendaraan, kode_pelanggan, nama, jenis, "
                + "nama_kendaraan, merk_kendaraan, nomor_polisi from vw_kendaraan_pelanggan "
                + "where nama like ? or kode_pelanggan like ? or nama_kendaraan like ? or nomor_polisi like ? "
                + "order by id_kepemilikan";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            String kunci = "%" + kataKunci + "%";
            for (int i = 1; i <= 4; i++) {
                perintah.setString(i, kunci);
            }
            try (ResultSet hasil = perintah.executeQuery()) {
                while (hasil.next()) {
                    model.addRow(new Object[]{
                        hasil.getString("id_kepemilikan"),
                        hasil.getString("id_pelanggan"),
                        hasil.getString("id_kendaraan"),
                        hasil.getString("kode_pelanggan"),
                        hasil.getString("nama"),
                        hasil.getString("jenis"),
                        hasil.getString("nama_kendaraan"),
                        hasil.getString("merk_kendaraan"),
                        hasil.getString("nomor_polisi")
                    });
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return model;
    }

    // ============================================================
    // ===================== TRANSAKSI PENCUCIAN =====================
    // ============================================================



    // tambah / kurangi total cuci (pelanggan / pegawai); tidak pernah di bawah 0
    private void ubahTotal(String sql, int selisih, Object kunci) throws Exception {
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setInt(1, selisih);
            perintah.setObject(2, kunci);
            perintah.executeUpdate();
        }
    }

    // naik/turunkan total cuci pelanggan (kalau member) dan pegawai sesuai jenis kendaraan
    private void sesuaikanTotal(int selisih, String jenisKendaraan, String kode,
            int idPegawai1, Integer idPegawai2) throws Exception {
        String kolom = "Mobil".equals(jenisKendaraan) ? "total_cuci_mobil" : "total_cuci_motor";
        if (!KODE_NON_MEMBER.equals(kode)) {
            ubahTotal("update master_pelanggan set " + kolom + " = greatest(" + kolom
                    + " + ?, 0) where kode_pelanggan = ?", selisih, kode);
        }
        String sqlPegawai = "update master_pegawai set " + kolom + " = greatest(" + kolom
                + " + ?, 0) where id_pegawai = ?";
        ubahTotal(sqlPegawai, selisih, idPegawai1);
        if (idPegawai2 != null) {
            ubahTotal(sqlPegawai, selisih, idPegawai2);
        }
    }

    private boolean ada(String sql, Object... param) throws Exception {
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) {
                perintah.setObject(i + 1, param[i]);
            }
            try (ResultSet hasil = perintah.executeQuery()) {
                return hasil.next();
            }
        }
    }

    private boolean tolak(String pesan) {
        JOptionPane.showMessageDialog(null, pesan);
        return false;
    }

    // ===== simpan transaksi =====
    // kodePelanggan kosong = non-member, idPegawai2 boleh null, idTempat = Id baris master_tempat_cuci
    // kembalian dihitung otomatis dari harga paket cuci
    // hasil: id transaksi baru (untuk cetak nota), atau -1 kalau gagal
    public int simpanTransaksi(String kodePelanggan, int idKendaraan, int idJenisCuci,
            int idPegawai1, Integer idPegawai2, int dibayar, int idTempat, String petugas) {
        String kode = (kodePelanggan == null || kodePelanggan.trim().isEmpty())
                ? KODE_NON_MEMBER : kodePelanggan.trim().toUpperCase();
        if (petugas == null || petugas.trim().isEmpty()) {
            tolak("Petugas / kasir belum diisi");
            return -1;
        }
        Connection c = db();
        int idBaru = -1;
        try {
            // paket cuci: harga + jenis kendaraan
            int harga;
            String jenisPaket;
            try (PreparedStatement cek = c.prepareStatement(
                    "select harga_cuci, jenis_kendaraan from master_pencucian where id_jenis_cuci = ?")) {
                cek.setInt(1, idJenisCuci);
                try (ResultSet hasil = cek.executeQuery()) {
                    if (!hasil.next()) {
                        tolak("Lengkapi Data Terlebih Dahulu (paket cuci tidak ditemukan)");
                        return -1;
                    }
                    harga = hasil.getInt("harga_cuci");
                    jenisPaket = hasil.getString("jenis_kendaraan");
                }
            }

            // pelanggan harus ada
            if (!ada("select 1 from master_pelanggan where kode_pelanggan = ?", kode)) {
                tolak("Kode pelanggan " + kode + " tidak ditemukan");
                return -1;
            }
            // kendaraan harus ada dan jenisnya sama dengan paket cuci
            if (!ada("select 1 from master_kendaraan where id_kendaraan = ? and jenis = ?", idKendaraan, jenisPaket)) {
                tolak("Kendaraan tidak ditemukan atau jenisnya tidak sesuai dengan paket cuci (" + jenisPaket + ")");
                return -1;
            }
            // pelanggan member hanya boleh memakai kendaraan miliknya
            if (!KODE_NON_MEMBER.equals(kode) && !ada(
                    "select 1 from vw_kendaraan_pelanggan where kode_pelanggan = ? and id_kendaraan = ?",
                    kode, idKendaraan)) {
                tolak("Kendaraan tersebut bukan milik pelanggan " + kode);
                return -1;
            }
            // tempat harus ada dan jenisnya sama
            if (!ada("select 1 from master_tempat_cuci where id = ? and jenis_kendaraan = ?", idTempat, jenisPaket)) {
                tolak("Tempat cuci tidak ditemukan atau bukan untuk " + jenisPaket);
                return -1;
            }
            // pegawai
            if (!ada("select 1 from master_pegawai where id_pegawai = ? and status = 'Aktif'", idPegawai1)) {
                tolak("Pegawai 1 tidak ditemukan atau berstatus Nonaktif");
                return -1;
            }
            if (idPegawai2 != null) {
                if (idPegawai2 == idPegawai1) {
                    tolak("Pegawai 1 dan Pegawai 2 tidak boleh orang yang sama");
                    return -1;
                }
                if (!ada("select 1 from master_pegawai where id_pegawai = ? and status = 'Aktif'", idPegawai2)) {
                    tolak("Pegawai 2 tidak ditemukan atau berstatus Nonaktif");
                    return -1;
                }
            }
            if (dibayar < harga) {
                tolak("Lengkapi Data Terlebih Dahulu (uang cash kurang dari harga cuci: " + harga + ")");
                return -1;
            }
            int kembali = dibayar - harga;

            c.setAutoCommit(false);

            String sqlSimpan = "insert into transaksi_pencucian "
                    + "(tgl_transaksi, kode_pelanggan, id_kendaraan, id_jenis_cuci, id_pegawai_1, id_pegawai_2, "
                    + "dibayar, kembali, tempat, status, petugas) "
                    + "values (now(), ?, ?, ?, ?, ?, ?, ?, ?, 'Selesai', ?)";
            try (PreparedStatement perintah = c.prepareStatement(sqlSimpan, Statement.RETURN_GENERATED_KEYS)) {
                perintah.setString(1, kode);
                perintah.setInt(2, idKendaraan);
                perintah.setInt(3, idJenisCuci);
                perintah.setInt(4, idPegawai1);
                if (idPegawai2 == null) {
                    perintah.setNull(5, Types.INTEGER);
                } else {
                    perintah.setInt(5, idPegawai2);
                }
                perintah.setInt(6, dibayar);
                perintah.setInt(7, kembali);
                perintah.setInt(8, idTempat);
                perintah.setString(9, petugas.trim());
                perintah.executeUpdate();
                try (ResultSet kunci = perintah.getGeneratedKeys()) {
                    if (kunci.next()) {
                        idBaru = kunci.getInt(1);
                    }
                }
            }

            sesuaikanTotal(1, jenisPaket, kode, idPegawai1, idPegawai2);

            c.commit();
            JOptionPane.showMessageDialog(null, "transaksi berhasil, kembalian: " + kembali);
        } catch (Exception e) {
            idBaru = -1;
            try {
                c.rollback();
            } catch (Exception ex) {
                // abaikan
            }
            pesanError(e);
        } finally {
            try {
                c.setAutoCommit(true);
            } catch (Exception ex) {
                // abaikan
            }
        }
        return idBaru;
    }

    // ===== ubah status: "Selesai" <-> "Batal" =====
    // transaksi tidak dihapus supaya laporan tetap lengkap; total cuci ikut disesuaikan
    public boolean ubahStatusTransaksi(String idTransaksi, String statusBaru) {
        if (!"Selesai".equals(statusBaru) && !"Batal".equals(statusBaru)) {
            JOptionPane.showMessageDialog(null, "Status harus Selesai atau Batal");
            return false;
        }
        Connection c = db();
        try {
            String statusLama;
            String kode;
            String jenis;
            int pegawai1;
            Integer pegawai2 = null;
            String sql = "select t.status, t.kode_pelanggan, t.id_pegawai_1, t.id_pegawai_2, p.jenis_kendaraan "
                    + "from transaksi_pencucian t join master_pencucian p on p.id_jenis_cuci = t.id_jenis_cuci "
                    + "where t.id_transaksi = ?";
            try (PreparedStatement cek = c.prepareStatement(sql)) {
                cek.setString(1, idTransaksi);
                try (ResultSet hasil = cek.executeQuery()) {
                    if (!hasil.next()) {
                        JOptionPane.showMessageDialog(null, "transaksi tidak ditemukan");
                        return false;
                    }
                    statusLama = hasil.getString("status");
                    kode = hasil.getString("kode_pelanggan");
                    jenis = hasil.getString("jenis_kendaraan");
                    pegawai1 = hasil.getInt("id_pegawai_1");
                    int p2 = hasil.getInt("id_pegawai_2");
                    if (!hasil.wasNull()) {
                        pegawai2 = p2;
                    }
                }
            }
            if (statusBaru.equals(statusLama)) {
                JOptionPane.showMessageDialog(null, "Status transaksi sudah " + statusLama);
                return false;
            }

            c.setAutoCommit(false);
            try (PreparedStatement perintah = c.prepareStatement(
                    "update transaksi_pencucian set status = ? where id_transaksi = ?")) {
                perintah.setString(1, statusBaru);
                perintah.setString(2, idTransaksi);
                perintah.executeUpdate();
            }
            // Batal -> total cuci berkurang, Selesai lagi -> bertambah
            sesuaikanTotal("Batal".equals(statusBaru) ? -1 : 1, jenis, kode, pegawai1, pegawai2);
            c.commit();
            JOptionPane.showMessageDialog(null, "status berhasil diubah");
            return true;
        } catch (Exception e) {
            try {
                c.rollback();
            } catch (Exception ex) {
                // abaikan
            }
            pesanError(e);
            return false;
        } finally {
            try {
                c.setAutoCommit(true);
            } catch (Exception ex) {
                // abaikan
            }
        }
    }

    // ============================================================
    // ===================== HISTORI & LAPORAN (VIEW) =====================
    // ============================================================


    private DefaultTableModel modelKosong() {
        return new DefaultTableModel(new Object[]{"Id Transaksi", "Tanggal", "Kode Pelanggan", "Nama Pelanggan",
            "Kendaraan", "Jenis Cuci", "Harga", "Pegawai 1", "Pegawai 2", "Dibayar", "Kembali",
            "Tempat", "Status", "Petugas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void isiModel(DefaultTableModel model, ResultSet hasil) throws Exception {
        while (hasil.next()) {
            model.addRow(new Object[]{
                hasil.getString("id_transaksi"),
                hasil.getString("tgl_transaksi"),
                hasil.getString("kode_pelanggan"),
                hasil.getString("nama_pelanggan"),
                hasil.getString("nama_kendaraan") + " " + hasil.getString("merk_kendaraan"),
                hasil.getString("jenis_cuci"),
                hasil.getString("harga_cuci"),
                hasil.getString("pegawai_1"),
                hasil.getString("pegawai_2"),
                hasil.getString("dibayar"),
                hasil.getString("kembali"),
                hasil.getString("jenis_tempat") + " " + hasil.getString("tempat"),
                hasil.getString("status"),
                hasil.getString("petugas")
            });
        }
    }

    // HISTORI (kataKunci kosong = semua)
    public DefaultTableModel tampilHistori(String kataKunci) {
        DefaultTableModel model = modelKosong();
        String sql = "select * from vw_transaksi_pencucian "
                + "where kode_pelanggan like ? or nama_pelanggan like ? or nama_kendaraan like ? "
                + "or jenis_cuci like ? or pegawai_1 like ? or pegawai_2 like ? or status like ? or petugas like ? "
                + "order by tgl_transaksi desc, id_transaksi desc";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            String kunci = "%" + kataKunci + "%";
            for (int i = 1; i <= 8; i++) {
                perintah.setString(i, kunci);
            }
            try (ResultSet hasil = perintah.executeQuery()) {
                isiModel(model, hasil);
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return model;
    }

    // LAPORAN per tanggal (yyyy-mm-dd), sampai tanggal ikut dihitung
    public DefaultTableModel tampilLaporan(String dari, String sampai) {
        DefaultTableModel model = modelKosong();
        String sql = "select * from vw_transaksi_pencucian "
                + "where tgl_transaksi >= ? and tgl_transaksi < date_add(?, interval 1 day) "
                + "order by tgl_transaksi desc, id_transaksi desc";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, dari);
            perintah.setString(2, sampai);
            try (ResultSet hasil = perintah.executeQuery()) {
                isiModel(model, hasil);
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return model;
    }

    // total pendapatan transaksi berstatus Selesai
    public double totalPendapatan(String dari, String sampai) {
        double total = 0;
        String sql = "select coalesce(sum(dibayar - kembali), 0) as total from vw_transaksi_pencucian "
                + "where tgl_transaksi >= ? and tgl_transaksi < date_add(?, interval 1 day) and status = 'Selesai'";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, dari);
            perintah.setString(2, sampai);
            try (ResultSet hasil = perintah.executeQuery()) {
                if (hasil.next()) {
                    total = hasil.getDouble("total");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return total;
    }

    // jumlah transaksi berstatus Selesai
    public int jumlahTransaksi(String dari, String sampai) {
        int jumlah = 0;
        String sql = "select count(*) as jml from vw_transaksi_pencucian "
                + "where tgl_transaksi >= ? and tgl_transaksi < date_add(?, interval 1 day) and status = 'Selesai'";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setString(1, dari);
            perintah.setString(2, sampai);
            try (ResultSet hasil = perintah.executeQuery()) {
                if (hasil.next()) {
                    jumlah = hasil.getInt("jml");
                }
            }
        } catch (Exception e) {
            pesanError(e);
        }
        return jumlah;
    }

    // teks nota untuk satu transaksi
    public String ambilNota(int idTransaksi) {
        String sql = "select * from vw_transaksi_pencucian where id_transaksi = ?";
        try (PreparedStatement perintah = db().prepareStatement(sql)) {
            perintah.setInt(1, idTransaksi);
            try (ResultSet h = perintah.executeQuery()) {
                if (h.next()) {
                    String p2 = h.getString("pegawai_2");
                    return "===== NOTA JASA PENCUCIAN =====\n"
                            + "No. Transaksi : " + h.getString("id_transaksi") + "\n"
                            + "Tanggal       : " + h.getString("tgl_transaksi") + "\n"
                            + "Pelanggan     : " + h.getString("kode_pelanggan") + " - " + h.getString("nama_pelanggan") + "\n"
                            + "Kendaraan     : " + h.getString("nama_kendaraan") + " " + h.getString("merk_kendaraan") + "\n"
                            + "Jenis Cuci    : " + h.getString("jenis_cuci") + "\n"
                            + "Tempat        : " + h.getString("jenis_tempat") + " " + h.getString("tempat") + "\n"
                            + "Pegawai       : " + h.getString("pegawai_1") + (p2 == null ? "" : ", " + p2) + "\n"
                            + "-------------------------------\n"
                            + "Harga         : Rp " + h.getBigDecimal("harga_cuci").toPlainString() + "\n"
                            + "Dibayar       : Rp " + h.getBigDecimal("dibayar").toPlainString() + "\n"
                            + "Kembali       : Rp " + h.getBigDecimal("kembali").toPlainString() + "\n"
                            + "Petugas       : " + h.getString("petugas") + "\n"
                            + "===============================";
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return "Nota tidak ditemukan";
    }
}
