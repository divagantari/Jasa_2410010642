package frame;

import crud.crud;
import javax.swing.JOptionPane;

public class frame_tempatcuci extends javax.swing.JFrame {
    crud Perintah = new crud();
    String idTerpilih = "";
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frame_tempatcuci.class.getName());

    /**
     * Creates new form frame_tempatcuci
     */
    public frame_tempatcuci() {
        initComponents();
        setLocationRelativeTo(null);
        tampilData();
    }
private void tampilData() {
        tableTempat.setModel(Perintah.tampilTempat(""));
    }

    private void kosongkan() {
        idTerpilih = "";
        cmbJenis.setSelectedIndex(0);
        txtTempat.setText("");
        tableTempat.clearSelection();
    }

    // return nomor tempat, atau -1 kalau isiannya salah
    private int nomorTempat() {
        if (txtTempat.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nomor Tempat Belum Diisi");
            txtTempat.requestFocus();
            return -1;
        }
        try {
            int n = Integer.parseInt(txtTempat.getText().trim());
            if (n > 0) {
                return n;
            }
        } catch (NumberFormatException e) {
            // pesan di bawah
        }
        JOptionPane.showMessageDialog(this, "Nomor Tempat harus angka bulat lebih dari 0");
        txtTempat.requestFocus();
        return -1;
    }

    private String teks(Object o) {
        return o == null ? "" : o.toString();
    }
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cmbJenis = new javax.swing.JComboBox<>();
        txtTempat = new javax.swing.JTextField();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableTempat = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLabel1.setText("Jenis Kendaraan");

        jLabel2.setText("Nomor Tempat");

        cmbJenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mobil", "Motor" }));

        txtTempat.addActionListener(this::txtTempatActionPerformed);

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnUbah.setText("Ubah");
        btnUbah.addActionListener(this::btnUbahActionPerformed);

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        tableTempat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Id", "Jenis Kendaraan", "Tempat"
            }
        ));
        tableTempat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableTempatMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tableTempat);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSimpan)
                        .addGap(19, 19, 19)
                        .addComponent(btnUbah)
                        .addGap(18, 18, 18)
                        .addComponent(btnHapus)
                        .addGap(76, 76, 76))
                    .addComponent(cmbJenis, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTempat, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(46, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 451, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cmbJenis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtTempat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(37, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
 int n = nomorTempat();
        if (n < 0) {
            return;
        }
        if (Perintah.simpanTempat(cmbJenis.getSelectedItem().toString(), n)) {
            kosongkan();
            tampilData();
        } else if (Perintah.DUPLIKASIDATA) {
            idTerpilih = Perintah.VAR_ID_TEMPAT;
            cmbJenis.setSelectedItem(Perintah.VAR_JENIS_KENDARAAN);
            txtTempat.setText(Perintah.VAR_TEMPAT);
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
if (idTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silahkan Pilih Data terlebih dahulu");
            return;
        }
        int n = nomorTempat();
        if (n < 0) {
            return;
        }
        if (Perintah.ubahTempat(idTerpilih, cmbJenis.getSelectedItem().toString(), n)) {
            kosongkan();
            tampilData();
        }
    }//GEN-LAST:event_btnUbahActionPerformed

    private void txtTempatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTempatActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTempatActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
 if (idTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silahkan Pilih Data terlebih dahulu");
            return;
        }
        int ya = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ya == JOptionPane.YES_OPTION && Perintah.hapusTempat(idTerpilih)) {
            kosongkan();
            tampilData();
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void tableTempatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableTempatMouseClicked
 int b = tableTempat.getSelectedRow();
        if (b < 0) {
            return;
        }
        idTerpilih = teks(tableTempat.getValueAt(b, 0));
        cmbJenis.setSelectedItem(teks(tableTempat.getValueAt(b, 1)));
        txtTempat.setText(teks(tableTempat.getValueAt(b, 2)));
    }//GEN-LAST:event_tableTempatMouseClicked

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
        java.awt.EventQueue.invokeLater(() -> new frame_tempatcuci().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cmbJenis;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tableTempat;
    private javax.swing.JTextField txtTempat;
    // End of variables declaration//GEN-END:variables
}
