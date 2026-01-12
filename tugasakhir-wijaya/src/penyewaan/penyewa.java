/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package penyewaan;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JRDesignViewer;

/**
 *
 * @author user
 */
public class penyewa {

    public static void printLaporanPenyewa(String reportPath) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    private String idPenyewa;
    private String nama;
    private String alamat;
    private String noTelepon;
    private String email;

    public static ArrayList<penyewa> dataPenyewa = new ArrayList<>();

    private static final String DB_URL = "jdbc:mysql://localhost:3306/rental_mobil";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public penyewa(String idPenyewa, String nama, String alamat, String noTelepon, String email) {
        this.idPenyewa = idPenyewa;
        this.nama = nama;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
        this.email = email;
    }

    public String getIdPenyewa() {
        return idPenyewa;
    }

    public void setIdPenyewa(String idPenyewa) {
        this.idPenyewa = idPenyewa;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Driver tidak ditemukan: " + e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Koneksi database gagal: " + e.getMessage());
        }
        return conn;
    }

    public static void loadDataFromDatabase() {
        dataPenyewa.clear();
        String query = "SELECT * FROM penyewa";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                penyewa p = new penyewa(
                    String.valueOf(rs.getInt("id_penyewa")),
                    rs.getString("nama"),
                    rs.getString("alamat"),
                    rs.getString("no_telp"),
                    rs.getString("email")
                );
                dataPenyewa.add(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error loading data: " + e.getMessage());
        }
    }

    public static void tambahData(penyewa p) {
        String query = "INSERT INTO penyewa (nama, alamat, no_telp, email) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, p.getNama());
            pstmt.setString(2, p.getAlamat());
            pstmt.setString(3, p.getNoTelepon());
            pstmt.setString(4, p.getEmail());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    p.setIdPenyewa(String.valueOf(rs.getInt(1)));
                }
                dataPenyewa.add(p);
                JOptionPane.showMessageDialog(null, "Data berhasil ditambahkan!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error menambah data: " + e.getMessage());
        }
    }

    public static void ubahData(int index, penyewa p) {
        if (index >= 0 && index < dataPenyewa.size()) {
            String query = "UPDATE penyewa SET nama=?, alamat=?, no_telp=?, email=? WHERE id_penyewa=?";
            
            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, p.getNama());
                pstmt.setString(2, p.getAlamat());
                pstmt.setString(3, p.getNoTelepon());
                pstmt.setString(4, p.getEmail());
                pstmt.setString(5, p.getIdPenyewa());
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    dataPenyewa.set(index, p);
                    JOptionPane.showMessageDialog(null, "Data berhasil diubah!");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error mengubah data: " + e.getMessage());
            }
        }
    }

    public static void hapusData(int index) {
        if (index >= 0 && index < dataPenyewa.size()) {
            penyewa p = dataPenyewa.get(index);
            String query = "DELETE FROM penyewa WHERE id_penyewa=?";
            
            try (Connection conn = getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, p.getIdPenyewa());
                
                int affectedRows = pstmt.executeUpdate();
                
                if (affectedRows > 0) {
                    dataPenyewa.remove(index);
                    JOptionPane.showMessageDialog(null, "Data berhasil dihapus!");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error menghapus data: " + e.getMessage());
            }
        }
    }

    public static ArrayList<penyewa> getAllData() {
        return dataPenyewa;
    }

    public static DefaultTableModel getTableModel() {
        String[] kolom = {"ID Penyewa", "Nama", "Alamat", "No Telepon", "Email"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0);

        for (penyewa p : dataPenyewa) {
            Object[] row = new Object[]{
                p.getIdPenyewa(),
                p.getNama(),
                p.getAlamat(),
                p.getNoTelepon(),
                p.getEmail()
            };
            model.addRow(row);
        }

        return model;
    }

   public static void printReport() {
        try {
            File reportFile = new File("src/laporan/report_penyewa.jrxml");
            
            JasperReport jasperReport = JasperCompileManager.compileReport(reportFile.getAbsolutePath());
            
            Connection conn = getConnection();
            
            java.util.Map<String, Object> parameters = new java.util.HashMap<>();
            parameters.put("JudulLaporan", "LAPORAN DATA PENYEWA");
            
            JasperPrint jasperPrint = JasperFillManager.fillReport(
                jasperReport, 
                parameters, 
                conn
            );
            
            JasperViewer.viewReport(jasperPrint, false);
            
            conn.close();
            
        } catch (Exception e) {
            System.err.println("Error printing report: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error mencetak laporan: " + e.getMessage(), 
                "Print Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void printLaporanPenyewaById(String reportPath, String idPenyewa) {
        try {
            Connection conn = getConnection();
            
            if (conn == null) {
                JOptionPane.showMessageDialog(null, "Koneksi database gagal!");
                return;
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(reportPath);

            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("id_penyewa", Integer.parseInt(idPenyewa));

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, conn);

            JasperViewer.viewReport(jasperPrint, false);
            
            conn.close();
            
        } catch (JRException e) {
            JOptionPane.showMessageDialog(null, "Error print report: " + e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error database: " + e.getMessage());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "ID Penyewa harus berupa angka!");
        }
    }

    public static ArrayList<HashMap<String, Object>> getDataSewaByPenyewa(String idPenyewa) {
        ArrayList<HashMap<String, Object>> dataSewa = new ArrayList<>();
        String query = "SELECT s.*, k.jenis, k.merk, sp.nama as nama_supir " +
                      "FROM sewa s " +
                      "LEFT JOIN kendaraan k ON s.nopol = k.nopol " +
                      "LEFT JOIN supir sp ON s.id_supir = sp.id_supir " +
                      "WHERE s.id_penyewa = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, Integer.parseInt(idPenyewa));
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                HashMap<String, Object> sewa = new HashMap<>();
                sewa.put("id_sewa", rs.getInt("id_sewa"));
                sewa.put("nopol", rs.getString("nopol"));
                sewa.put("jenis", rs.getString("jenis"));
                sewa.put("merk", rs.getString("merk"));
                sewa.put("id_supir", rs.getObject("id_supir"));
                sewa.put("nama_supir", rs.getString("nama_supir"));
                sewa.put("tanggal_sewa", rs.getDate("tanggal_sewa"));
                sewa.put("lama_sewa", rs.getInt("lama_sewa"));
                sewa.put("total_bayar", rs.getInt("total_bayar"));
                dataSewa.add(sewa);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error mendapatkan data sewa: " + e.getMessage());
        }
        
        return dataSewa;
    }
}