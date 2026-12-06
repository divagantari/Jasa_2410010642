package frame;

import crud.crud;
import java.awt.Font;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextArea;

public class frame_transaksipencucian extends javax.swing.JFrame {
     crud Perintah = new crud();
    String idTerpilih = "";
    boolean memuat = false;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frame_transaksipencucian.class.getName());

    /**
     * Creates new form frame_transaksipencucian
     */
    public frame_transaksipencucian() {
        initComponents();
         setLocationRelativeTo(null);
        tableTransaksi.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        muatPegawai();
        muatKendaraan();
        tampilData();
    }
// ---------- isi combo ----------
    private void muatPegawai() {
        memuat = true;
        cmbPegawai1.removeAllItems();
        cmbPegawai2.removeAllItems();
        cmbPegawai2.addItem(new Item("", "- tidak ada -"));
        for (String[] p : Perintah.daftarPegawaiAktif()) {        // {id, nama}
            cmbPegawai1.addItem(new Item(p[0], p[1]));
            cmbPegawai2.addItem(new Item(p[0], p[1]));
        }
        memuat = false;
    }

    // kendaraan: Non Member = semua kendaraan, member = kendaraan miliknya
    private void muatKendaraan() {
        String kode = txtKode.getText().trim().toUpperCase();
        if (kode.isEmpty()) {
            kode = crud.KODE_NON_MEMBER;
        }
        txtKode.setText(kode);

        memuat = true;
        cmbKendaraan.removeAllItems();
        if (kode.equals(crud.KODE_NON_MEMBER)) {
            lblNama.setText("Non Member");
            for (String[] k : Perintah.daftarKendaraan()) {       // {id, nama, merk, jenis}
                cmbKendaraan.addItem(new Item(k[0], k[1] + " " + k[2] + " (" + k[3] + ")", k[3]));
            }
        } else {
            String[] data = Perintah.cariPelangganByKode(kode);   // {id, nama, no_hp} / null
            if (data == null) {
                lblNama.setText("Kode pelanggan tidak ditemukan");
            } else {
                lblNama.setText(data[1]);
                java.util.List<String[]> daftar = Perintah.kendaraanByKode(kode);  // {id, nama, nopol, jenis}
                for (String[] k : daftar) {
                    cmbKendaraan.addItem(new Item(k[0], k[1] + " - " + k[2] + " (" + k[3] + ")", k[3]));
                }
                if (daftar.isEmpty()) {
                    lblNama.setText(data[1] + " (belum punya kendaraan)");
                }
            }
        }
        memuat = false;
        muatPaketDanTempat();
    }

    // paket dan tempat mengikuti jenis kendaraan yang dipilih
    private void muatPaketDanTempat() {
        memuat = true;
        cmbPaket.removeAllItems();
        cmbTempat.removeAllItems();
        Item kend = (Item) cmbKendaraan.getSelectedItem();
        if (kend != null) {
            for (String[] p : Perintah.daftarPaket(kend.extra)) {  // {id, jenis_kendaraan, jenis_cuci, harga}
                cmbPaket.addItem(new Item(p[0], p[2] + " - Rp " + p[3], p[3]));
            }
            for (String[] t : Perintah.daftarTempat(kend.extra)) { // {id, jenis_kendaraan, nomor}
                cmbTempat.addItem(new Item(t[0], kend.extra + " nomor " + t[2]));
            }
        }
        memuat = false;
        hitung();
    }

    // hitung harga dan kembalian
    private void hitung() {
        Item p = (Item) cmbPaket.getSelectedItem();
        long harga = (p == null) ? 0 : Long.parseLong(p.extra);
        lblHarga.setText("Rp " + harga);
        try {
            long bayar = Long.parseLong(txtDibayar.getText().trim());
            lblKembali.setText(bayar >= harga ? "Rp " + (bayar - harga) : "uang kurang Rp " + (harga - bayar));
        } catch (NumberFormatException e) {
            lblKembali.setText("Rp 0");
        }
    }

    // ---------- tabel histori ----------
    private void tampilData() {
        tableTransaksi.setModel(Perintah.tampilHistori(txtCari.getText().trim()));
        for (int k = 0; k < tableTransaksi.getColumnCount(); k++) {
            tableTransaksi.getColumnModel().getColumn(k).setPreferredWidth(k == 1 ? 140 : 110);
        }
    }

    private void kosongkan() {
        txtKode.setText(crud.KODE_NON_MEMBER);
        txtDibayar.setText("");
        muatPegawai();
        muatKendaraan();
        tableTransaksi.clearSelection();
        idTerpilih = "";
        tampilData();
    }

    private void tampilNota(int idTransaksi) {
        JTextArea area = new JTextArea(Perintah.ambilNota(idTransaksi));
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, area, "Nota Transaksi", JOptionPane.PLAIN_MESSAGE);
    }
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtKode = new javax.swing.JTextField();
        btnCek = new javax.swing.JButton();
        lblNama = new javax.swing.JLabel();
        cmbKendaraan = new javax.swing.JComboBox<>();
        cmbPaket = new javax.swing.JComboBox<>();
        cmbTempat = new javax.swing.JComboBox<>();
        txtPetugas = new javax.swing.JTextField();
        btnSimpan = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        cmbPegawai1 = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        cmbPegawai2 = new javax.swing.JComboBox<>();
        lblHarga = new javax.swing.JLabel();
        txtDibayar = new javax.swing.JTextField();
        lblKembali = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        btnStatus = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableTransaksi = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLabel1.setText("Kode Pelanggam");

        jLabel2.setText("Nama Pelanggan");

        jLabel3.setText("Kendaraan");

        jLabel4.setText("Paket Cuci");

        jLabel5.setText("Tempat");

        jLabel6.setText("Petugas / Kasir");

        txtKode.setText("CUS00000");
        txtKode.addActionListener(this::txtKodeActionPerformed);

        btnCek.setText("Cek");
        btnCek.addActionListener(this::btnCekActionPerformed);

        lblNama.setText("Non Member");

        cmbKendaraan.addActionListener(this::cmbKendaraanActionPerformed);

        cmbPaket.addActionListener(this::cmbPaketActionPerformed);

        btnSimpan.setText("Simpan Transaksi");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnReset.setText("Reset");
        btnReset.addActionListener(this::btnResetActionPerformed);

        jLabel8.setText("Cari");

        txtCari.addActionListener(this::txtCariActionPerformed);
        txtCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariKeyReleased(evt);
            }
        });

        jLabel9.setText("Pegawai 1");

        jLabel10.setText("Pegawai 2");

        jLabel11.setText("Harga");

        jLabel12.setText("Dibayar (cash)");

        jLabel13.setText("Kembali");

        jLabel14.setText("Ubah Status");

        lblHarga.setText("Rp 0");

        txtDibayar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDibayarKeyReleased(evt);
            }
        });

        lblKembali.setText("Rp 0");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Selesai", "Batal" }));

        btnStatus.setText("Ubah Status");
        btnStatus.addActionListener(this::btnStatusActionPerformed);

        tableTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Id", "Tanggal", "Kode", "Nama", "Kendaraan", "Jenis Cuci", "Harga", "Pegawai", "Status"
            }
        ));
        tableTransaksi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableTransaksiMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tableTransaksi);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 684, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(36, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtPetugas)
                            .addComponent(cmbTempat, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbKendaraan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbPaket, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(txtKode)
                                            .addComponent(lblNama, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnCek, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnReset)))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cmbPegawai1, 0, 180, Short.MAX_VALUE)
                                    .addComponent(cmbPegawai2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtDibayar)
                                    .addComponent(lblKembali, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblHarga, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtKode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCek)
                    .addComponent(jLabel9)
                    .addComponent(cmbPegawai1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(lblNama)
                    .addComponent(jLabel10)
                    .addComponent(cmbPegawai2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addComponent(lblHarga))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbPaket, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(txtDibayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbTempat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13)
                    .addComponent(lblKembali))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtPetugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnReset)
                    .addComponent(jLabel14)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnStatus))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 261, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(44, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCekActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekActionPerformed
 muatKendaraan();
    }//GEN-LAST:event_btnCekActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
 Item kend = (Item) cmbKendaraan.getSelectedItem();
        Item pkt = (Item) cmbPaket.getSelectedItem();
        Item tmp = (Item) cmbTempat.getSelectedItem();
        Item p1 = (Item) cmbPegawai1.getSelectedItem();
        Item p2 = (Item) cmbPegawai2.getSelectedItem();

        if (kend == null) {
            JOptionPane.showMessageDialog(this, "Kendaraan Belum Dipilih");
            return;
        }
        if (pkt == null) {
            JOptionPane.showMessageDialog(this, "Paket Cuci Belum Dipilih (isi Master Paket Pencucian)");
            return;
        }
        if (tmp == null) {
            JOptionPane.showMessageDialog(this, "Tempat Belum Dipilih (isi Master Tempat Cuci)");
            return;
        }
        if (p1 == null) {
            JOptionPane.showMessageDialog(this, "Pegawai 1 Belum Dipilih (isi Master Pegawai)");
            return;
        }
        if (txtDibayar.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Uang Dibayar Belum Diisi");
            txtDibayar.requestFocus();
            return;
        }
        int bayar;
        try {
            bayar = Integer.parseInt(txtDibayar.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Uang Dibayar harus berupa angka bulat");
            txtDibayar.requestFocus();
            return;
        }
        if (txtPetugas.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Petugas / Kasir Belum Diisi");
            txtPetugas.requestFocus();
            return;
        }
        Integer idP2 = (p2 == null || p2.id.isEmpty()) ? null : Integer.valueOf(p2.id);

        int idBaru = Perintah.simpanTransaksi(txtKode.getText().trim(), Integer.parseInt(kend.id),
                Integer.parseInt(pkt.id), Integer.parseInt(p1.id), idP2, bayar,
                Integer.parseInt(tmp.id), txtPetugas.getText().trim());
        if (idBaru > 0) {
            tampilNota(idBaru);
            kosongkan();
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void txtCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCariActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
kosongkan();
    }//GEN-LAST:event_btnResetActionPerformed

    private void txtKodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtKodeActionPerformed
   muatKendaraan();
    }//GEN-LAST:event_txtKodeActionPerformed

    private void cmbKendaraanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbKendaraanActionPerformed
    if (!memuat) {
            muatPaketDanTempat();
        }
    }//GEN-LAST:event_cmbKendaraanActionPerformed

    private void cmbPaketActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPaketActionPerformed
    if (!memuat) {
            hitung();
        }
    }//GEN-LAST:event_cmbPaketActionPerformed

    private void txtDibayarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDibayarKeyReleased
   hitung();
    }//GEN-LAST:event_txtDibayarKeyReleased

    private void txtCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariKeyReleased
  tampilData();
    }//GEN-LAST:event_txtCariKeyReleased

    private void tableTransaksiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableTransaksiMouseClicked
 int b = tableTransaksi.getSelectedRow();
        if (b < 0) {
            return;
        }
        idTerpilih = String.valueOf(tableTransaksi.getValueAt(b, 0));
        cmbStatus.setSelectedItem(String.valueOf(tableTransaksi.getValueAt(b, 12)));
    }//GEN-LAST:event_tableTransaksiMouseClicked

    private void btnStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStatusActionPerformed
 if (idTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silahkan Pilih Data terlebih dahulu");
            return;
        }
        if (Perintah.ubahStatusTransaksi(idTerpilih, cmbStatus.getSelectedItem().toString())) {
            idTerpilih = "";
            tampilData();
        }
    }//GEN-LAST:event_btnStatusActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new frame_transaksipencucian().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCek;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnStatus;
    private javax.swing.JComboBox<Item> cmbKendaraan;
    private javax.swing.JComboBox<Item> cmbPaket;
    private javax.swing.JComboBox<Item> cmbPegawai1;
    private javax.swing.JComboBox<Item> cmbPegawai2;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<Item> cmbTempat;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblKembali;
    private javax.swing.JLabel lblNama;
    private javax.swing.JTable tableTransaksi;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtDibayar;
    private javax.swing.JTextField txtKode;
    private javax.swing.JTextField txtPetugas;
    // End of variables declaration//GEN-END:variables
}
