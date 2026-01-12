/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tugasakhir.wijaya;

import frame.frameKendaraan;
import frame.frameKwitansi;
import frame.framepenyewa;
import frame.frameSewa;
import frame.frameSupir;
import javax.swing.*;
import java.awt.*;

/**
 *
 * @author user
 */
public class TugasakhirWijaya extends JFrame {

    private final JButton btnPenyewa;
    private final JButton btnKendaraan;
    private final JButton btnSupir;
    private final JButton btnKwitansi;
    private final JButton btnSewa;
    private final JButton btnKeluar;

    public TugasakhirWijaya() {
        setTitle("Menu Utama Rental Mobil");
        setSize(750, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panelUtama = new JPanel(new BorderLayout(20, 20));
        panelUtama.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panelUtama.setBackground(new Color(240, 248, 255));

        JLabel lblJudul = new JLabel("Menu Utama rental mobil", JLabel.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblJudul.setForeground(new Color(33, 37, 41));
        panelUtama.add(lblJudul, BorderLayout.NORTH);

        JPanel panelTengah = new JPanel(new GridBagLayout());
        panelTengah.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        btnPenyewa = createStyledButton("Data Penyewa");
        btnKendaraan = createStyledButton("Data Kendaraan");
        btnSupir = createStyledButton("Data Supir");
        btnKwitansi = createStyledButton("Data Kwitansi");
        btnSewa = createStyledButton("Data Sewa");
        btnKeluar = createExitButton("Keluar");

        gbc.gridx = 0; gbc.gridy = 0; panelTengah.add(btnPenyewa, gbc);
        gbc.gridx = 1; gbc.gridy = 0; panelTengah.add(btnKendaraan, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panelTengah.add(btnSupir, gbc);
        gbc.gridx = 1; gbc.gridy = 1; panelTengah.add(btnKwitansi, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panelTengah.add(btnSewa, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panelTengah.add(btnKeluar, gbc);

        panelUtama.add(panelTengah, BorderLayout.CENTER);
        add(panelUtama);

        btnPenyewa.addActionListener(e -> new framepenyewa().setVisible(true));
        btnKendaraan.addActionListener(e -> new frameKendaraan().setVisible(true));
        btnSupir.addActionListener(e -> new frameSupir().setVisible(true));
        btnKwitansi.addActionListener(e -> new frameKwitansi().setVisible(true));
        btnSewa.addActionListener(e -> new frameSewa().setVisible(true));
        btnKeluar.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin keluar dari aplikasi?",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(200, 40));
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setBackground(new Color(100, 149, 237));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(65, 105, 225)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createExitButton(String text) {
        JButton button = createStyledButton(text);
        button.setBackground(new Color(220, 53, 69));
        button.setBorder(BorderFactory.createLineBorder(new Color(200, 35, 51)));
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TugasakhirWijaya().setVisible(true));
    }
}
