/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frame;

import penyewaan.kwitansi;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.ArrayList;

/**
 *
 * @author user
 */
public class frameKwitansi extends javax.swing.JFrame {

    private static final String URL = "jdbc:mysql://localhost:3306/rental_mobil";
    private static final String USER = "root";
    private static final String PASS = "";

    private boolean isEditMode = false;

    /**
     * Creates new form frameKwitansi
     */
    public frameKwitansi() {
        initComponents();
        
        // Setup awal
        loadTable();
        loadComboBoxIdSewa();
        autoNumber();

        FieldNo.setEnabled(false);
        FieldTotal.setEnabled(false); 

        TblKwitansi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = TblKwitansi.getSelectedRow();
                if (baris != -1) {
                    isEditMode = true;
                    
                    String noKwitansi = TblKwitansi.getValueAt(baris, 0).toString();
                    String tanggal = TblKwitansi.getValueAt(baris, 1).toString();
                    String idSewa = TblKwitansi.getValueAt(baris, 2).toString();
                    String total = TblKwitansi.getValueAt(baris, 5).toString();

                    FieldNo.setText(noKwitansi);
                    FieldTgl.setText(tanggal);
                    FieldTotal.setText(total);
                    CmbId.setSelectedItem(idSewa);
                    BtnSimpan.setEnabled(false);
                    BtnUbah.setEnabled(true);
                    BtnHapus.setEnabled(true);
                }
            }
        });

        CmbId.addActionListener(evt -> {
            if (CmbId.getSelectedItem() != null) {
                String selectedId = CmbId.getSelectedItem().toString();
                cariTotalBayar(selectedId);
            }
        });

        initButtonActions();
    }

    private void cariTotalBayar(String idSewa) {
        String sql = "SELECT total_bayar FROM sewa WHERE id_sewa = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, idSewa);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                FieldTotal.setText(String.valueOf(rs.getInt("total_bayar")));
            } else {
                FieldTotal.setText("0");
            }
        } catch (SQLException e) {
            System.out.println("Gagal ambil total bayar: " + e.getMessage());
        }
    }

    private void autoNumber() {
        String sql = "SELECT no_kwitansi FROM kwitansi ORDER BY no_kwitansi DESC LIMIT 1";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                String noTerakhir = rs.getString("no_kwitansi");
                String angkaStr = noTerakhir.substring(9); 
                int angka = Integer.parseInt(angkaStr) + 1;

                String noBaru = String.format("KWITANSI-%03d", angka);
                FieldNo.setText(noBaru);
            } else {
                FieldNo.setText("KWITANSI-001");
            }
        } catch (SQLException | NumberFormatException | StringIndexOutOfBoundsException e) {
            FieldNo.setText("KWITANSI-001");
        }
    }

    private void loadTable() {
        DefaultTableModel model = kwitansi.getTableModel();
        TblKwitansi.setModel(model);
    }

    private void loadComboBoxIdSewa() {
        CmbId.removeAllItems();
        ArrayList<String> listId = kwitansi.getListIdSewa();
        for (String id : listId) {
            CmbId.addItem(id);
        }
    }

    private void resetForm() {
        isEditMode = false;
        autoNumber();
        FieldTgl.setText("");
        FieldTotal.setText("");
        
        if (CmbId.getItemCount() > 0) {
            CmbId.setSelectedIndex(0);
        }
        
        TblKwitansi.clearSelection();
        BtnSimpan.setEnabled(true);
        BtnUbah.setEnabled(false);
        BtnHapus.setEnabled(false);
    }

    private boolean validasiInput() {
        if (FieldNo.getText().isEmpty() || FieldTgl.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void initButtonActions() {
        BtnSimpan.addActionListener(evt -> {
            if (validasiInput()) {
                String no = FieldNo.getText();
                String tgl = FieldTgl.getText();
                int idSewa = Integer.parseInt(CmbId.getSelectedItem().toString());
                int total = Integer.parseInt(FieldTotal.getText());

                kwitansi k = new kwitansi(no, tgl, "", "", total);
                k.setIdSewa(idSewa);

                kwitansi.tambahData(k);
                loadTable();
                resetForm();
            }
        });

        BtnUbah.addActionListener(evt -> {
            if (validasiInput()) {
                String no = FieldNo.getText();
                String tgl = FieldTgl.getText();
                int idSewa = Integer.parseInt(CmbId.getSelectedItem().toString());
                int total = Integer.parseInt(FieldTotal.getText());

                kwitansi k = new kwitansi(no, tgl, "", "", total);
                k.setIdSewa(idSewa);

                kwitansi.ubahData(0, k);
                loadTable();
                resetForm();
            }
        });

        BtnHapus.addActionListener(evt -> {
            String no = FieldNo.getText();
            int confirm = JOptionPane.showConfirmDialog(this, "Hapus data No: " + no + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                kwitansi.hapusData(no);
                loadTable();
                resetForm();
            }
        });

        BtnUlang.addActionListener(evt -> {
            resetForm();
            loadComboBoxIdSewa();
            loadTable();
        });

        BtnKembali.addActionListener(evt -> {
             int pilihan = JOptionPane.showConfirmDialog(this, "Keluar dari menu Kwitansi?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
             if (pilihan == JOptionPane.YES_OPTION) {
                 dispose(); 
             }
        });

        BtnPrint.addActionListener(evt -> {
            kwitansi.cetakLaporan();
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TblKwitansi = new javax.swing.JTable();
        FieldNo = new javax.swing.JTextField();
        FieldTotal = new javax.swing.JTextField();
        FieldTgl = new javax.swing.JTextField();
        BtnSimpan = new javax.swing.JButton();
        BtnUbah = new javax.swing.JButton();
        BtnHapus = new javax.swing.JButton();
        BtnKembali = new javax.swing.JButton();
        BtnUlang = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        CmbId = new javax.swing.JComboBox<>();
        BtnPrint = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 2, 18)); // NOI18N
        jLabel1.setText("Menu Kwitansi");

        jLabel2.setText("No Kwitansi");

        jLabel4.setText("Id Sewa");

        jLabel5.setText("Tanggal");

        TblKwitansi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "No", "No. Kwitansi", "Tanggal", "Total Bayar"
            }
        ));
        jScrollPane1.setViewportView(TblKwitansi);

        BtnSimpan.setText("SIMPAN");

        BtnUbah.setText("UBAH");

        BtnHapus.setText("HAPUS");

        BtnKembali.setText("KEMBALI");

        BtnUlang.setText("Muat Ulang");

        jLabel3.setText("Total Bayar");

        CmbId.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        BtnPrint.setText("Print");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(212, 212, 212)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 491, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(BtnPrint)
                        .addGap(18, 18, 18)
                        .addComponent(BtnUlang))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(BtnSimpan)
                        .addGap(18, 18, 18)
                        .addComponent(BtnUbah)
                        .addGap(18, 18, 18)
                        .addComponent(BtnHapus)
                        .addGap(159, 159, 159)
                        .addComponent(BtnKembali)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addGap(0, 32, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(133, 133, 133)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel5))
                        .addGap(53, 53, 53)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(FieldTgl, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(FieldTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel2)
                            .addComponent(jLabel4))
                        .addGap(49, 49, 49)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(CmbId, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(FieldNo))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1)
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(FieldNo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel4)
                    .addComponent(CmbId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(FieldTgl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(FieldTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnUlang)
                    .addComponent(BtnPrint))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtnSimpan)
                    .addComponent(BtnUbah)
                    .addComponent(BtnHapus)
                    .addComponent(BtnKembali))
                .addContainerGap(23, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(frameKwitansi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(frameKwitansi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(frameKwitansi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(frameKwitansi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new frameKwitansi().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnHapus;
    private javax.swing.JButton BtnKembali;
    private javax.swing.JButton BtnPrint;
    private javax.swing.JButton BtnSimpan;
    private javax.swing.JButton BtnUbah;
    private javax.swing.JButton BtnUlang;
    private javax.swing.JComboBox<String> CmbId;
    private javax.swing.JTextField FieldNo;
    private javax.swing.JTextField FieldTgl;
    private javax.swing.JTextField FieldTotal;
    private javax.swing.JTable TblKwitansi;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}