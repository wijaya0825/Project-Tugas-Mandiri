package frame;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Vector;
import penyewaan.sewa;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author user
 */
public class frameSewa extends javax.swing.JFrame {

    private DefaultTableModel model;
    private boolean isEditMode = false;

    /**
     * Creates new form frameSewa1
     */
    public frameSewa() {
        initComponents();
        inisialisasiTabel();
        loadDataComboBox();
        kosongkanTextField();
        loadDataTabel();

        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                int baris = jTable1.getSelectedRow();
                if (baris != -1) {
                    isEditMode = true;

                    String idSewa = jTable1.getValueAt(baris, 0).toString();
                    String namaPenyewa = jTable1.getValueAt(baris, 1).toString();
                    String mobilNopol = jTable1.getValueAt(baris, 2).toString();
                    String namaSupir = jTable1.getValueAt(baris, 3).toString();
                    String tanggal = jTable1.getValueAt(baris, 4).toString();
                    String lamaSewa = jTable1.getValueAt(baris, 5).toString().replace(" Bulan", "");
                    String totalBiaya = jTable1.getValueAt(baris, 6).toString().replace("Rp ", "").replace(",", "");

                    jTextField1.setText(idSewa);
                    jTextField5.setText(tanggal);
                    jTextField6.setText(lamaSewa);
                    jTextField7.setText(totalBiaya);

                    String penyewaId = getIdPenyewaFromDatabase(namaPenyewa);
                    if (penyewaId != null) {
                        setComboBoxItem(jComboBox2, penyewaId + " - " + namaPenyewa);
                    }

                    if (!namaSupir.isEmpty() && !namaSupir.equals("-")) {
                        String supirId = getIdSupirFromDatabase(namaSupir);
                        if (supirId != null) {
                            setComboBoxItem(jComboBox3, supirId + " - " + namaSupir);
                        }
                    } else {
                        jComboBox3.setSelectedItem("0 - Tanpa Supir");
                    }

                    String nopol = extractNopolFromDisplay(mobilNopol);
                    if (nopol != null) {
                        setComboBoxItem(jComboBox4, nopol);
                    }
                }
            }
        });
    }

    private String getIdPenyewaFromDatabase(String namaPenyewa) {
        try {
            java.sql.Connection con = penyewaan.sewa.getKoneksi();
            String sql = "SELECT id_penyewa FROM penyewa WHERE nama = ?";
            java.sql.PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, namaPenyewa);
            java.sql.ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getString("id_penyewa");
            }
            rs.close();
            pst.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String getIdSupirFromDatabase(String namaSupir) {
        try {
            java.sql.Connection con = penyewaan.sewa.getKoneksi();
            String sql = "SELECT id_supir FROM supir WHERE nama = ?";
            java.sql.PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, namaSupir);
            java.sql.ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getString("id_supir");
            }
            rs.close();
            pst.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void setComboBoxItem(javax.swing.JComboBox<String> comboBox, String item) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            if (comboBox.getItemAt(i).equals(item)) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
        if (comboBox.getItemCount() > 0) {
            comboBox.setSelectedIndex(0);
        }
    }

    private String extractIdFromCombo(String displayText, String separator) {
        if (displayText.contains(separator)) {
            return displayText.split(separator)[0].trim();
        }
        return displayText;
    }

    private String extractNopolFromDisplay(String displayText) {
        if (displayText.contains("(") && displayText.contains(")")) {
            int start = displayText.indexOf("(") + 1;
            int end = displayText.indexOf(")");
            return displayText.substring(start, end);
        }
        return displayText;
    }

    private void inisialisasiTabel() {
        model = sewa.getTableModel();
        jTable1.setModel(model);
        jTextField1.setEditable(false);
    }

    private void loadDataTabel() {
        DefaultTableModel originalModel = sewa.getTableModel();

        DefaultTableModel sortedModel = new DefaultTableModel() {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class;
            }
        };

        for (int i = 0; i < originalModel.getColumnCount(); i++) {
            sortedModel.addColumn(originalModel.getColumnName(i));
        }

        Vector<Vector<Object>> allData = new Vector<>();
        for (int row = 0; row < originalModel.getRowCount(); row++) {
            Vector<Object> rowData = new Vector<>();
            for (int col = 0; col < originalModel.getColumnCount(); col++) {
                rowData.add(originalModel.getValueAt(row, col));
            }
            allData.add(rowData);
        }

        allData.sort((row1, row2) -> {
            try {
                String id1Str = row1.get(0).toString();
                String id2Str = row2.get(0).toString();

                int id1 = Integer.parseInt(id1Str);
                int id2 = Integer.parseInt(id2Str);

                return Integer.compare(id1, id2);
            } catch (NumberFormatException e) {
                return row1.get(0).toString().compareTo(row2.get(0).toString());
            }
        });

        for (Vector<Object> rowData : allData) {
            sortedModel.addRow(rowData);
        }

        model = sortedModel;
        jTable1.setModel(model);
    }

    private void loadDataComboBox() {
        Vector<String> listPenyewa = sewa.getListPenyewa();
        Vector<String> listSupir = sewa.getListSupir();
        Vector<String> listMobil = sewa.getListMobil();

        jComboBox2.removeAllItems();
        jComboBox3.removeAllItems();
        jComboBox4.removeAllItems();

        jComboBox2.addItem("Pilih Penyewa");
        jComboBox3.addItem("0 - Tanpa Supir");
        jComboBox4.addItem("Pilih Mobil");

        for (String penyewa : listPenyewa) {
            jComboBox2.addItem(penyewa);
        }

        for (String supir : listSupir) {
            jComboBox3.addItem(supir);
        }

        for (String mobil : listMobil) {
            jComboBox4.addItem(mobil);
        }
    }

    private void kosongkanTextField() {
        isEditMode = false;
        jTextField1.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
        jTextField7.setText("");

        if (jComboBox2.getItemCount() > 0) {
            jComboBox2.setSelectedIndex(0);
        }
        if (jComboBox3.getItemCount() > 0) {
            jComboBox3.setSelectedIndex(0);
        }
        if (jComboBox4.getItemCount() > 0) {
            jComboBox4.setSelectedIndex(0);
        }

        jTable1.clearSelection();
        jTextField5.requestFocus();
    }

    private boolean isNumeric(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        return str.matches("\\d+");
    }

    private int hitungTotalBiaya(int lamaSewa) {
        return sewa.hitungHarga(lamaSewa);
    }

    private void hitungDanTampilkanBiaya() {
        try {
            String lamaText = jTextField6.getText();
            if (!lamaText.isEmpty() && isNumeric(lamaText)) {
                int lamaSewa = Integer.parseInt(lamaText);
                if (lamaSewa > 0 && lamaSewa <= 12) {
                    int totalBiaya = hitungTotalBiaya(lamaSewa);
                    jTextField7.setText(String.valueOf(totalBiaya));
                } else if (lamaSewa > 12) {
                    JOptionPane.showMessageDialog(this, "Maksimal lama sewa adalah 12 bulan", "Peringatan",
                            JOptionPane.WARNING_MESSAGE);
                    jTextField6.setText("");
                    jTextField7.setText("");
                }
            }
        } catch (Exception e) {
            // Do nothing
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jTextField6 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jTextField7 = new javax.swing.JTextField();
        jButton6 = new javax.swing.JButton();
        jComboBox2 = new javax.swing.JComboBox<>();
        jComboBox3 = new javax.swing.JComboBox<>();
        jComboBox4 = new javax.swing.JComboBox<>();
        jTextField1 = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 2, 18)); // NOI18N
        jLabel1.setText("Menu Sewa");

        jLabel2.setText("Id Sewa : ");

        jLabel3.setText("Id Penyewa :");

        jLabel4.setText("Id Supir :");

        jLabel5.setText("No Polisi : ");

        jLabel6.setText("Tanggal Sewa :");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {
                        { null, null, null, null, null, null, null },
                        { null, null, null, null, null, null, null },
                        { null, null, null, null, null, null, null },
                        { null, null, null, null, null, null, null }
                },
                new String[] {
                        "Id Sewa", "Nama Penyewa", "Mobil (Nopol)", "Nama Supir", "Tgl Sewa", "Lama", "Total Biaya"
                }));
        jScrollPane1.setViewportView(jTable1);

        jButton1.setText("SIMPAN");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("UBAH");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("HAPUS");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("KEMBALI");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setText("MUAT ULANG");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jTextField6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextField6KeyReleased(evt);
            }
        });

        jLabel7.setText("Lama Sewa (Bulan) :");

        jLabel8.setText("Total Bayar  :");

        jTextField7.setEditable(false);

        jButton6.setText("PRINT");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jTextField1.setEditable(false);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addContainerGap()
                                                .addComponent(jButton6)
                                                .addGap(18, 18, 18)
                                                .addComponent(jButton5))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGap(41, 41, 41)
                                                .addGroup(jPanel1Layout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addComponent(jButton1)
                                                                .addGap(18, 18, 18)
                                                                .addComponent(jButton2)
                                                                .addGap(18, 18, 18)
                                                                .addComponent(jButton3)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                        Short.MAX_VALUE)
                                                                .addComponent(jButton4))
                                                        .addComponent(jScrollPane1,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 635,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addContainerGap(43, Short.MAX_VALUE))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGap(285, 285, 285)
                                                .addComponent(jLabel1))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGroup(jPanel1Layout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING,
                                                                jPanel1Layout.createSequentialGroup()
                                                                        .addContainerGap()
                                                                        .addComponent(jLabel3)
                                                                        .addGap(18, 18, 18))
                                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                                .addGap(98, 98, 98)
                                                                .addGroup(jPanel1Layout.createParallelGroup(
                                                                        javax.swing.GroupLayout.Alignment.LEADING)
                                                                        .addComponent(jLabel4)
                                                                        .addComponent(jLabel5)
                                                                        .addComponent(jLabel2))
                                                                .addGap(28, 28, 28)))
                                                .addGroup(jPanel1Layout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING,
                                                                false)
                                                        .addComponent(jComboBox2, 0, 110, Short.MAX_VALUE)
                                                        .addComponent(jComboBox3, 0,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                        .addComponent(jComboBox4, 0,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                        .addComponent(jTextField1))
                                                .addGap(75, 75, 75)
                                                .addGroup(jPanel1Layout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(jLabel7)
                                                        .addComponent(jLabel6)
                                                        .addComponent(jLabel8))
                                                .addGap(12, 12, 12)
                                                .addGroup(jPanel1Layout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING,
                                                                false)
                                                        .addComponent(jTextField5)
                                                        .addComponent(jTextField6)
                                                        .addComponent(jTextField7,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 150,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(17, 17, 17)
                                .addComponent(jLabel1)
                                .addGap(40, 40, 40)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel1Layout
                                                .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                .addComponent(jLabel2)
                                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGroup(jPanel1Layout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                        .addComponent(jLabel6)
                                                        .addComponent(jTextField5,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addGroup(jPanel1Layout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                        .addComponent(jLabel7)
                                                        .addComponent(jTextField6,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(jLabel3)
                                                        .addComponent(jComboBox2,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGap(12, 12, 12)
                                                .addGroup(jPanel1Layout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                        .addComponent(jLabel8)
                                                        .addComponent(jTextField7,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(jLabel4)
                                                        .addComponent(jComboBox3,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jLabel5)
                                        .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(39, 39, 39)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jButton5)
                                        .addComponent(jButton6))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 200,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jButton1)
                                        .addComponent(jButton2)
                                        .addComponent(jButton3)
                                        .addComponent(jButton4))
                                .addContainerGap(41, Short.MAX_VALUE)));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addContainerGap()));
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addContainerGap()));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton1ActionPerformed
        if (isEditMode) {
            JOptionPane.showMessageDialog(this,
                    "Data sudah ada, silakan gunakan tombol UBAH atau klik MUAT ULANG untuk input data baru.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Validasi input
        String tanggalSewa = jTextField5.getText();
        String lamaSewaText = jTextField6.getText();
        String totalBiayaText = jTextField7.getText();

        // Validasi combo box
        if (jComboBox2.getSelectedIndex() == 0 || jComboBox2.getSelectedItem().equals("Pilih Penyewa")) {
            JOptionPane.showMessageDialog(this, "Pilih Penyewa!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (jComboBox4.getSelectedIndex() == 0 || jComboBox4.getSelectedItem().equals("Pilih Mobil")) {
            JOptionPane.showMessageDialog(this, "Pilih Mobil!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (tanggalSewa.isEmpty() || lamaSewaText.isEmpty() || totalBiayaText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!isNumeric(lamaSewaText)) {
            JOptionPane.showMessageDialog(this, "Lama Sewa harus berupa angka!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int lamaSewa = Integer.parseInt(lamaSewaText);
        if (lamaSewa < 1 || lamaSewa > 12) {
            JOptionPane.showMessageDialog(this, "Lama Sewa harus antara 1 sampai 12 bulan!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Parse data dari combo box
        String penyewaText = jComboBox2.getSelectedItem().toString();
        String supirText = jComboBox3.getSelectedItem().toString();
        String noPolisi = jComboBox4.getSelectedItem().toString();

        int idPenyewa = Integer.parseInt(extractIdFromCombo(penyewaText, " - "));
        int idSupir = supirText.equals("0 - Tanpa Supir") ? 0 : Integer.parseInt(extractIdFromCombo(supirText, " - "));
        int totalBiaya = Integer.parseInt(totalBiayaText);

        // Validasi format tanggal
        if (!tanggalSewa.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Simpan data
        try {
            sewa dataSewa = new sewa(idPenyewa, noPolisi, idSupir, tanggalSewa, lamaSewa, totalBiaya);
            dataSewa.simpanData();

            JOptionPane.showMessageDialog(this, "Data Sewa Berhasil Disimpan!");

            // Refresh tabel
            loadDataTabel();
            kosongkanTextField();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Simpan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }// GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton2ActionPerformed
        int barisTerpilih = jTable1.getSelectedRow();

        if (barisTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin diubah!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi input
        String tanggalSewa = jTextField5.getText();
        String lamaSewaText = jTextField6.getText();
        String totalBiayaText = jTextField7.getText();

        if (tanggalSewa.isEmpty() || lamaSewaText.isEmpty() || totalBiayaText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!isNumeric(lamaSewaText)) {
            JOptionPane.showMessageDialog(this, "Lama Sewa harus berupa angka!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int lamaSewa = Integer.parseInt(lamaSewaText);
        if (lamaSewa < 1 || lamaSewa > 12) {
            JOptionPane.showMessageDialog(this, "Lama Sewa harus antara 1 sampai 12 bulan!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Parse data dari combo box
        String penyewaText = jComboBox2.getSelectedItem().toString();
        String supirText = jComboBox3.getSelectedItem().toString();
        String noPolisi = jComboBox4.getSelectedItem().toString();

        int idPenyewa = Integer.parseInt(extractIdFromCombo(penyewaText, " - "));
        int idSupir = supirText.equals("0 - Tanpa Supir") ? 0 : Integer.parseInt(extractIdFromCombo(supirText, " - "));
        int totalBiaya = Integer.parseInt(totalBiayaText);

        // Ambil ID Sewa dari text field
        String idSewaText = jTextField1.getText();
        if (idSewaText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Sewa tidak ditemukan!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idSewa = Integer.parseInt(idSewaText);

        // Validasi format tanggal
        if (!tanggalSewa.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Update data di database
        try {
            java.sql.Connection con = penyewaan.sewa.getKoneksi();
            String sql = "UPDATE sewa SET id_penyewa = ?, nopol = ?, id_supir = ?, tanggal_sewa = ?, lama_sewa = ?, total_bayar = ? WHERE id_sewa = ?";
            java.sql.PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, idPenyewa);
            pst.setString(2, noPolisi);
            pst.setInt(3, idSupir);
            pst.setString(4, tanggalSewa);
            pst.setInt(5, lamaSewa);
            pst.setInt(6, totalBiaya);
            pst.setInt(7, idSewa);

            pst.executeUpdate();
            pst.close();

            JOptionPane.showMessageDialog(this, "Data berhasil diubah!");

            // Refresh tabel
            loadDataTabel();
            kosongkanTextField();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Update: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }// GEN-LAST:event_jButton2ActionPerformed

    private void jTextField7ActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jTextField7ActionPerformed
        // TODO add your handling code here:
    }// GEN-LAST:event_jTextField7ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton4ActionPerformed
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin kembali?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (pilihan == JOptionPane.YES_OPTION) {
            dispose();
        }
    }// GEN-LAST:event_jButton4ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton3ActionPerformed
        int barisTerpilih = jTable1.getSelectedRow();

        if (barisTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Ambil ID Sewa dari text field atau tabel
        String idSewaText = jTextField1.getText();
        if (idSewaText.isEmpty()) {
            // Jika text field kosong, ambil dari tabel
            idSewaText = jTable1.getValueAt(barisTerpilih, 0).toString();
        }

        int idSewa = Integer.parseInt(idSewaText);

        int pilihan = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus data sewa ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);

        if (pilihan == JOptionPane.YES_OPTION) {
            try {
                java.sql.Connection con = penyewaan.sewa.getKoneksi();
                String sql = "DELETE FROM sewa WHERE id_sewa = ?";
                java.sql.PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, idSewa);
                pst.executeUpdate();
                pst.close();

                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");

                // Refresh tabel
                loadDataTabel();
                kosongkanTextField();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal Hapus: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }// GEN-LAST:event_jButton3ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton5ActionPerformed
        kosongkanTextField();
        loadDataComboBox();
        JOptionPane.showMessageDialog(this, "Formulir telah dimuat ulang.", "Info", JOptionPane.INFORMATION_MESSAGE);
    }// GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_jButton6ActionPerformed
        sewa.printReport();
    }// GEN-LAST:event_jButton6ActionPerformed

    private void jTextField6KeyReleased(java.awt.event.KeyEvent evt) {// GEN-FIRST:event_jTextField6KeyReleased
        hitungDanTampilkanBiaya();
    }// GEN-LAST:event_jTextField6KeyReleased

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        // <editor-fold defaultstate="collapsed" desc=" Look and feel setting code
        // (optional) ">
        /*
         * If Nimbus (introduced in Java SE 6) is not available, stay with the default
         * look and feel.
         * For details see
         * http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(frameSewa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(frameSewa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(frameSewa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(frameSewa.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        // </editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new frameSewa().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JComboBox<String> jComboBox4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    // End of variables declaration//GEN-END:variables
}