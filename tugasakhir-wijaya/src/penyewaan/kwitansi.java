/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package penyewaan;

import java.sql.*;
import java.util.ArrayList;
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
public class kwitansi {
    private String noKwitansi;
    private String tanggal;
    private String namaPenyewa;
    private String noPolisi;
    private int jumlahBayar;
    private int idSewa; 

    private static final String URL = "jdbc:mysql://localhost:3306/rental_mobil";
    private static final String USER = "root";
    private static final String PASS = "";

    public kwitansi(String noKwitansi, String tanggal, String namaPenyewa, String noPolisi, int jumlahBayar) {
        this.noKwitansi = noKwitansi;
        this.tanggal = tanggal;
        this.namaPenyewa = namaPenyewa;
        this.noPolisi = noPolisi;
        this.jumlahBayar = jumlahBayar;
    }

    public String getNoKwitansi() { return noKwitansi; }
    public void setNoKwitansi(String noKwitansi) { this.noKwitansi = noKwitansi; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getNamaPenyewa() { return namaPenyewa; }
    public void setNamaPenyewa(String namaPenyewa) { this.namaPenyewa = namaPenyewa; }

    public String getNoPolisi() { return noPolisi; }
    public void setNoPolisi(String noPolisi) { this.noPolisi = noPolisi; }

    public int getJumlahBayar() { return jumlahBayar; }
    public void setJumlahBayar(int jumlahBayar) { this.jumlahBayar = jumlahBayar; }

    public int getIdSewa() { return idSewa; }
    public void setIdSewa(int idSewa) { this.idSewa = idSewa; }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void tambahData(kwitansi k) {
        String sql = "INSERT INTO kwitansi (no_kwitansi, id_sewa, tanggal, total_bayar) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, k.getNoKwitansi());
            pstmt.setInt(2, k.getIdSewa());
            pstmt.setString(3, k.getTanggal());
            pstmt.setInt(4, k.getJumlahBayar());
            
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Data Berhasil Disimpan");
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Simpan: " + e.getMessage());
        }
    }

    public static void ubahData(int index, kwitansi k) {
        String sql = "UPDATE kwitansi SET id_sewa = ?, tanggal = ?, total_bayar = ? WHERE no_kwitansi = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, k.getIdSewa());
            pstmt.setString(2, k.getTanggal());
            pstmt.setInt(3, k.getJumlahBayar());
            pstmt.setString(4, k.getNoKwitansi());
            
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Data Berhasil Diubah");
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Ubah: " + e.getMessage());
        }
    }

    public static void hapusData(String noKwitansi) {
        String sql = "DELETE FROM kwitansi WHERE no_kwitansi = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, noKwitansi);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Data Berhasil Dihapus");
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Hapus: " + e.getMessage());
        }
    }

    public static DefaultTableModel getTableModel() {
        String[] kolom = {"No Kwitansi", "Tanggal", "ID Sewa", "Nama Penyewa", "No Polisi", "Jumlah Bayar"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0);

        String sql = "SELECT k.no_kwitansi, k.tanggal, k.id_sewa, p.nama, s.nopol, k.total_bayar " +
                     "FROM kwitansi k " +
                     "JOIN sewa s ON k.id_sewa = s.id_sewa " +
                     "JOIN penyewa p ON s.id_penyewa = p.id_penyewa";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] row = new Object[]{
                    rs.getString("no_kwitansi"),
                    rs.getString("tanggal"),
                    rs.getInt("id_sewa"),      
                    rs.getString("nama"),      
                    rs.getString("nopol"),     
                    rs.getInt("total_bayar")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Memuat Data: " + e.getMessage());
        }

        return model;
    }

    public static void cetakLaporan() {
        try {
            Connection conn = getConnection();

            String reportPath = "src/laporan/report_Kwitansi.jrxml"; 

            JasperDesign jd = JRXmlLoader.load(reportPath);
            
            JasperReport jr = JasperCompileManager.compileReport(jd);
            
            JasperPrint jp = JasperFillManager.fillReport(jr, null, conn);
            
            JasperViewer.viewReport(jp, false); 
            
        } catch (JRException | SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Mencetak Laporan: " + e.getMessage());
        }
    }

    public static ArrayList<String> getListIdSewa() {
        ArrayList<String> listId = new ArrayList<>();
        String sql = "SELECT id_sewa FROM sewa ORDER BY id_sewa ASC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                listId.add(String.valueOf(rs.getInt("id_sewa")));
            }
        } catch (SQLException e) {
            System.out.println("Error load ID Sewa: " + e.getMessage());
        }
        return listId;
    }
}