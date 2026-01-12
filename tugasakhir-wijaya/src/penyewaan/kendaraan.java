package penyewaan;

import java.sql.*;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import javax.swing.JOptionPane;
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



public class kendaraan {
    private String nopol;
    private String jenis;
    private String merk;
    private String noMesin;
    private int tarif;
    private int kapasitas;

    public static ArrayList<kendaraan> dataKendaraan = new ArrayList<>();
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/rental_mobil";
    private static final String DB_USER = "root"; 
    private static final String DB_PASSWORD = ""; 

    public kendaraan(String nopol, String jenis, String merk, String noMesin, int tarif, int kapasitas) {
        this.nopol = nopol;
        this.jenis = jenis;
        this.merk = merk;
        this.noMesin = noMesin;
        this.tarif = tarif;
        this.kapasitas = kapasitas;
    }

    public String getNopol() { return nopol; }
    public void setNopol(String nopol) { this.nopol = nopol; }
    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }
    public String getMerk() { return merk; }
    public void setMerk(String merk) { this.merk = merk; }
    public String getNoMesin() { return noMesin; }
    public void setNoMesin(String noMesin) { this.noMesin = noMesin; }
    public int getTarif() { return tarif; }
    public void setTarif(int tarif) { this.tarif = tarif; }
    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(int kapasitas) { this.kapasitas = kapasitas; }

    private static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL tidak ditemukan", e);
        }
    }

    public static void loadDataFromDatabase() {
        dataKendaraan.clear();
        String query = "SELECT * FROM kendaraan ORDER BY nopol";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                kendaraan k = new kendaraan(
                    rs.getString("nopol"),
                    rs.getString("jenis"),
                    rs.getString("merk"),
                    rs.getString("no_mesin"),
                    rs.getInt("tarif"),
                    rs.getInt("kapasitas")
                );
                dataKendaraan.add(k);
            }
            
        } catch (SQLException e) {
            System.err.println("Error load data: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Error mengakses database: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean saveToDatabase() {
        String query = "INSERT INTO kendaraan (nopol, jenis, merk, no_mesin, tarif, kapasitas) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, this.nopol);
            stmt.setString(2, this.jenis);
            stmt.setString(3, this.merk);
            stmt.setString(4, this.noMesin);
            stmt.setInt(5, this.tarif);
            stmt.setInt(6, this.kapasitas);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error save data: " + e.getMessage());
            if (e.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(null, 
                    "No Polisi sudah ada dalam database!", 
                    "Duplikat Data", 
                    JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }

    public boolean updateInDatabase() {
        String query = "UPDATE kendaraan SET jenis = ?, merk = ?, no_mesin = ?, tarif = ?, kapasitas = ? WHERE nopol = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, this.jenis);
            stmt.setString(2, this.merk);
            stmt.setString(3, this.noMesin);
            stmt.setInt(4, this.tarif);
            stmt.setInt(5, this.kapasitas);
            stmt.setString(6, this.nopol);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error update data: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteFromDatabase() {
        String query = "DELETE FROM kendaraan WHERE nopol = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, this.nopol);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error delete data: " + e.getMessage());
            return false;
        }
    }

    public static DefaultTableModel getTableModel() {
        loadDataFromDatabase();
        
        String[] kolom = {"No", "No Polisi", "Jenis", "Merk", "No Mesin", "Tarif", "Kapasitas"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0);

        int no = 1;
        for (kendaraan k : dataKendaraan) {
            Object[] row = new Object[]{
                no++,
                k.getNopol(),
                k.getJenis(),
                k.getMerk(),
                k.getNoMesin(),
                k.getTarif(),
                k.getKapasitas()
            };
            model.addRow(row);
        }
        
        return model;
    }

    public static void printReport() {
        try {
            File reportFile = new File("src/laporan/report_kendaraan.jrxml");
            JasperReport jasperReport = JasperCompileManager.compileReport(reportFile.getAbsolutePath());
            
            Connection conn = getConnection();
            
            java.util.Map<String, Object> parameters = new java.util.HashMap<>();
            parameters.put("JudulLaporan", "LAPORAN DATA KENDARAAN");
            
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

    public static boolean isNopolExist(String nopol) {
        String query = "SELECT COUNT(*) FROM kendaraan WHERE nopol = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, nopol);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error check nopol: " + e.getMessage());
        }
        return false;
    }
}