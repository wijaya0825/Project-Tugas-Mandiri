package penyewaan;

import java.sql.*;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import java.io.File;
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

public class supir {
    private int idSupir;
    private String nama;
    private String noSim;
    private String alamat;
    private String noTelepon;

    public static ArrayList<supir> dataSupir = new ArrayList<>();
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/rental_mobil";
    private static final String DB_USER = "root"; 
    private static final String DB_PASSWORD = "";

    public supir(String nama, String noSim, String alamat, String noTelepon) {
        this.nama = nama;
        this.noSim = noSim;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
    }

    public supir(int idSupir, String nama, String noSim, String alamat, String noTelepon) {
        this.idSupir = idSupir;
        this.nama = nama;
        this.noSim = noSim;
        this.alamat = alamat;
        this.noTelepon = noTelepon;
    }

    public int getIdSupir() { return idSupir; }
    public void setIdSupir(int idSupir) { this.idSupir = idSupir; }
    
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    
    public String getNoSim() { return noSim; }
    public void setNoSim(String noSim) { this.noSim = noSim; }
    
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    private static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL tidak ditemukan", e);
        }
    }

    public static void loadDataFromDatabase() {
        dataSupir.clear();
        String query = "SELECT * FROM supir ORDER BY id_supir";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                supir s = new supir(
                    rs.getInt("id_supir"),
                    rs.getString("nama"),
                    rs.getString("email"),      
                    rs.getString("alamat"),
                    rs.getString("telpon")     
                );
                dataSupir.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean saveToDatabase() {
        String query = "INSERT INTO supir (nama, no_sim, alamat, no_telepon) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, this.nama);
            stmt.setString(2, this.noSim);
            stmt.setString(3, this.alamat);
            stmt.setString(4, this.noTelepon);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    this.idSupir = generatedKeys.getInt(1);
                }
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("Error save data supir: " + e.getMessage());
            showError("Error menyimpan data: " + e.getMessage());
            return false;
        }
    }

    public boolean updateInDatabase() {
        String query = "UPDATE supir SET nama = ?, no_sim = ?, alamat = ?, no_telepon = ? WHERE id_supir = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, this.nama);
            stmt.setString(2, this.noSim);
            stmt.setString(3, this.alamat);
            stmt.setString(4, this.noTelepon);
            stmt.setInt(5, this.idSupir);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error update data supir: " + e.getMessage());
            showError("Error mengubah data: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteFromDatabase() {
        String query = "DELETE FROM supir WHERE id_supir = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, this.idSupir);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error delete data supir: " + e.getMessage());
            
            // Cek jika ada constraint violation (supir dipakai di tabel sewa)
            if (e.getMessage().contains("foreign key constraint")) {
                showError("Tidak dapat menghapus supir karena sudah digunakan dalam data penyewaan!");
            } else {
                showError("Error menghapus data: " + e.getMessage());
            }
            return false;
        }
    }

    public static boolean isNoSimExist(String noSim) {
        return isNoSimExist(noSim, 0); // 0 artinya ID baru
    }
    
    public static boolean isNoSimExist(String noSim, int excludeId) {
        String query = "SELECT COUNT(*) FROM supir WHERE no_sim = ? AND id_supir != ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, noSim);
            stmt.setInt(2, excludeId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error check no_sim: " + e.getMessage());
        }
        return false;
    }

    public static supir getSupirById(int id) {
        String query = "SELECT * FROM supir WHERE id_supir = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new supir(
                    rs.getInt("id_supir"),
                    rs.getString("nama"),
                    rs.getString("no_sim"),
                    rs.getString("alamat"),
                    rs.getString("no_telepon")
                );
            }
            
        } catch (SQLException e) {
            System.err.println("Error get supir by ID: " + e.getMessage());
        }
        return null;
    }

    public static DefaultTableModel getTableModel() {
        loadDataFromDatabase();
        
        String[] kolom = {"ID", "Nama", "No SIM", "Alamat", "No Telepon"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (supir s : dataSupir) {
            Object[] row = new Object[]{
                s.getIdSupir(),
                s.getNama(),
                s.getNoSim(),
                s.getAlamat(),
                s.getNoTelepon()
            };
            model.addRow(row);
        }
        
        return model;
    }

    public static void printReport() {
        try {
            File reportFile = new File("src/laporan/report_supir.jrxml");
            JasperReport jasperReport = JasperCompileManager.compileReport(reportFile.getAbsolutePath());
            Connection conn = getConnection();
            java.util.Map<String, Object> parameters = new java.util.HashMap<>();
            parameters.put("JudulLaporan", "LAPORAN DATA SUPIR");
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
    

    private static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Database Error", JOptionPane.ERROR_MESSAGE);
    }
    
    public static void showSuccess(String message) {
        JOptionPane.showMessageDialog(null, "Database Berhasil, " + message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Test connection failed: " + e.getMessage());
            return false;
        }
    }
    
    public static void tambahData(supir s) {
        dataSupir.add(s);
    }

    public static void ubahData(int index, supir s) {
        if (index >= 0 && index < dataSupir.size()) {
            dataSupir.set(index, s);
        }
    }

    public static void hapusData(int index) {
        if (index >= 0 && index < dataSupir.size()) {
            dataSupir.remove(index);
        }
    }

    public static ArrayList<supir> getAllData() {
        loadDataFromDatabase();
        return dataSupir;
    }
    
    public static ArrayList<supir> getAllSupirForCombo() {
        loadDataFromDatabase();
        return dataSupir;
    }
    
    public static String[][] getSupirForComboBox() {
        loadDataFromDatabase();
        String[][] result = new String[dataSupir.size()][2];
        
        for (int i = 0; i < dataSupir.size(); i++) {
            supir s = dataSupir.get(i);
            result[i][0] = String.valueOf(s.getIdSupir());
            result[i][1] = s.getNama();
        }
        
        return result;
    }
}