package frame;

import crud.crud;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;


public class frame_kepemilikan extends javax.swing.JFrame {
     crud Perintah = new crud();
    String idTerpilih = "";
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frame_kepemilikan.class.getName());

   
    public frame_kepemilikan() {
        initComponents();
        setLocationRelativeTo(null);
        muatCombo();
        tampilData();
    }
private void muatCombo() {
        cmbPelanggan.removeAllItems();
        for (String[] p : Perintah.daftarPelanggan()) {          // {id, kode, nama}
            cmbPelanggan.addItem(new Item(p[0], p[1] + " - " + p[2]));
        }
        cmbKendaraan.removeAllItems();
        for (String[] k : Perintah.daftarKendaraan()) {          // {id, nama, merk, jenis}
            cmbKendaraan.addItem(new Item(k[0], k[1] + " " + k[2] + " (" + k[3] + ")", k[3]));
        }
    }

    private void tampilData() {
        tableKepemilikan.setModel(Perintah.tampilKepemilikan(""));
    }

    private void kosongkan() {
        idTerpilih = "";
        muatCombo();
        txtNopol.setText("");
        tableKepemilikan.clearSelection();
    }

    private void pilihItem(JComboBox<Item> combo, String id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id.equals(id)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private boolean valid() {
        if (cmbPelanggan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Belum ada data pelanggan, isi Master Pelanggan dulu");
            return false;
        }
        if (cmbKendaraan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Belum ada data kendaraan, isi Master Kendaraan dulu");
            return false;
        }
        if (txtNopol.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nomor Polisi Belum Diisi");
            txtNopol.requestFocus();
            return false;
        }
        return true;
    }

    private int idDari(JComboBox<Item> combo) {
        return Integer.parseInt(((Item) combo.getSelectedItem()).id);
    }

    private String teks(Object o) {
        return o == null ? "" : o.toString();
    }
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cmbPelanggan = new javax.swing.JComboBox<>();
        cmbKendaraan = new javax.swing.JComboBox<>();
        txtNopol = new javax.swing.JTextField();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableKepemilikan = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLabel1.setText("Pelanggan");

        jLabel2.setText("Kendaraan");

        jLabel3.setText("Nomor Polisi");

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnUbah.setText("Ubah");
        btnUbah.addActionListener(this::btnUbahActionPerformed);

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        tableKepemilikan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Id", "Kode", "Pelanggan", "Kendaraan", "Nomor Polisi"
            }
        ));
        tableKepemilikan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableKepemilikanMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tableKepemilikan);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 89, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnSimpan)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnUbah)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnHapus))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(cmbPelanggan, 0, 230, Short.MAX_VALUE)
                                .addComponent(cmbKendaraan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtNopol)))))
                .addContainerGap(42, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cmbPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtNopol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(27, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
 if (!valid()) {
            return;
        }
        if (Perintah.simpanKepemilikan(idDari(cmbPelanggan), idDari(cmbKendaraan), txtNopol.getText())) {
            kosongkan();
            tampilData();
        } else if (Perintah.DUPLIKASIDATA) {
            idTerpilih = Perintah.VAR_ID_KEPEMILIKAN;
            pilihItem(cmbPelanggan, Perintah.VAR_ID_PELANGGAN);
            pilihItem(cmbKendaraan, Perintah.VAR_ID_KENDARAAN);
            txtNopol.setText(Perintah.VAR_NOMOR_POLISI);
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
 if (idTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silahkan Pilih Data terlebih dahulu");
            return;
        }
        if (!valid()) {
            return;
        }
        if (Perintah.ubahKepemilikan(idTerpilih, idDari(cmbPelanggan), idDari(cmbKendaraan), txtNopol.getText())) {
            kosongkan();
            tampilData();
        }
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
  if (idTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silahkan Pilih Data terlebih dahulu");
            return;
        }
        int ya = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ya == JOptionPane.YES_OPTION && Perintah.hapusKepemilikan(idTerpilih)) {
            kosongkan();
            tampilData();
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void tableKepemilikanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableKepemilikanMouseClicked
  int b = tableKepemilikan.getSelectedRow();
        if (b < 0) {
            return;
        }
        idTerpilih = teks(tableKepemilikan.getValueAt(b, 0));
        pilihItem(cmbPelanggan, teks(tableKepemilikan.getValueAt(b, 1)));
        pilihItem(cmbKendaraan, teks(tableKepemilikan.getValueAt(b, 2)));
        txtNopol.setText(teks(tableKepemilikan.getValueAt(b, 8)));
    }//GEN-LAST:event_tableKepemilikanMouseClicked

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
        java.awt.EventQueue.invokeLater(() -> new frame_kepemilikan().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<Item> cmbKendaraan;
    private javax.swing.JComboBox<Item> cmbPelanggan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tableKepemilikan;
    private javax.swing.JTextField txtNopol;
    // End of variables declaration//GEN-END:variables
}
