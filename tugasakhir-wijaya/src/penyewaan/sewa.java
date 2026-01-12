package penyewaan;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

public class sewa {

    private int idSewa;         
    private int idPenyewa;      
    private String noPolisi;    
    private int idSupir;        
    private String tanggalSewa; 
    private int lamaSewa;       
    private int totalBiaya;     

    public sewa(int idPenyewa, String noPolisi, int idSupir, String tanggalSewa, int lamaSewa, int totalBiaya) {
        this.idPenyewa = idPenyewa;
        this.noPolisi = noPolisi;
        this.idSupir = idSupir;
        this.tanggalSewa = tanggalSewa;
        this.lamaSewa = lamaSewa;
        this.totalBiaya = totalBiaya;
    }

    public int getIdSewa() { return idSewa; }
    public void setIdSewa(int idSewa) { this.idSewa = idSewa; }

    public int getIdPenyewa() { return idPenyewa; }
    public void setIdPenyewa(int idPenyewa) { this.idPenyewa = idPenyewa; }

    public String getNoPolisi() { return noPolisi; }
    public void setNoPolisi(String noPolisi) { this.noPolisi = noPolisi; }

    public int getIdSupir() { return idSupir; }
    public void setIdSupir(int idSupir) { this.idSupir = idSupir; }

    public String getTanggalSewa() { return tanggalSewa; }
    public void setTanggalSewa(String tanggalSewa) { this.tanggalSewa = tanggalSewa; }

    public int getLamaSewa() { return lamaSewa; }
    public void setLamaSewa(int lamaSewa) { this.lamaSewa = lamaSewa; }

    public int getTotalBiaya() { return totalBiaya; }
    public void setTotalBiaya(int totalBiaya) { this.totalBiaya = totalBiaya; }

    public static Connection getKoneksi() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/rental_mobil", "root", ""); 
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Koneksi Gagal: " + e.getMessage());
            return null;
        }
    }

    public static int hitungHarga(int lamaBulan) {
        int hargaPerBulan = 100000;
        return lamaBulan * hargaPerBulan;
    }

    public void simpanData() {
        try {
            Connection con = getKoneksi();
            String sql = "INSERT INTO sewa (id_penyewa, nopol, id_supir, tanggal_sewa, lama_sewa, total_bayar) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            
            pst.setInt(1, this.idPenyewa);
            pst.setString(2, this.noPolisi);
            pst.setInt(3, this.idSupir);
            pst.setString(4, this.tanggalSewa);
            pst.setInt(5, this.lamaSewa);
            pst.setInt(6, this.totalBiaya);
            
            pst.executeUpdate();
            pst.close();
            JOptionPane.showMessageDialog(null, "Data Sewa Berhasil Disimpan!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal Simpan: " + e.getMessage());
        }
    }

    public static DefaultTableModel getTableModel() {
        String[] kolom = {"ID Sewa", "Nama Penyewa", "Mobil (Nopol)", "Nama Supir", "Tgl Sewa", "Lama", "Total Biaya"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0);

        try {
            Connection con = getKoneksi();
            String sql = "SELECT s.id_sewa, p.nama AS nama_penyewa, k.merk, s.nopol, su.nama AS nama_supir, " + 
                         "s.tanggal_sewa, s.lama_sewa, s.total_bayar " +
                         "FROM sewa s " +
                         "JOIN penyewa p ON s.id_penyewa = p.id_penyewa " +
                         "JOIN kendaraan k ON s.nopol = k.nopol " +
                         "LEFT JOIN supir su ON s.id_supir = su.id_supir " +
                         "ORDER BY s.id_sewa DESC";
            
            Statement stat = con.createStatement();
            ResultSet rs = stat.executeQuery(sql);

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id_sewa"),
                    rs.getString("nama_penyewa"), 
                    rs.getString("merk") + " (" + rs.getString("nopol") + ")", 
                    rs.getString("nama_supir"), 
                    rs.getString("tanggal_sewa"),
                    rs.getString("lama_sewa") + " Bulan",
                    "Rp " + rs.getInt("total_bayar")
                };
                model.addRow(row);
            }
            rs.close();
            stat.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal Load Data: " + e.getMessage());
        }
        return model;
    }
    
    public static Vector<String> getListPenyewa() {
        Vector<String> list = new Vector<>();
        try {
            Connection con = getKoneksi();
            Statement stat = con.createStatement();
            ResultSet rs = stat.executeQuery("SELECT id_penyewa, nama FROM penyewa");
            while(rs.next()) {
                list.add(rs.getString("id_penyewa") + " - " + rs.getString("nama"));
            }
        } catch (Exception e) {}
        return list;
    }

    public static Vector<String> getListMobil() {
        Vector<String> list = new Vector<>();
        try {
            Connection con = getKoneksi();
            Statement stat = con.createStatement();
            ResultSet rs = stat.executeQuery("SELECT nopol, merk FROM kendaraan");
            while(rs.next()) {
                list.add(rs.getString("nopol"));
            }
        } catch (Exception e) {}
        return list;
    }

    public static Vector<String> getListSupir() {
        Vector<String> list = new Vector<>();
        try {
            Connection con = getKoneksi();
            Statement stat = con.createStatement();
            ResultSet rs = stat.executeQuery("SELECT id_supir, nama FROM supir");
            while(rs.next()) {
                list.add(rs.getString("id_supir") + " - " + rs.getString("nama"));
            }
        } catch (Exception e) {}
        return list;
    }

    public static void printReport() {
        try {
            File reportFile = new File("src/laporan/report_sewa.jrxml");

            JasperReport jasperReport = JasperCompileManager.compileReport(reportFile.getAbsolutePath());

            Connection conn = getKoneksi();

            java.util.Map<String, Object> parameters = new java.util.HashMap<>();
            parameters.put("JudulLaporan", "LAPORAN DATA SEWA");

            JasperPrint jasperPrint = JasperFillManager.fillReport(
                jasperReport, 
                parameters, 
                conn
            );

            JasperViewer.viewReport(jasperPrint, false);
            
            if (conn != null) {
                conn.close();
            }
            
        } catch (Exception e) {
            System.err.println("Error printing report: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error mencetak laporan: " + e.getMessage(), 
                "Print Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}