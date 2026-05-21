package com.e0bpda;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;

public class BottomNavigationBar extends JPanel {
    private JButton btnKhuVuc;
    private JButton btnNhaHang;

    public BottomNavigationBar() {
        initComponents();
    }

    private void initComponents() {
        // Màu xanh sẫm thương hiệu
        Color bgDeepBlue = new Color(0, 51, 102);

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 65));
        setBackground(bgDeepBlue);

        // --- Nút Khu vực (Bên trái) ---
        btnKhuVuc = createNavButton("Khu vực", "src/main/resources/icons/khuvuc-icon.png", Color.WHITE);

        // --- Logo hoặc Khoảng trống ở giữa ---
        JLabel lblLogo = new JLabel("E0b PDA", SwingConstants.CENTER);
        lblLogo.setForeground(new Color(255, 255, 255, 100)); // Màu trắng mờ tinh tế
        lblLogo.setFont(new Font("Segoe UI", Font.ITALIC, 16));

        // --- Nút Nhà hàng (Bên phải) ---
        btnNhaHang = createNavButton("Nhà hàng", "src/main/resources/icons/nhahang-icon.png", Color.WHITE);
        btnNhaHang.setHorizontalTextPosition(SwingConstants.LEFT); // Chữ nằm bên trái icon

        add(btnKhuVuc, BorderLayout.WEST);
        add(lblLogo, BorderLayout.CENTER);
        add(btnNhaHang, BorderLayout.EAST);
    }

    private JButton createNavButton(String text, String iconPath, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(color);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(0, 30, 0, 30));

        // Xử lý nạp và scale icon
        try {
            File imgFile = new File(iconPath);
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(iconPath);
                // Scale icon về kích thước 24x24 px để cân đối với thanh bar
                Image scaledImg = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
                btn.setIcon(new ImageIcon(scaledImg));
                btn.setIconTextGap(10); // Khoảng cách giữa chữ và icon
            } else {
                System.err.println("Không tìm thấy icon tại: " + iconPath);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return btn;
    }

    public void addKhuVucActionListener(ActionListener listener) {
        btnKhuVuc.addActionListener(listener);
    }

    public void addNhaHangActionListener(ActionListener listener) {
        btnNhaHang.addActionListener(listener);
    }
}